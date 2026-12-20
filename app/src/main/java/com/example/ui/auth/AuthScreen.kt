package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.components.TactileButton
import com.example.ui.theme.LocalLingoColors
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    if (credentialManager == null) {
        onAuthError("Bu cihazda Google Kimlik Yöneticisi kullanılamıyor. E-posta veya Misafir Modu ile devam edebilirsin.")
        return
    }
    val activity = context.findActivity() ?: run {
        onAuthError("Google ile giriş için etkinlik penceresi bulunamadı.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Giriş yapılandırması eksik: default_web_client_id bulunamadı.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Beklenmeyen kimlik bilgisi türü.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled: ${e.message}", e)
            onAuthCancelled()
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google credentials available: ${e.message}", e)
            onAuthError("Cihazda kullanılabilir Google hesabı bulunamadı. E-posta veya Misafir Modu ile devam edebilirsin.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google ile giriş başarısız oldu.")
        }
    }
}

private fun signInWithOAuthProvider(
    context: Context,
    providerId: String,
    providerDisplayName: String,
    extraHintEmail: String? = null,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    val activity = context.findActivity() ?: run {
        onAuthError("$providerDisplayName giriş penceresi başlatılamadı.")
        return
    }
    val builder = OAuthProvider.newBuilder(providerId)
    if (!extraHintEmail.isNullOrBlank()) {
        builder.addCustomParameter("login_hint", extraHintEmail)
    }
    if (providerId == "apple.com") {
        builder.setScopes(listOf("email", "name"))
    } else if (providerId == "facebook.com") {
        builder.setScopes(listOf("email", "public_profile"))
    } else if (providerId == "microsoft.com") {
        builder.setScopes(listOf("User.Read"))
    }

    scope.launch {
        try {
            val pending = Firebase.auth.pendingAuthResult
            if (pending != null) {
                pending.await()
                onAuthSuccess()
            } else {
                Firebase.auth.startActivityForSignInWithProvider(activity, builder.build()).await()
                onAuthSuccess()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthException) {
            Log.w("Auth", "$providerDisplayName FirebaseAuthException: ${e.errorCode} ${e.message}")
            val friendly = when (e.errorCode) {
                "ERROR_OPERATION_NOT_ALLOWED" ->
                    "$providerDisplayName sağlayıcısı Firebase konsolunda henüz aktif değil. E-posta / Şifre, Google veya Misafir Modu ile devam edebilirsin."
                "ERROR_WEB_CONTEXT_CANCELED" ->
                    "$providerDisplayName girişi iptal edildi."
                else ->
                    e.localizedMessage ?: "$providerDisplayName ile giriş yapılamadı."
            }
            onAuthError(friendly)
        } catch (e: Exception) {
            Log.e("Auth", "$providerDisplayName sign-in failed", e)
            onAuthError(
                "$providerDisplayName ile giriş başlatılamadı (${e.localizedMessage ?: "Sağlayıcı yapılandırılmamış"}). E-posta/Şifre, Google veya Misafir Modu kullanabilirsin."
            )
        }
    }
}

fun signOutFromApp(
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun AuthScreen(
    initialCourseCode: String = "en",
    onSelectCourseLanguage: (String) -> Unit = {},
    onStartGuestMode: () -> Unit = {},
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val lingoColors = LocalLingoColors.current

    var isSignInTab by remember { mutableIntStateOf(0) } // 0 = Kayıt Ol, 1 = Giriş Yap
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var selectedLang by remember(initialCourseCode) { mutableStateOf(initialCourseCode) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val cardAlpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        cardAlpha.animateTo(1f, tween(260))
    }

    val quickLanguages = remember {
        listOf(
            Triple("en", "🇬🇧", "İngilizce"),
            Triple("de", "🇩🇪", "Almanca"),
            Triple("es", "🇪🇸", "İspanyolca"),
            Triple("ja", "🇯🇵", "Japonca"),
            Triple("tr", "🇹🇷", "Türkçe")
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = lingoColors.navyDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            lingoColors.navyDeep,
                            lingoColors.navyContainer
                        )
                    )
                )
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .graphicsLayer { alpha = cardAlpha.value },
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Reference Photo + Sleek Emblem Strip
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF171A3D),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_signin_reference),
                            contentDescription = "LingoHop Kayıt ve Giriş Görseli",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                                .clip(RoundedCornerShape(24.dp))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x6613112B),
                                            Color(0xDD13112B)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_logo_lingohop_clean),
                                contentDescription = "LingoHop Logosu",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "LingoHop",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Her gün bir kelime, her gün bir adım.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD6F5F1)
                                )
                            }
                        }
                    }
                }

                // Zero-pressure Guest Mode Banner (Right up front!)
                Surface(
                    onClick = onStartGuestMode,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(20.dp),
                    color = lingoColors.emerald,
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guest_mode_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RocketLaunch,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Misafir Olarak Hemen Başla",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Hesap açmadan tüm dersleri, mini oyunları ve LingoHop Agent'ı kullan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Başla",
                            tint = Color.White
                        )
                    }
                }

                // Warm Cream Registration / Sign-In Card matching Kayıt Formu.png
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = lingoColors.warmCream,
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Mode Segmented Pill: Kayıt Ol | Giriş Yap
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFEDE8F6))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AuthModeTab(
                                label = "Hesap Oluştur",
                                selected = isSignInTab == 0,
                                onClick = {
                                    isSignInTab = 0
                                    errorMessage = null
                                },
                                modifier = Modifier.weight(1f)
                            )
                            AuthModeTab(
                                label = "Giriş Yap",
                                selected = isSignInTab == 1,
                                onClick = {
                                    isSignInTab = 1
                                    errorMessage = null
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Text(
                            text = if (isSignInTab == 0) {
                                "Dil öğrenmeye başla"
                            } else {
                                "Tekrar hoş geldin!"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = lingoColors.navyDeep
                        )
                        Text(
                            text = if (isSignInTab == 0) {
                                "Ücretsiz hesap oluştur ya da dilediğin platformla bağlan."
                            } else {
                                "İlerlemen, altınların ve kulübün seni bekliyor."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF635F7D)
                        )

                        AnimatedVisibility(visible = isSignInTab == 0) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Ad soyad") },
                                placeholder = { Text("Örn. Ahmet Yılmaz") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = lingoColors.coral)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color(0xFFF3F0FA),
                                    focusedBorderColor = lingoColors.coral,
                                    unfocusedBorderColor = Color(0xFFE0D9EE),
                                    focusedTextColor = lingoColors.navyDeep,
                                    unfocusedTextColor = lingoColors.navyDeep
                                ),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_fullname_input")
                            )
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("E-posta") },
                            placeholder = { Text("ornek@eposta.com") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Email, contentDescription = null, tint = lingoColors.indigo)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color(0xFFF3F0FA),
                                focusedBorderColor = lingoColors.coral,
                                unfocusedBorderColor = Color(0xFFE0D9EE),
                                focusedTextColor = lingoColors.navyDeep,
                                unfocusedTextColor = lingoColors.navyDeep
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Şifre (en az 6 karakter)") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = lingoColors.emerald)
                            },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Şifreyi göster",
                                        tint = Color(0xFF635F7D)
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color(0xFFF3F0FA),
                                focusedBorderColor = lingoColors.coral,
                                unfocusedBorderColor = Color(0xFFE0D9EE),
                                focusedTextColor = lingoColors.navyDeep,
                                unfocusedTextColor = lingoColors.navyDeep
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input")
                        )

                        if (isSignInTab == 0) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Öğrenmek istediğin dil:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = lingoColors.navyDeep
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    quickLanguages.forEach { (code, flag, name) ->
                                        val active = selectedLang == code
                                        Surface(
                                            onClick = {
                                                selectedLang = code
                                                onSelectCourseLanguage(code)
                                            },
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (active) lingoColors.navyDeep else Color(0xFFF3F0FA),
                                            border = BorderStroke(
                                                1.5.dp,
                                                if (active) lingoColors.coral else Color(0xFFE0D9EE)
                                            )
                                        ) {
                                            Text(
                                                text = "$flag $name",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (active) Color.White else lingoColors.navyDeep,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (errorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = lingoColors.wrongBg,
                                border = BorderStroke(1.5.dp, lingoColors.wrongBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = lingoColors.wrongText,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        // Primary Coral-Tangerine CTA
                        TactileButton(
                            onClick = {
                                val trimmedEmail = email.trim()
                                val trimmedName = fullName.trim()
                                if (trimmedEmail.isBlank() || !trimmedEmail.contains("@")) {
                                    errorMessage = "Lütfen geçerli bir e-posta adresi gir."
                                    return@TactileButton
                                }
                                if (password.length < 6) {
                                    errorMessage = "Şifre en az 6 karakter olmalıdır."
                                    return@TactileButton
                                }
                                errorMessage = null
                                isLoading = true
                                scope.launch {
                                    try {
                                        if (isSignInTab == 0) {
                                            val result = Firebase.auth
                                                .createUserWithEmailAndPassword(trimmedEmail, password)
                                                .await()
                                            if (trimmedName.isNotBlank()) {
                                                result.user?.updateProfile(
                                                    userProfileChangeRequest { displayName = trimmedName }
                                                )?.await()
                                            }
                                        } else {
                                            Firebase.auth
                                                .signInWithEmailAndPassword(trimmedEmail, password)
                                                .await()
                                        }
                                        isLoading = false
                                        onAuthSuccess()
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (e: Exception) {
                                        isLoading = false
                                        errorMessage = e.localizedMessage
                                            ?: "E-posta ile işlem tamamlanamadı."
                                    }
                                }
                            },
                            enabled = !isLoading,
                            fillWidth = true,
                            containerColor = lingoColors.coral,
                            shadowColor = lingoColors.coralDark,
                            modifier = Modifier.testTag("email_auth_submit_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("İŞLEM YAPILIYOR...")
                            } else {
                                Text(
                                    if (isSignInTab == 0) "Ücretsiz hesap oluştur" else "E-posta ile Giriş Yap"
                                )
                            }
                        }

                        Text(
                            text = "veya aşağıdaki hesaplarla bağlan:",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF635F7D),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Row 1: Google (optional!), Apple, Facebook
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SocialProviderButton(
                                label = "Google",
                                badge = "G",
                                badgeBg = Color(0xFFEA4335),
                                enabled = !isLoading,
                                onClick = {
                                    errorMessage = null
                                    isLoading = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            isLoading = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = { isLoading = false }
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("google_sign_in_button")
                            )

                            SocialProviderButton(
                                label = "Apple",
                                badge = "",
                                badgeBg = Color(0xFF111827),
                                enabled = !isLoading,
                                onClick = {
                                    errorMessage = null
                                    isLoading = true
                                    signInWithOAuthProvider(
                                        context = context,
                                        providerId = "apple.com",
                                        providerDisplayName = "Apple",
                                        scope = scope,
                                        onAuthSuccess = {
                                            isLoading = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        }
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("apple_sign_in_button")
                            )

                            SocialProviderButton(
                                label = "Facebook",
                                badge = "f",
                                badgeBg = Color(0xFF1877F2),
                                enabled = !isLoading,
                                onClick = {
                                    errorMessage = null
                                    isLoading = true
                                    signInWithOAuthProvider(
                                        context = context,
                                        providerId = "facebook.com",
                                        providerDisplayName = "Facebook",
                                        scope = scope,
                                        onAuthSuccess = {
                                            isLoading = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        }
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("facebook_sign_in_button")
                            )
                        }

                        // Row 2: Hotmail / Outlook (Microsoft) & Skype
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SocialProviderButton(
                                label = "Hotmail / Outlook",
                                badge = "H",
                                badgeBg = Color(0xFF0078D4),
                                enabled = !isLoading,
                                onClick = {
                                    errorMessage = null
                                    isLoading = true
                                    signInWithOAuthProvider(
                                        context = context,
                                        providerId = "microsoft.com",
                                        providerDisplayName = "Hotmail / Microsoft",
                                        extraHintEmail = email.trim().takeIf { it.contains("hotmail") || it.contains("outlook") },
                                        scope = scope,
                                        onAuthSuccess = {
                                            isLoading = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        }
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hotmail_sign_in_button")
                            )

                            SocialProviderButton(
                                label = "Skype",
                                badge = "S",
                                badgeBg = Color(0xFF00AFF0),
                                enabled = !isLoading,
                                onClick = {
                                    errorMessage = null
                                    isLoading = true
                                    signInWithOAuthProvider(
                                        context = context,
                                        providerId = "microsoft.com",
                                        providerDisplayName = "Skype",
                                        scope = scope,
                                        onAuthSuccess = {
                                            isLoading = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        }
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("skype_sign_in_button")
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = lingoColors.emerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Hesap açmadan da misafir olarak tüm kursları deneyebilirsin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF635F7D)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) lingoColors.navyDeep else Color.Transparent)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) Color.White else Color(0xFF635F7D)
        )
    }
}

@Composable
private fun SocialProviderButton(
    label: String,
    badge: String,
    badgeBg: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, Color(0xFFE0D9EE)),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(badgeBg)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D1B3A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
