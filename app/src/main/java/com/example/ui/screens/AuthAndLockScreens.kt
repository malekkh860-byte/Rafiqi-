package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Games
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.components.AblaqOrnamentStrip
import com.example.ui.components.DamasceneStarDivider
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.localize
import com.example.ui.theme.tr
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun AuthScreen(
    currentLanguage: AppLanguage,
    onToggleLanguage: (AppLanguage) -> Unit,
    onSignedIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LiquidGlassBackdrop(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                val nextLang = if (currentLanguage == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("auth_language_toggle")
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onToggleLanguage(nextLang) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = tr("تغيير اللغة", "Switch language"),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = nextLang.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LiquidGlassCard(
                modifier = Modifier.widthIn(max = 540.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_damascus_banner_1797605373877),
                        contentDescription = tr(
                            "لوحة تراثية لمدينة دمشق القديمة وقاسيون والياسمين الشامي",
                            "Traditional artwork of Old Damascus, Mount Qasioun, and jasmine"
                        ),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x550E2F1E), Color(0xDD0B2417))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = tr("رفيقي", "Rafeeqi"),
                            style = MaterialTheme.typography.displaySmall,
                            color = Color(0xFFFBF7EE),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tr(
                                "الرفيق الشامي المتكامل • تصميم سائل زجاجي",
                                "Syrian Companion • Liquid Glass Edition"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFFE5C165)
                        )
                    }
                }

                AblaqOrnamentStrip()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tr(
                            "سجّل الدخول لحفظ صلواتك وتسبيحاتك واللعب مع أصدقائك",
                            "Sign in to sync your prayers, Tasbeeh, and play with friends"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    AuthFeatureRow(
                        icon = Icons.Outlined.Mosque,
                        text = tr(
                            "الرزنامة السورية، القرآن والتفسير، التجويد، والأذكار",
                            "Syrian Almanac, Quran & Tafsir, Tajweed, and Adhkar"
                        )
                    )
                    AuthFeatureRow(
                        icon = Icons.Outlined.CloudDone,
                        text = tr(
                            "مزامنة سحابية فورية لعداد الصلوات والمسبحة",
                            "Cloud sync for Prayer Tracker (Duha–Isha) & Tasbeeh"
                        )
                    )
                    AuthFeatureRow(
                        icon = Icons.Outlined.Games,
                        text = tr(
                            "ألعاب ذكاء فردية وجماعية: شطرنج، داما، منقلة وأربع في صف",
                            "Solo AI & Online Friends games: Chess, Dama, Mancala & Connect 4"
                        )
                    )
                    AuthFeatureRow(
                        icon = Icons.Outlined.AutoAwesome,
                        text = tr(
                            "حارس أذكار المنزل، حدث اليوم، البوصلة والمسبحة",
                            "Home Entry/Exit Adhkar Alerts, Daily Events & Field Tools"
                        )
                    )

                    DamasceneStarDivider()

                    if (errorMessage != null) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (activity == null || loading) return@Button
                            loading = true
                            errorMessage = null
                            scope.launch {
                                try {
                                    val webClientIdRes = context.resources.getIdentifier(
                                        "default_web_client_id",
                                        "string",
                                        context.packageName
                                    )
                                    val webClientId = if (webClientIdRes != 0) {
                                        context.getString(webClientIdRes).trim()
                                    } else {
                                        ""
                                    }
                                    if (webClientId.isEmpty()) {
                                        errorMessage = localize(
                                            currentLanguage,
                                            "إعدادات تسجيل الدخول عبر جوجل غير مكتملة (google-services.json مفقود أو لا يحتوي على Web Client ID).",
                                            "Google Sign-In configuration is missing (google-services.json is absent or lacks a Web Client ID)."
                                        )
                                        return@launch
                                    }
                                    val cm = CredentialManager.create(activity)
                                    val googleOption = GetSignInWithGoogleOption.Builder(webClientId).build()
                                    val request = GetCredentialRequest.Builder()
                                        .addCredentialOption(googleOption)
                                        .build()
                                    val result = cm.getCredential(activity, request)
                                    val cred = result.credential
                                    if (cred is CustomCredential &&
                                        cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                    ) {
                                        val tokenCred = GoogleIdTokenCredential.createFrom(cred.data)
                                        val firebaseCred = GoogleAuthProvider.getCredential(tokenCred.idToken, null)
                                        Firebase.auth.signInWithCredential(firebaseCred).await()
                                        onSignedIn()
                                    } else {
                                        errorMessage = localize(
                                            currentLanguage,
                                            "تعذر استلام بيانات اعتماد جوجل الصالحة.",
                                            "Received unexpected credential type."
                                        )
                                    }
                                } catch (e: GetCredentialCancellationException) {
                                    errorMessage = localize(currentLanguage, "تم إلغاء تسجيل الدخول.", "Sign-in was cancelled.")
                                } catch (e: GetCredentialException) {
                                    errorMessage = e.localizedMessage ?: localize(
                                        currentLanguage,
                                        "تعذر تسجيل الدخول عبر جوجل. تأكد من توفر خدمات جوجل على الجهاز.",
                                        "Google Sign-In failed. Ensure Google Play Services are available."
                                    )
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    errorMessage = e.localizedMessage ?: localize(
                                        currentLanguage,
                                        "حدث خطأ أثناء تسجيل الدخول.",
                                        "Authentication error occurred."
                                    )
                                } finally {
                                    loading = false
                                }
                            }
                        },
                        enabled = !loading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = tr("تسجيل الدخول بحساب جوجل", "Sign in with Google"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    Text(
                        text = tr("صناعة بواسطة مالك خلوف", "Made by Malek Khallouf"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureRow(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun PinLockOverlayScreen(
    onVerifyPin: (String) -> Boolean,
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier
) {
    var entered by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val appLang = LocalAppLanguage.current

    LiquidGlassBackdrop(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassCard(
                modifier = Modifier.widthIn(max = 420.dp),
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = tr("قفل البرنامج", "App Lock"),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Text(
                        text = tr("قفل رفيقي", "Rafeeqi Lock"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = tr("أدخل رمز المرور المكون من ٤ أرقام", "Enter your 4-digit PIN"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { idx ->
                            val filled = idx < entered.length
                            Surface(
                                shape = CircleShape,
                                color = if (filled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                },
                                border = BorderStroke(
                                    1.5.dp,
                                    if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.size(18.dp)
                            ) {}
                        }
                    }

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    val appendDigit: (String) -> Unit = { digit ->
                        if (entered.length < 4) {
                            errorMsg = null
                            val next = entered + digit
                            entered = next
                            if (next.length == 4) {
                                if (onVerifyPin(next)) {
                                    onUnlocked()
                                } else {
                                    errorMsg = localize(appLang, "الرمز غير صحيح، حاول مجدداً", "Incorrect PIN, try again")
                                    entered = ""
                                }
                            }
                        }
                    }

                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                            ) {
                                row.forEach { digit ->
                                    PinKeyButton(
                                        label = digit,
                                        onClick = { appendDigit(digit) }
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.size(64.dp))
                            PinKeyButton(
                                label = "0",
                                onClick = { appendDigit("0") }
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.size(64.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (entered.isNotEmpty()) {
                                            entered = entered.dropLast(1)
                                            errorMsg = null
                                        }
                                    },
                                    modifier = Modifier.testTag("pin_backspace_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = tr("مسح", "Delete")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinKeyButton(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .size(64.dp)
            .testTag("pin_key_$label")
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
