package com.example.security

import android.content.Context
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class VaultStatus(
    val hasStoredVault: Boolean = false,
    val lastUpdatedMs: Long = 0L,
    val boundUid: String = "",
    val boundEmail: String = "",
    val fileSizeBytes: Long = 0L,
    val isUnlocked: Boolean = false,
    val unlockedContent: String = ""
)

enum class VaultOperationError {
    EMPTY_CONTENT,
    WEAK_PASSWORD,
    NO_ACCOUNT_SIGNED_IN,
    VAULT_NOT_FOUND,
    WRONG_PASSWORD_OR_ACCOUNT,
    INVALID_FORMAT,
    IO_FAILURE
}

sealed interface VaultResult<out T> {
    data class Success<T>(val data: T) : VaultResult<T>
    data class Failure(val error: VaultOperationError) : VaultResult<Nothing>
}

/**
 * Stores developer signing key material in an encrypted binary container (`RFQKV1`)
 * inside private app storage or a user-selected SAF `.enc` file.
 *
 * Security design:
 * - Key derivation: PBKDF2WithHmacSHA256 (65,536 iterations, 256-bit key, random 16-byte salt)
 * - Encryption: AES-256-GCM (random 12-byte IV, 128-bit authentication tag)
 * - Binding: Google Account UID is bound into GCM Associated Authenticated Data (AAD),
 *   preventing decryption by a different Google Account even with the password.
 */
object DeveloperKeyVault {

    private const val MAGIC = "RFQKV1"
    private const val PBKDF2_ITERATIONS = 65_536
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val GCM_TAG_BITS = 128
    private const val MIN_PASSWORD_LENGTH = 6

    private val secureRandom = SecureRandom()

    private fun vaultDir(context: Context): File =
        File(context.filesDir, "key_vault").apply { mkdirs() }

    private fun vaultFileForUid(context: Context, uid: String): File {
        val hash = sha256Hex(uid).take(20)
        return File(vaultDir(context), "signing_vault_$hash.enc")
    }

    fun inspectVault(context: Context, uid: String): VaultStatus {
        if (uid.isBlank()) return VaultStatus(boundUid = "")
        val file = vaultFileForUid(context, uid)
        if (!file.exists() || !file.isFile) {
            return VaultStatus(hasStoredVault = false, boundUid = uid)
        }
        val header = runCatching { readHeader(file.readBytes()) }.getOrNull()
        return VaultStatus(
            hasStoredVault = true,
            lastUpdatedMs = file.lastModified(),
            boundUid = header?.first ?: uid,
            boundEmail = header?.second.orEmpty(),
            fileSizeBytes = file.length(),
            isUnlocked = false,
            unlockedContent = ""
        )
    }

    fun saveEncrypted(
        context: Context,
        uid: String,
        email: String,
        password: String,
        plaintext: String
    ): VaultResult<VaultStatus> {
        if (uid.isBlank()) return VaultResult.Failure(VaultOperationError.NO_ACCOUNT_SIGNED_IN)
        if (plaintext.isBlank()) return VaultResult.Failure(VaultOperationError.EMPTY_CONTENT)
        if (password.length < MIN_PASSWORD_LENGTH) return VaultResult.Failure(VaultOperationError.WEAK_PASSWORD)

        val encryptedBytes = runCatching {
            encryptPayload(uid = uid, email = email, password = password, plaintext = plaintext)
        }.getOrElse {
            return VaultResult.Failure(VaultOperationError.IO_FAILURE)
        }

        return runCatching {
            val file = vaultFileForUid(context, uid)
            file.writeBytes(encryptedBytes)
            VaultResult.Success(
                VaultStatus(
                    hasStoredVault = true,
                    lastUpdatedMs = file.lastModified(),
                    boundUid = uid,
                    boundEmail = email,
                    fileSizeBytes = file.length(),
                    isUnlocked = true,
                    unlockedContent = plaintext
                )
            )
        }.getOrElse {
            VaultResult.Failure(VaultOperationError.IO_FAILURE)
        }
    }

    fun unlockStored(
        context: Context,
        uid: String,
        password: String
    ): VaultResult<String> {
        if (uid.isBlank()) return VaultResult.Failure(VaultOperationError.NO_ACCOUNT_SIGNED_IN)
        if (password.length < MIN_PASSWORD_LENGTH) return VaultResult.Failure(VaultOperationError.WEAK_PASSWORD)
        val file = vaultFileForUid(context, uid)
        if (!file.exists()) return VaultResult.Failure(VaultOperationError.VAULT_NOT_FOUND)
        val raw = runCatching { file.readBytes() }.getOrElse {
            return VaultResult.Failure(VaultOperationError.IO_FAILURE)
        }
        return decryptPayload(raw = raw, expectedUid = uid, password = password)
    }

    fun readRawVaultBytes(context: Context, uid: String): ByteArray? {
        if (uid.isBlank()) return null
        val file = vaultFileForUid(context, uid)
        if (!file.exists()) return null
        return runCatching { file.readBytes() }.getOrNull()
    }

