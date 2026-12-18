package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.security.DeveloperKeyVault
import com.example.security.VaultOperationError
import com.example.security.VaultResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DeveloperKeyVaultTest {

    @Test
    fun encryptAndUnlockRoundTrip_bindsToGoogleAccountAndPassword() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val uidA = "google_uid_malek_123"
        val uidB = "google_uid_other_999"
        val samplePayload = "SAMPLE-SIGNING-KEY-MATERIAL-BASE64"
        val password = "StrongVaultPassword!26"

        val saved = DeveloperKeyVault.saveEncrypted(
            context = context,
            uid = uidA,
            email = "malek@example.com",
            password = password,
            plaintext = samplePayload
        )
        assertTrue(saved is VaultResult.Success)

        val status = DeveloperKeyVault.inspectVault(context, uidA)
        assertTrue(status.hasStoredVault)
        assertEquals(uidA, status.boundUid)
        assertEquals("malek@example.com", status.boundEmail)

        // Wrong password fails
        val badPass = DeveloperKeyVault.unlockStored(context, uidA, "WrongPassword99")
        assertTrue(badPass is VaultResult.Failure)
        assertEquals(VaultOperationError.WRONG_PASSWORD_OR_ACCOUNT, (badPass as VaultResult.Failure).error)

        // Different Google UID fails even with the right password and exported bytes
        val exportedBytes = DeveloperKeyVault.readRawVaultBytes(context, uidA)
        assertNotNull(exportedBytes)
        val crossAccount = DeveloperKeyVault.importAndVerifyBytes(context, uidB, exportedBytes!!, password)
        assertTrue(crossAccount is VaultResult.Failure)
        assertEquals(VaultOperationError.WRONG_PASSWORD_OR_ACCOUNT, (crossAccount as VaultResult.Failure).error)

        // Matching Google UID + right password unlocks exact payload
        val unlocked = DeveloperKeyVault.unlockStored(context, uidA, password)
        assertTrue(unlocked is VaultResult.Success)
        assertEquals(samplePayload, (unlocked as VaultResult.Success).data)

        // Delete removes stored container cleanly
        assertTrue(DeveloperKeyVault.deleteVault(context, uidA))
        assertFalse(DeveloperKeyVault.inspectVault(context, uidA).hasStoredVault)
    }

    @Test
    fun corruptContainerBytesRejected() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val corrupt = DeveloperKeyVault.importAndVerifyBytes(
            context = context,
            uid = "google_uid_test",
            rawBytes = "NOT_A_VALID_VAULT".toByteArray(),
            password = "StrongVaultPassword!26"
        )
        assertTrue(corrupt is VaultResult.Failure)
        assertEquals(VaultOperationError.INVALID_FORMAT, (corrupt as VaultResult.Failure).error)
    }
}
