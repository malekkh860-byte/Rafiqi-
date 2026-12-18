package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.security.DeveloperKeyVault
import com.example.security.VaultOperationError
import com.example.security.VaultResult
import com.example.security.VaultStatus
import com.example.ui.components.DamasceneStarDivider
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.DamasceneEmerald
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.localize
import com.example.ui.theme.tr

@Composable
fun DeveloperKeyVaultCard(
    accountUid: String,
    accountEmail: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appLang = LocalAppLanguage.current

    var vaultStatus by remember(accountUid) {
        mutableStateOf(DeveloperKeyVault.inspectVault(context, accountUid))
    }
    var unlockedKey by remember(accountUid) { mutableStateOf("") }
    var isUnlocked by remember(accountUid) { mutableStateOf(false) }
    var revealKeyText by remember { mutableStateOf(false) }

    var unlockPassword by remember { mutableStateOf("") }
    var newKeyMaterial by remember { mutableStateOf("") }
    var newVaultPassword by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isErrorMsg by remember { mutableStateOf(false) }

    LaunchedEffect(accountUid) {
        vaultStatus = DeveloperKeyVault.inspectVault(context, accountUid)
    }

    DisposableEffect(Unit) {
        onDispose {
            unlockedKey = ""
            isUnlocked = false
            unlockPassword = ""
            newKeyMaterial = ""
            newVaultPassword = ""
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val raw = DeveloperKeyVault.readRawVaultBytes(context, accountUid)
        if (raw == null) {
            isErrorMsg = true
            statusMessage = localize(appLang, "لا يوجد ملف مفتاح محفوظ للتصدير.", "No encrypted key file stored to export.")
            return@rememberLauncherForActivityResult
        }
        val wrote = runCatching {
            context.contentResolver.openOutputStream(uri)?.use { it.write(raw) }
        }.isSuccess
        isErrorMsg = !wrote
        statusMessage = if (wrote) {
            localize(appLang, "تم تصدير ملف المفتاح المشفر (.enc) بنجاح.", "Encrypted key file (.enc) exported successfully.")
        } else {
            localize(appLang, "تعذر كتابة الملف المختار.", "Unable to write to the selected file.")
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val pass = unlockPassword.ifBlank { newVaultPassword }
        if (pass.length < 6) {
            isErrorMsg = true
            statusMessage = localize(
                appLang,
                "أدخل كلمة سر الملف (٦ أحرف فأكثر) ثم أعد الاستيراد.",
                "Enter the vault password (6+ characters) first, then import again."
            )
            return@rememberLauncherForActivityResult
        }
        val rawBytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull()
        if (rawBytes == null) {
            isErrorMsg = true
            statusMessage = localize(appLang, "تعذر قراءة الملف المختار.", "Unable to read selected file.")
            return@rememberLauncherForActivityResult
        }
        when (val res = DeveloperKeyVault.importAndVerifyBytes(context, accountUid, rawBytes, pass)) {
            is VaultResult.Success -> {
                vaultStatus = DeveloperKeyVault.inspectVault(context, accountUid)
                unlockedKey = res.data
                isUnlocked = true
                unlockPassword = ""
                isErrorMsg = false
                statusMessage = localize(appLang, "تم استيراد المفتاح وفك تشفيره بحسابك بنجاح.", "Encrypted key imported and verified with your Google account.")
            }
            is VaultResult.Failure -> {
                isErrorMsg = true
                statusMessage = vaultErrorText(res.error, appLang)
            }
        }
    }

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Filled.Key,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr("خزنة مفتاح التوقيع المشفرة", "Encrypted Signing Key Vault"),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        isUnlocked -> DamasceneEmerald.copy(alpha = 0.2f)
                        vaultStatus.hasStoredVault -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = when {
                            isUnlocked -> tr("مفتوح", "Unlocked")
                            vaultStatus.hasStoredVault -> tr("مقفل AES-256", "AES-256 Locked")
                            else -> tr("فارغ", "Empty")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = tr(
                    "يتم تشفير مفتاح التوقيع بـ AES-256-GCM وربطه بمعرف حسابك في جوجل وكلمة سر لا تُخزّن مطلقاً.",
                    "Signing keys are encrypted with AES-256-GCM and cryptographically bound to your Google Account UID and a password that is never stored."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (accountEmail.isNotBlank() || accountUid.isNotBlank()) {
                Text(
                    text = "${tr("الحساب المرتبط", "Bound Account")}: ${accountEmail.ifBlank { accountUid.take(10) }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (isUnlocked) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr("محتوى المفتاح المفكوك", "Decrypted Key Material"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { revealKeyText = !revealKeyText }) {
                                Icon(
                                    imageVector = if (revealKeyText) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = tr("إظهار أو إخفاء", "Show or hide")
                                )
                            }
                        }
                        Text(
                            text = if (revealKeyText) unlockedKey else "•••••••••••••••••••••••••••••• (${unlockedKey.length} ${tr("حرفاً", "chars")})",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("SigningKey", unlockedKey))
                                    Toast.makeText(
                                        context,
                                        localize(appLang, "تم نسخ المفتاح مؤقتاً", "Key copied to clipboard"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("vault_copy_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("نسخ", "Copy"))
                            }
                            Button(
                                onClick = {
                                    unlockedKey = ""
                                    isUnlocked = false
                                    revealKeyText = false
                                    isErrorMsg = false
                                    statusMessage = localize(appLang, "تم إقفال الخزنة ومسح الذاكرة المؤقتة.", "Vault locked and memory cleared.")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("vault_lock_button")
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("إقفال", "Lock"))
                            }
                        }
                    }
                }
            } else if (vaultStatus.hasStoredVault) {
                OutlinedTextField(
                    value = unlockPassword,
                    onValueChange = { unlockPassword = it },
                    label = { Text(tr("كلمة سر فتح الخزنة", "Vault Unlock Password")) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_unlock_password_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            when (val res = DeveloperKeyVault.unlockStored(context, accountUid, unlockPassword)) {
                                is VaultResult.Success -> {
                                    unlockedKey = res.data
                                    isUnlocked = true
                                    unlockPassword = ""
                                    isErrorMsg = false
                                    statusMessage = localize(appLang, "تم فك التشفير بنجاح.", "Decrypted successfully.")
                                }
                                is VaultResult.Failure -> {
                                    isErrorMsg = true
                                    statusMessage = vaultErrorText(res.error, appLang)
                                }
                            }
                        },
                        enabled = accountUid.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("vault_unlock_button")
                    ) {
                        Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr("فتح الخزنة", "Unlock Vault"))
                    }
                    OutlinedButton(
                        onClick = {
                            if (DeveloperKeyVault.deleteVault(context, accountUid)) {
                                vaultStatus = DeveloperKeyVault.inspectVault(context, accountUid)
                                unlockedKey = ""
                                isUnlocked = false
                                unlockPassword = ""
                                isErrorMsg = false
                                statusMessage = localize(appLang, "تم حذف ملف المفتاح من الجهاز.", "Vault file deleted from device.")
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("vault_delete_button")
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = tr("حذف الخزنة", "Delete vault"))
                    }
                }
            }

            DamasceneStarDivider()

            Text(
                text = if (vaultStatus.hasStoredVault) {
                    tr("استبدال أو حفظ مفتاح جديد بالخزنة", "Store or Replace Key in Vault")
                } else {
                    tr("تشفير وحفظ مفتاح التوقيع بالخزنة", "Encrypt & Save Signing Key")
                },
                style = MaterialTheme.typography.titleSmall
            )

            OutlinedTextField(
                value = newKeyMaterial,
                onValueChange = { newKeyMaterial = it },
                label = { Text(tr("نص المفتاح أو البصمة المشفرة", "Signing key payload (PKCS#12 / Base64)")) },
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vault_key_payload_input")
            )

            OutlinedTextField(
                value = newVaultPassword,
                onValueChange = { newVaultPassword = it },
                label = { Text(tr("كلمة سر التشفير (٦ أحرف فأكثر)", "Encryption password (6+ chars)")) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vault_new_password_input")
            )

            Button(
                onClick = {
                    when (
                        val res = DeveloperKeyVault.saveEncrypted(
                            context = context,
                            uid = accountUid,
                            email = accountEmail,
                            password = newVaultPassword,
                            plaintext = newKeyMaterial.trim()
                        )
                    ) {
                        is VaultResult.Success -> {
                            vaultStatus = res.data.copy(isUnlocked = false, unlockedContent = "")
                            unlockedKey = res.data.unlockedContent
                            isUnlocked = true
                            newKeyMaterial = ""
                            newVaultPassword = ""
                            isErrorMsg = false
                            statusMessage = localize(
                                appLang,
                                "تم تشفير المفتاح وربطه بحسابك في جوجل بنجاح.",
                                "Signing key encrypted and bound to your Google Account."
                            )
                        }
                        is VaultResult.Failure -> {
                            isErrorMsg = true
                            statusMessage = vaultErrorText(res.error, appLang)
                        }
                    }
                },
                enabled = accountUid.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("vault_save_button")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(tr("تشفير وحفظ بالخزنة", "Encrypt & Save to Vault"))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { exportLauncher.launch("rafeeqi_signing_vault.enc") },
                    enabled = vaultStatus.hasStoredVault && accountUid.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("vault_export_button")
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("تصدير .enc", "Export .enc"))
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("*/*")) },
                    enabled = accountUid.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("vault_import_button")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("استيراد .enc", "Import .enc"))
                }
            }

            if (statusMessage != null) {
                Text(
                    text = statusMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isErrorMsg) MaterialTheme.colorScheme.error else DamasceneEmerald
                )
            }

            Text(
                text = tr(
                    "لبناء APK موقّع عبر GitHub Actions (.github/workflows/build.yml)، يُقرأ السر عبر أسرار المستودع أو AI Studio Secrets دون تضمينه في الشيفرة.",
                    "For APK builds via GitHub Actions (.github/workflows/build.yml), release signing reads repository or AI Studio Secrets without embedding keys in source files."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun vaultErrorText(err: VaultOperationError, lang: AppLanguage): String = when (err) {
    VaultOperationError.EMPTY_CONTENT -> localize(lang, "يرجى إدخال نص المفتاح أولاً.", "Please enter key material first.")
    VaultOperationError.WEAK_PASSWORD -> localize(lang, "كلمة السر يجب أن تكون ٦ أحرف على الأقل.", "Password must be at least 6 characters.")
    VaultOperationError.NO_ACCOUNT_SIGNED_IN -> localize(lang, "سجّل الدخول بحساب جوجل لربط الخزنة به.", "Sign in with Google to bind your encrypted vault.")
    VaultOperationError.VAULT_NOT_FOUND -> localize(lang, "لم يُعثر على خزنة محفوظة لهذا الحساب.", "No saved vault found for this Google account.")
    VaultOperationError.WRONG_PASSWORD_OR_ACCOUNT -> localize(lang, "كلمة السر غير صحيحة أو الملف مرتبط بحساب جوجل آخر.", "Wrong password or vault is bound to a different Google account.")
    VaultOperationError.INVALID_FORMAT -> localize(lang, "صيغة ملف الخزنة غير صالحة أو تالفة.", "Vault file format is invalid or corrupted.")
    VaultOperationError.IO_FAILURE -> localize(lang, "حدث خطأ أثناء القراءة أو الكتابة.", "Storage read/write error occurred.")
}