    fun importAndVerifyBytes(
        context: Context,
        uid: String,
        rawBytes: ByteArray,
        password: String
    ): VaultResult<String> {
        if (uid.isBlank()) return VaultResult.Failure(VaultOperationError.NO_ACCOUNT_SIGNED_IN)
        if (password.length < MIN_PASSWORD_LENGTH) return VaultResult.Failure(VaultOperationError.WEAK_PASSWORD)
        val decrypted = decryptPayload(raw = rawBytes, expectedUid = uid, password = password)
        if (decrypted is VaultResult.Success) {
            runCatching {
                vaultFileForUid(context, uid).writeBytes(rawBytes)
            }.onFailure {
                return VaultResult.Failure(VaultOperationError.IO_FAILURE)
            }
        }
        return decrypted
    }

    fun deleteVault(context: Context, uid: String): Boolean {
        if (uid.isBlank()) return false
        val file = vaultFileForUid(context, uid)
        return !file.exists() || file.delete()
    }

    internal fun encryptPayload(
        uid: String,
        email: String,
        password: String,
        plaintext: String
    ): ByteArray {
        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { secureRandom.nextBytes(it) }
        val keySpec = deriveKey(password, salt)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, GCMParameterSpec(GCM_TAG_BITS, iv))
        cipher.updateAAD(uid.toByteArray(Charsets.UTF_8))
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

        val baos = ByteArrayOutputStream()
        DataOutputStream(baos).use { out ->
            out.write(MAGIC.toByteArray(Charsets.US_ASCII))
            out.writeByte(salt.size)
            out.write(salt)
            out.writeByte(iv.size)
            out.write(iv)
            val uidBytes = uid.toByteArray(Charsets.UTF_8)
            out.writeShort(uidBytes.size)
            out.write(uidBytes)
            val emailBytes = email.toByteArray(Charsets.UTF_8)
            out.writeShort(emailBytes.size)
            out.write(emailBytes)
            out.writeInt(ciphertext.size)
            out.write(ciphertext)
        }
        return baos.toByteArray()
    }

    internal fun decryptPayload(
        raw: ByteArray,
        expectedUid: String,
        password: String
    ): VaultResult<String> {
        return try {
            val dis = DataInputStream(ByteArrayInputStream(raw))
            val magicBytes = ByteArray(MAGIC.length)
            dis.readFully(magicBytes)
            if (!magicBytes.contentEquals(MAGIC.toByteArray(Charsets.US_ASCII))) {
                return VaultResult.Failure(VaultOperationError.INVALID_FORMAT)
            }
            val saltLen = dis.readUnsignedByte()
            if (saltLen != SALT_BYTES) return VaultResult.Failure(VaultOperationError.INVALID_FORMAT)
            val salt = ByteArray(saltLen).also { dis.readFully(it) }

            val ivLen = dis.readUnsignedByte()
            if (ivLen != IV_BYTES) return VaultResult.Failure(VaultOperationError.INVALID_FORMAT)
            val iv = ByteArray(ivLen).also { dis.readFully(it) }

            val uidLen = dis.readUnsignedShort().coerceIn(0, 512)
            val storedUid = String(ByteArray(uidLen).also { dis.readFully(it) }, Charsets.UTF_8)

            val emailLen = dis.readUnsignedShort().coerceIn(0, 512)
            dis.readFully(ByteArray(emailLen)) // metadata email

            if (storedUid != expectedUid) {
                return VaultResult.Failure(VaultOperationError.WRONG_PASSWORD_OR_ACCOUNT)
            }

            val cipherLen = dis.readInt()
            if (cipherLen <= 0 || cipherLen > 512 * 1024) {
                return VaultResult.Failure(VaultOperationError.INVALID_FORMAT)
            }
            val ciphertext = ByteArray(cipherLen).also { dis.readFully(it) }

            val keySpec = deriveKey(password, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, keySpec, GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.updateAAD(expectedUid.toByteArray(Charsets.UTF_8))
            val plainBytes = cipher.doFinal(ciphertext)
            VaultResult.Success(String(plainBytes, Charsets.UTF_8))
        } catch (_: javax.crypto.AEADBadTagException) {
            VaultResult.Failure(VaultOperationError.WRONG_PASSWORD_OR_ACCOUNT)
        } catch (_: Exception) {
            VaultResult.Failure(VaultOperationError.INVALID_FORMAT)
        }
    }

    private fun readHeader(raw: ByteArray): Pair<String, String>? {
        return try {
            val dis = DataInputStream(ByteArrayInputStream(raw))
            val magicBytes = ByteArray(MAGIC.length)
            dis.readFully(magicBytes)
            if (!magicBytes.contentEquals(MAGIC.toByteArray(Charsets.US_ASCII))) return null
            val saltLen = dis.readUnsignedByte()
            dis.skipBytes(saltLen)
            val ivLen = dis.readUnsignedByte()
            dis.skipBytes(ivLen)
            val uidLen = dis.readUnsignedShort().coerceIn(0, 512)
            val uid = String(ByteArray(uidLen).also { dis.readFully(it) }, Charsets.UTF_8)
            val emailLen = dis.readUnsignedShort().coerceIn(0, 512)
            val email = String(ByteArray(emailLen).also { dis.readFully(it) }, Charsets.UTF_8)
            uid to email
        } catch (_: Exception) {
            null
        }
    }

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val chars = password.toCharArray()
        val spec = PBEKeySpec(chars, salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val encoded = factory.generateSecret(spec).encoded
            SecretKeySpec(encoded, "AES")
        } finally {
            spec.clearPassword()
            chars.fill('\u0000')
        }
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
