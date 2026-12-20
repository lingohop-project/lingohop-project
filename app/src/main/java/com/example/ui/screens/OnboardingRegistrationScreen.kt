package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.TactileButton
import com.example.ui.theme.LocalLingoColors
import kotlinx.coroutines.delay

@Composable
fun OnboardingRegistrationScreen(
    initialEmail: String,
    initialDisplayName: String,
    isSaving: Boolean,
    errorMessage: String?,
    formCompletedSuccess: Boolean,
    onSubmitProfile: (
        email: String,
        firstName: String,
        surname: String,
        nickname: String,
        phoneNumber: String,
        password: String
    ) -> Unit,
    onCelebrationFinished: () -> Unit
) {
    val lingoColors = LocalLingoColors.current

    val nameParts = remember(initialDisplayName) {
        initialDisplayName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    }

    var email by remember(initialEmail) { mutableStateOf(initialEmail) }
    var firstName by remember(nameParts) { mutableStateOf(nameParts.firstOrNull() ?: "") }
    var surname by remember(nameParts) { mutableStateOf(nameParts.drop(1).joinToString(" ")) }
    var nickname by remember(nameParts) { mutableStateOf(nameParts.firstOrNull() ?: "") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val isFormValid = email.trim().length >= 3 &&
        firstName.trim().isNotEmpty() &&
        surname.trim().isNotEmpty() &&
        nickname.trim().length >= 2 &&
        phoneNumber.trim().length >= 5 &&
        password.length >= 4

    AnimatedContent(
        targetState = formCompletedSuccess,
        transitionSpec = {
            fadeIn(tween(240)) togetherWith fadeOut(tween(180))
        },
        label = "onboarding_completion_switch"
    ) { completed ->
        if (completed) {
            FormCompletionCelebration(
                nickname = nickname.ifBlank { firstName },
                onFinished = onCelebrationFinished
            )
        } else {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.navigationBarsPadding()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.5.dp)
                                    .background(lingoColors.border)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                TactileButton(
                                    onClick = {
                                        onSubmitProfile(email, firstName, surname, nickname, phoneNumber, password)
                                    },
                                    enabled = isFormValid && !isSaving,
                                    fillWidth = true,
                                    modifier = Modifier
                                        .widthIn(max = 560.dp)
                                        .testTag("onboarding_submit_button")
                                ) {
                                    if (isSaving) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("PROFİL KAYDEDİLİYOR...")
                                    } else {
                                        Text("PROFİLİ TAMAMLA")
                                    }
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Cool Welcome Header Card
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = lingoColors.navyDeep,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_logo_lingohop_clean),
                                    contentDescription = "LingoHop Logosu",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color(0xFF171A3D))
                                )
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = lingoColors.amberGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "HOŞ GELDİN!",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = lingoColors.amberGoldSoft
                                        )
                                    }
                                    Text(
                                        text = "Öğrenci Kartını Oluştur",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Kulüplere katılmak, oyun oynamak ve liderlik tablosunda yarışmak için bilgilerini gir.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }

                        if (errorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = lingoColors.wrongBg,
                                border = BorderStroke(1.5.dp, lingoColors.wrongBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = lingoColors.wrongText,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        // Name & Surname Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CoolFormField(
                                value = firstName,
                                onValueChange = { firstName = it },
                                label = "Ad",
                                icon = Icons.Rounded.Person,
                                capitalization = KeyboardCapitalization.Words,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("form_first_name")
                            )
                            CoolFormField(
                                value = surname,
                                onValueChange = { surname = it },
                                label = "Soyad",
                                icon = Icons.Rounded.Badge,
                                capitalization = KeyboardCapitalization.Words,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("form_surname")
                            )
                        }

                        CoolFormField(
                            value = nickname,
                            onValueChange = { nickname = it },
                            label = "Kullanıcı Adı (Sıralamada görünür)",
                            icon = Icons.Rounded.AlternateEmail,
                            capitalization = KeyboardCapitalization.None,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_nickname")
                        )

                        CoolFormField(
                            value = email,
                            onValueChange = { email = it },
                            label = "E-posta Adresi",
                            icon = Icons.Rounded.Email,
                            keyboardType = KeyboardType.Email,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_email")
                        )

                        CoolFormField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = "Telefon Numarası",
                            icon = Icons.Rounded.Phone,
                            keyboardType = KeyboardType.Phone,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_phone")
                        )

                        // Password / Study Passcode with strength indicator
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Şifre (en az 4 karakter)") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = lingoColors.royalBlue
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Şifreyi göster/gizle"
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = lingoColors.royalBlue,
                                unfocusedBorderColor = lingoColors.border,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_password")
                        )

                        PasswordStrengthBar(password = password)

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CoolFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = lingoColors.royalBlue
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = lingoColors.royalBlue,
            unfocusedBorderColor = lingoColors.border,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = capitalization,
            imeAction = ImeAction.Next
        ),
        modifier = modifier
    )
}

@Composable
private fun PasswordStrengthBar(password: String) {
    val lingoColors = LocalLingoColors.current
    val (fraction, label, barColor) = when {
        password.isEmpty() -> Triple(0.05f, "Kişisel bir şifre belirle", lingoColors.border)
        password.length < 4 -> Triple(0.3f, "Çok kısa (en az 4 karakter)", lingoColors.coral)
        password.length < 8 -> Triple(0.65f, "İyi şifre", lingoColors.amberGold)
        else -> Triple(1f, "Güçlü şifre", lingoColors.emerald)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = fraction
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(barColor)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (password.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else barColor
        )
    }
}

/**
 * Celebratory GPU-accelerated completion animation shown right after submitting the registration form.
 */
@Composable
private fun FormCompletionCelebration(
    nickname: String,
    onFinished: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val badgeScale = remember { Animatable(0.35f) }
    val contentAlpha = remember { Animatable(0f) }

    val pulseTransition = rememberInfiniteTransition(label = "ring_pulse")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_scale"
    )

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(1f, tween(200))
        badgeScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
        delay(1250L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .padding(24.dp)
                .graphicsLayer { alpha = contentAlpha.value }
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(168.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .graphicsLayer {
                            scaleX = ringScale
                            scaleY = ringScale
                        }
                        .clip(CircleShape)
                        .border(4.dp, lingoColors.amberGold.copy(alpha = 0.45f), CircleShape)
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(116.dp)
                        .graphicsLayer {
                            scaleX = badgeScale.value
                            scaleY = badgeScale.value
                        }
                        .clip(CircleShape)
                        .background(lingoColors.emerald)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Profil tamamlandı",
                        tint = Color.White,
                        modifier = Modifier.size(58.dp)
                    )
                }
            }

            Text(
                text = "Hoş geldin, $nickname!",
                style = MaterialTheme.typography.displaySmall,
                color = lingoColors.royalBlue,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Profilin hazır! Uygulamayı tam verimle kullanabilmen için 30 saniyelik hızlı rehber açılıyor.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 400.dp)
            )
        }
    }
}
