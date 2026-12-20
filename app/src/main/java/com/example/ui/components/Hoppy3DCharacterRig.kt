package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

enum class HoppyEmotion {
    HAPPY,
    SPEAKING,
    LISTENING,
    THINKING,
    EXCITED,
    LOVE,
    SMART,
    CALLING
}

fun hoppyEmotionFromMood(
    mood: String,
    isSpeaking: Boolean = false,
    isListening: Boolean = false,
    isThinking: Boolean = false
): HoppyEmotion = when {
    isSpeaking -> HoppyEmotion.SPEAKING
    isListening -> HoppyEmotion.LISTENING
    isThinking -> HoppyEmotion.THINKING
    mood.equals("love", ignoreCase = true) || mood.equals("warm", ignoreCase = true) -> HoppyEmotion.LOVE
    mood.equals("excited", ignoreCase = true) || mood.equals("celebrate", ignoreCase = true) -> HoppyEmotion.EXCITED
    mood.equals("smart", ignoreCase = true) || mood.equals("proud", ignoreCase = true) || mood.equals("curious", ignoreCase = true) -> HoppyEmotion.SMART
    else -> HoppyEmotion.HAPPY
}

/**
 * High-craft interactive 3D-shaded Hoppy character rig rendered in Jetpack Compose.
 * Features:
 * - Real-time PCM audio-amplitude lip-sync (`speechAmplitude`) + syllable emphasis brow lift
 * - Active listening nods and ear-tilt tracking driven by `userSpeechLevel`
 * - Organic human eye contact with periodic saccadic micro-glances and natural double-blinks
 * - Cinematic volumetric rim lighting, layered sculpted wing feathers, deep glassy iris eyes,
 *   and pro champagne-gold wireless studio headset with status LED
 * - Touch drag to inspect/rotate Hoppy smoothly in 3D space and tap for playful jump & wink
 */
@Composable
fun Hoppy3DCharacterRig(
    emotion: HoppyEmotion,
    modifier: Modifier = Modifier,
    equippedAccessory: String = "",
    showTutorHeadset: Boolean = false,
    interactiveTouch: Boolean = true,
    showStudioStage: Boolean = false,
    speechAmplitude: Float = 0f,
    userSpeechLevel: Float = 0f,
    contentDesc: String = "3D Hareketli Hoppy Öğretmen",
    onTapCharacter: (() -> Unit)? = null
) {
    var dragYaw by remember { mutableFloatStateOf(0f) }
    var dragPitch by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var tapCount by remember { mutableIntStateOf(0) }
    var isBlinking by remember { mutableStateOf(false) }
    var happyWink by remember { mutableStateOf(false) }
    var saccadeX by remember { mutableFloatStateOf(0f) }
    var saccadeY by remember { mutableFloatStateOf(0f) }

    // Natural organic eye blinking + occasional human double-blink
    LaunchedEffect(Unit) {
        var cycle = 0
        while (true) {
            cycle++
            delay(2550L + ((cycle * 479L + tapCount * 317L) % 1650L))
            isBlinking = true
            delay(105L)
            isBlinking = false
            if (cycle % 4 == 0) {
                delay(145L)
                isBlinking = true
                delay(92L)
                isBlinking = false
            }
        }
    }

    // Subtle human-like gaze saccades so eyes never look frozen or robotic
    LaunchedEffect(emotion) {
        var step = 0
        while (true) {
            step++
            val amp = when (emotion) {
                HoppyEmotion.SPEAKING, HoppyEmotion.LISTENING -> 0.09f
                HoppyEmotion.THINKING -> 0.22f
                else -> 0.14f
            }
            val patternX = when (step % 5) {
                0 -> 0f
                1 -> amp * 0.75f
                2 -> -amp * 0.6f
                3 -> amp * 0.25f
                else -> 0f
            }
            val patternY = when (step % 4) {
                0 -> 0f
                1 -> -amp * 0.35f
                2 -> amp * 0.20f
                else -> 0f
            }
            saccadeX = patternX
            saccadeY = patternY
            delay(1300L + ((step * 397L) % 1400L))
        }
    }

    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            happyWink = true
            delay(650L)
            happyWink = false
        }
    }

    val infinite = rememberInfiniteTransition(label = "hoppy_3d_physics")
    val breathPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2900, easing = LinearEasing), RepeatMode.Restart),
        label = "breath_phase"
    )
    val idleSwayPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
        label = "idle_sway"
    )
    val talkPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(380, easing = LinearEasing), RepeatMode.Restart),
        label = "talk_phase"
    )
    val wingPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(960, easing = LinearEasing), RepeatMode.Restart),
        label = "wing_phase"
    )
    val nodPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1350, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "listen_nod"
    )

    val springYaw by animateFloatAsState(
        targetValue = if (isDragging) dragYaw else 0f,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = if (isDragging) 900f else 170f),
        label = "drag_yaw"
    )
    val springPitch by animateFloatAsState(
        targetValue = if (isDragging) dragPitch else 0f,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = if (isDragging) 900f else 170f),
        label = "drag_pitch"
    )
    val tapBounce by animateFloatAsState(
        targetValue = if (happyWink) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.40f, stiffness = 480f),
        label = "tap_bounce"
    )
    val blinkAmount by animateFloatAsState(
        targetValue = if (isBlinking) 1f else 0f,
        animationSpec = tween(durationMillis = 82),
        label = "blink_amount"
    )
    val smoothSpeechAmp by animateFloatAsState(
        targetValue = speechAmplitude.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 65),
        label = "smooth_speech_amp"
    )
    val smoothUserLevel by animateFloatAsState(
        targetValue = userSpeechLevel.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 90),
        label = "smooth_user_level"
    )
    val smoothSaccadeX by animateFloatAsState(
        targetValue = saccadeX,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "saccade_x"
    )
    val smoothSaccadeY by animateFloatAsState(
        targetValue = saccadeY,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "saccade_y"
    )
    val speakMix by animateFloatAsState(
        targetValue = if (emotion == HoppyEmotion.SPEAKING) 1f else 0f,
        animationSpec = tween(220),
        label = "speak_mix"
    )
    val listenMix by animateFloatAsState(
        targetValue = if (emotion == HoppyEmotion.LISTENING) 1f else 0f,
        animationSpec = tween(250),
        label = "listen_mix"
    )
    val thinkMix by animateFloatAsState(
        targetValue = if (emotion == HoppyEmotion.THINKING) 1f else 0f,
        animationSpec = tween(280),
        label = "think_mix"
    )
    val exciteMix by animateFloatAsState(
        targetValue = if (emotion == HoppyEmotion.EXCITED || emotion == HoppyEmotion.LOVE || emotion == HoppyEmotion.CALLING) 1f else 0f,
        animationSpec = tween(260),
        label = "excite_mix"
    )

    val auraColor by animateColorAsState(
        targetValue = when (emotion) {
            HoppyEmotion.SPEAKING -> Color(0xFF3BF0FF)
            HoppyEmotion.LISTENING -> Color(0xFF22C55E)
            HoppyEmotion.THINKING -> Color(0xFFA78BFA)
            HoppyEmotion.LOVE -> Color(0xFFFF6B8B)
            HoppyEmotion.EXCITED, HoppyEmotion.CALLING -> Color(0xFFF5D08A)
            HoppyEmotion.SMART -> Color(0xFF38BDF8)
            HoppyEmotion.HAPPY -> Color(0xFF10B981)
        },
        animationSpec = tween(320),
        label = "hoppy_aura"
    )

    val interactionModifier = if (interactiveTouch) {
        Modifier
            .pointerInput(Unit) {
                detectTapGestures {
                    tapCount++
                    onTapCharacter?.invoke()
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = {
                        isDragging = false
                        dragYaw = 0f
                        dragPitch = 0f
                    },
                    onDragCancel = {
                        isDragging = false
                        dragYaw = 0f
                        dragPitch = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragYaw = (dragYaw + dragAmount.x * 0.28f).coerceIn(-30f, 30f)
                        dragPitch = (dragPitch + dragAmount.y * 0.22f).coerceIn(-20f, 20f)
                    }
                )
            }
    } else {
        Modifier
    }

    val crestPath = remember { Path() }
    val leftWingPath = remember { Path() }
    val rightWingPath = remember { Path() }
    val wingDetailPath = remember { Path() }
    val crownPath = remember { Path() }
    val bowtiePath = remember { Path() }
    val tailPath = remember { Path() }
    val upperBeakPath = remember { Path() }
    val lowerBeakPath = remember { Path() }

    Box(
        modifier = modifier
            .semantics {
                role = Role.Image
                contentDescription = contentDesc
            }
            .then(interactionModifier)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 2f || h <= 2f || size.minDimension <= 2f) return@Canvas

            val breath = sin(breathPhase)
            val sway = sin(idleSwayPhase)
            val secondarySway = sin(idleSwayPhase + 1.35f)
            val listenNod = sin(nodPhase) * (0.45f + smoothUserLevel * 0.85f)

            // Real voice drives emphasis nod & jaw opening (with organic harmonic backup when local TTS is active)
            val harmonicJaw = (0.48f + 0.30f * sin(talkPhase) + 0.22f * sin(talkPhase * 2.17f + 0.8f)).coerceIn(0.14f, 0.96f)
            val activeSpeechEnergy = if (smoothSpeechAmp > 0.04f) {
                (smoothSpeechAmp * 1.18f).coerceIn(0.08f, 1.0f)
            } else {
                harmonicJaw
            }

            // 3D Head & Body Rotation State (Degrees)
            val emotionYaw = when (emotion) {
                HoppyEmotion.SPEAKING -> sin(idleSwayPhase * 1.8f) * 6.5f + smoothSpeechAmp * sin(talkPhase * 0.35f) * 3f
                HoppyEmotion.LISTENING -> 8.5f + sway * 2.8f
                HoppyEmotion.THINKING -> -13.5f + sway * 3.8f
                HoppyEmotion.CALLING -> sin(wingPhase) * 9f
                HoppyEmotion.EXCITED, HoppyEmotion.LOVE -> sin(wingPhase * 0.8f) * 10.5f
                else -> sway * 7.5f
            }
            val emotionPitch = when (emotion) {
                HoppyEmotion.SPEAKING -> (activeSpeechEnergy - 0.35f) * 5.2f + breath * 1.2f
                HoppyEmotion.LISTENING -> 4.5f + listenNod * 5.2f
                HoppyEmotion.THINKING -> -9.5f + breath * 2f
                HoppyEmotion.EXCITED, HoppyEmotion.CALLING -> -4.5f + breath * 2f
                else -> breath * 3.0f
            }
            val headRoll = when (emotion) {
                HoppyEmotion.LISTENING -> 8.8f + smoothUserLevel * 3.5f
                HoppyEmotion.THINKING -> -8.2f
                HoppyEmotion.SPEAKING -> sin(idleSwayPhase * 1.9f) * 4.2f
                HoppyEmotion.EXCITED, HoppyEmotion.LOVE, HoppyEmotion.CALLING -> sin(wingPhase) * 5.5f
                else -> secondarySway * 2.8f
            } + (springYaw * 0.14f)

            val yawDeg = (emotionYaw + springYaw).coerceIn(-32f, 32f)
            val pitchDeg = (emotionPitch + springPitch).coerceIn(-22f, 22f)
            val yawRad = (yawDeg * PI / 180.0).toFloat()
            val pitchRad = (pitchDeg * PI / 180.0).toFloat()
            val nx = sin(yawRad)
            val ny = sin(pitchRad)
            val foreshortenX = cos(yawRad).coerceAtLeast(0.74f)

            val u = size.minDimension
            val hopLift = (
                abs(sin(wingPhase)) * exciteMix * 0.042f +
                    tapBounce * 0.068f +
                    breath * 0.011f +
                    speakMix * activeSpeechEnergy * 0.012f
                ) * u
            val squashStretch = 1f + tapBounce * 0.075f + exciteMix * abs(sin(wingPhase)) * 0.036f + speakMix * activeSpeechEnergy * 0.012f
            val bodyScaleX = (1f / squashStretch).coerceIn(0.89f, 1.11f)
            val bodyScaleY = squashStretch.coerceIn(0.92f, 1.13f)

            val rigCenter = Offset(
                x = w * 0.5f + nx * u * 0.022f,
                y = h * 0.54f - hopLift + ny * u * 0.018f
            )

            // Studio Stage Ambient Depth & Voice-Reactive Aura
            if (showStudioStage) {
                val energyBoost = speakMix * activeSpeechEnergy * 0.10f + listenMix * smoothUserLevel * 0.09f
                val auraR = (u * (0.50f + energyBoost + 0.05f * exciteMix)).coerceAtLeast(1f)
                val auraCenter = Offset(rigCenter.x, rigCenter.y - u * 0.07f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            auraColor.copy(alpha = 0.24f + energyBoost * 1.4f),
                            Color(0xFFF5D08A).copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = auraCenter,
                        radius = auraR
                    ),
                    radius = auraR,
                    center = auraCenter
                )

                // Soft glowing studio floor ring for unmistakable grounded 3D stage depth
                val discW = u * 0.62f
                val discH = u * 0.11f
                val discY = (rigCenter.y + u * 0.34f).coerceAtMost(h - discH - 4f)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(auraColor.copy(alpha = 0.20f + energyBoost), Color.Transparent),
                        center = Offset(rigCenter.x, discY + discH * 0.5f),
                        radius = (discW * 0.55f).coerceAtLeast(1f)
                    ),
                    topLeft = Offset(rigCenter.x - discW * 0.5f, discY),
                    size = Size(discW, discH)
                )
            }

            // Grounded 3D Contact Shadow
            val shadowScale = (1f - (hopLift / (u * 0.18f)).coerceIn(0f, 0.35f))
            val shadowW = (u * 0.48f * shadowScale).coerceAtLeast(2f)
            val shadowH = (u * 0.092f * shadowScale).coerceAtLeast(2f)
            val shadowY = (rigCenter.y + u * 0.36f + hopLift * 0.48f).coerceAtMost(h - shadowH - 2f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.48f), Color.Transparent),
                    center = Offset(rigCenter.x, shadowY + shadowH * 0.5f),
                    radius = (shadowW * 0.62f).coerceAtLeast(1f)
                ),
                topLeft = Offset(rigCenter.x - shadowW * 0.5f, shadowY),
                size = Size(shadowW, shadowH)
            )

            withTransform({
                scale(
                    scaleX = bodyScaleX,
                    scaleY = bodyScaleY,
                    pivot = rigCenter
                )
            }) {
                val torsoR = u * 0.228f
                val torsoCenter = Offset(
                    x = rigCenter.x,
                    y = rigCenter.y + u * 0.095f
                )

                // LAYER 1: Layered Fanning Tail Feathers
                val tailOffset = Offset(
                    x = torsoCenter.x - nx * u * 0.08f,
                    y = torsoCenter.y + torsoR * 0.56f - ny * u * 0.03f
                )
                val tailWag = sin(wingPhase * 0.8f) * 5.5f - yawDeg * 0.42f
                rotate(degrees = tailWag, pivot = tailOffset) {
                    tailPath.reset()
                    tailPath.moveTo(tailOffset.x, tailOffset.y)
                    tailPath.cubicTo(
                        tailOffset.x - u * 0.12f, tailOffset.y + u * 0.04f,
                        tailOffset.x - u * 0.14f, tailOffset.y + u * 0.18f,
                        tailOffset.x - u * 0.045f, tailOffset.y + u * 0.20f
                    )
                    tailPath.cubicTo(
                        tailOffset.x, tailOffset.y + u * 0.23f,
                        tailOffset.x + u * 0.14f, tailOffset.y + u * 0.17f,
                        tailOffset.x + u * 0.11f, tailOffset.y + u * 0.04f
                    )
                    tailPath.close()
                    drawPath(
                        path = tailPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF047857), Color(0xFF064E3B), Color(0xFF022C22))
                        )
                    )
                }

                // LAYER 2: Sculpted 3D Feet
                val footY = torsoCenter.y + torsoR * 0.89f
                val leftFootX = torsoCenter.x - u * 0.095f * foreshortenX + nx * u * 0.015f
                val rightFootX = torsoCenter.x + u * 0.095f * foreshortenX + nx * u * 0.015f
                drawSculptedFoot(Offset(leftFootX, footY), u, tiltDeg = -8f + tapBounce * 12f)
                drawSculptedFoot(Offset(rightFootX, footY), u, tiltDeg = 8f - tapBounce * 12f)

                // Dynamic Expressive Wing Articulation
                val gestureBoost = speakMix * activeSpeechEnergy * 18f
                val leftWingFlap = when {
                    emotion == HoppyEmotion.CALLING -> -42f + sin(wingPhase * 1.4f) * 26f
                    emotion == HoppyEmotion.EXCITED || emotion == HoppyEmotion.LOVE -> -34f + sin(wingPhase * 1.5f) * 24f
                    emotion == HoppyEmotion.SPEAKING -> -15f - gestureBoost * 0.7f + sin(talkPhase * 0.55f) * 10f
                    emotion == HoppyEmotion.THINKING -> -8f
                    else -> -9f + breath * 4.5f
                } + tapBounce * -25f

                val rightWingFlap = when {
                    emotion == HoppyEmotion.THINKING -> 58f + sin(idleSwayPhase) * 5.5f
                    emotion == HoppyEmotion.LISTENING -> 24f + smoothUserLevel * 12f + sin(breathPhase) * 4f
                    emotion == HoppyEmotion.CALLING -> 42f - sin(wingPhase * 1.4f) * 26f
                    emotion == HoppyEmotion.EXCITED || emotion == HoppyEmotion.LOVE -> 34f - sin(wingPhase * 1.5f) * 24f
                    emotion == HoppyEmotion.SPEAKING -> 17f + gestureBoost * 0.65f - sin(talkPhase * 0.55f + 0.9f) * 12f
                    else -> 9f - breath * 4.5f
                } + tapBounce * 25f

                val leftShoulder = Offset(
                    x = torsoCenter.x - torsoR * 0.82f * foreshortenX + nx * u * 0.02f,
                    y = torsoCenter.y - torsoR * 0.16f
                )
                drawLayeredFeatheredWing(
                    path = leftWingPath,
                    detailPath = wingDetailPath,
                    shoulder = leftShoulder,
                    u = u,
                    isLeft = true,
                    angleDeg = leftWingFlap,
                    scaleFactor = (1f - nx * 0.18f).coerceIn(0.75f, 1.22f),
                    rimColor = auraColor
                )

                // LAYER 3: Volumetric 3D Torso with Studio Rim Backlight
                val torsoW = torsoR * 2.04f * foreshortenX
                val torsoH = torsoR * 1.94f * (1f + breath * 0.025f)
                val torsoTopLeft = Offset(torsoCenter.x - torsoW * 0.5f, torsoCenter.y - torsoH * 0.5f)
                val torsoSize = Size(torsoW, torsoH)

                // Outer silhouette rim light (cinematic subsurface glow)
                drawOval(
                    color = auraColor.copy(alpha = 0.26f + speakMix * 0.16f),
                    topLeft = Offset(torsoTopLeft.x - u * 0.012f, torsoTopLeft.y - u * 0.008f),
                    size = Size(torsoW + u * 0.024f, torsoH + u * 0.016f)
                )

                val torsoLightCenter = Offset(
                    x = torsoCenter.x - torsoW * 0.20f - nx * torsoW * 0.12f,
                    y = torsoCenter.y - torsoH * 0.25f - ny * torsoH * 0.10f
                )
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF4AE3AE),
                            Color(0xFF10B981),
                            Color(0xFF047857),
                            Color(0xFF033B2E)
                        ),
                        center = torsoLightCenter,
                        radius = max(torsoW, torsoH).coerceAtLeast(1f) * 0.85f
                    ),
                    topLeft = torsoTopLeft,
                    size = torsoSize
                )

                // Warm 3D Cream Belly Plumage
                val bellyCenter = Offset(
                    x = torsoCenter.x + nx * torsoR * 0.34f,
                    y = torsoCenter.y + torsoR * 0.16f + ny * torsoR * 0.12f
                )
                val bellyW = torsoR * 1.26f * foreshortenX
                val bellyH = torsoR * 1.18f * (1f + breath * 0.03f)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFFDF4),
                            Color(0xFFFEF3C7),
                            Color(0xFFF3D89A)
                        ),
                        center = Offset(bellyCenter.x - bellyW * 0.14f, bellyCenter.y - bellyH * 0.22f),
                        radius = max(bellyW, bellyH).coerceAtLeast(1f) * 0.72f
                    ),
                    topLeft = Offset(bellyCenter.x - bellyW * 0.5f, bellyCenter.y - bellyH * 0.5f),
                    size = Size(bellyW, bellyH)
                )

                // Multi-row soft sculpted feather scallops on chest
                val scallopColor = Color(0xFFD9A045).copy(alpha = 0.24f)
                for (r in 0..1) {
                    val count = if (r == 0) 3 else 2
                    for (i in 0 until count) {
                        val relX = (i - (count - 1) * 0.5f) * u * 0.055f * foreshortenX
                        val sx = bellyCenter.x + relX
                        val sy = bellyCenter.y - u * 0.030f + r * u * 0.038f
                        drawArc(
                            color = scallopColor,
                            startAngle = 15f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(sx - u * 0.020f, sy - u * 0.011f),
                            size = Size(u * 0.040f, u * 0.024f),
                            style = Stroke(width = (u * 0.007f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
                        )
                    }
                }

                // Luxury Velvet Bowtie Accessory
                if (equippedAccessory == "bowtie") {
                    val tieCenter = Offset(
                        x = bellyCenter.x,
                        y = torsoCenter.y - torsoR * 0.54f + ny * u * 0.025f
                    )
                    bowtiePath.reset()
                    bowtiePath.moveTo(tieCenter.x, tieCenter.y)
                    bowtiePath.lineTo(tieCenter.x - u * 0.088f * foreshortenX, tieCenter.y - u * 0.046f)
                    bowtiePath.lineTo(tieCenter.x - u * 0.088f * foreshortenX, tieCenter.y + u * 0.046f)
                    bowtiePath.close()
                    bowtiePath.moveTo(tieCenter.x, tieCenter.y)
                    bowtiePath.lineTo(tieCenter.x + u * 0.088f * foreshortenX, tieCenter.y - u * 0.046f)
                    bowtiePath.lineTo(tieCenter.x + u * 0.088f * foreshortenX, tieCenter.y + u * 0.046f)
                    bowtiePath.close()
                    drawPath(
                        bowtiePath,
                        brush = Brush.verticalGradient(listOf(Color(0xFFF43F5E), Color(0xFF9F1239)))
                    )
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFD97706))),
                        radius = (u * 0.023f).coerceAtLeast(1.5f),
                        center = tieCenter
                    )
                }

                // Right Wing
                val rightShoulder = Offset(
                    x = torsoCenter.x + torsoR * 0.82f * foreshortenX + nx * u * 0.02f,
                    y = torsoCenter.y - torsoR * 0.16f
                )
                drawLayeredFeatheredWing(
                    path = rightWingPath,
                    detailPath = wingDetailPath,
                    shoulder = rightShoulder,
                    u = u,
                    isLeft = false,
                    angleDeg = rightWingFlap,
                    scaleFactor = (1f + nx * 0.18f).coerceIn(0.75f, 1.22f),
                    rimColor = auraColor
                )

                // LAYER 4: Articulated 3D Head + Studio Rim + Expressive Eyes
                val headR = u * 0.214f
                val headCenter = Offset(
                    x = rigCenter.x + nx * u * 0.045f,
                    y = rigCenter.y - u * 0.145f + ny * u * 0.036f -
                        speakMix * activeSpeechEnergy * u * 0.014f +
                        listenMix * listenNod * u * 0.010f
                )

                rotate(degrees = headRoll, pivot = headCenter) {
                    val headW = headR * 2.20f * foreshortenX
                    val headH = headR * 1.96f
                    val headTopLeft = Offset(headCenter.x - headW * 0.5f, headCenter.y - headH * 0.5f)
                    val headSize = Size(headW, headH)

                    // Subtle Head Crest / Feather Tuft with secondary inertia
                    val crestBase = Offset(
                        x = headCenter.x - nx * u * 0.03f,
                        y = headCenter.y - headH * 0.45f - ny * u * 0.02f
                    )
                    val crestSway = -headRoll * 0.45f + sin(wingPhase) * 5.5f * exciteMix
                    rotate(degrees = crestSway, pivot = crestBase) {
                        crestPath.reset()
                        crestPath.moveTo(crestBase.x - u * 0.048f, crestBase.y + u * 0.02f)
                        crestPath.cubicTo(
                            crestBase.x - u * 0.085f, crestBase.y - u * 0.090f,
                            crestBase.x - u * 0.020f, crestBase.y - u * 0.115f,
                            crestBase.x + u * 0.005f, crestBase.y - u * 0.028f
                        )
                        crestPath.cubicTo(
                            crestBase.x + u * 0.028f, crestBase.y - u * 0.140f,
                            crestBase.x + u * 0.085f, crestBase.y - u * 0.098f,
                            crestBase.x + u * 0.048f, crestBase.y + u * 0.02f
                        )
                        crestPath.close()
                        drawPath(
                            path = crestPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF7FFFD4), Color(0xFF10B981), Color(0xFF047857))
                            )
                        )
                    }

                    // Sculpted Ear Tufts
                    val leftEar = Offset(
                        x = headCenter.x - headW * 0.37f + nx * u * 0.01f,
                        y = headCenter.y - headH * 0.34f
                    )
                    val rightEar = Offset(
                        x = headCenter.x + headW * 0.37f + nx * u * 0.01f,
                        y = headCenter.y - headH * 0.34f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFF10B981), Color(0xFF064E3B))),
                        radius = (u * 0.050f).coerceAtLeast(1.5f),
                        center = leftEar
                    )
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFF10B981), Color(0xFF064E3B))),
                        radius = (u * 0.050f).coerceAtLeast(1.5f),
                        center = rightEar
                    )

                    // Head Rim Backlight
                    drawOval(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                auraColor.copy(alpha = 0.42f + speakMix * activeSpeechEnergy * 0.28f),
                                Color(0xFFF5D08A).copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        ),
                        topLeft = Offset(headTopLeft.x - u * 0.013f, headTopLeft.y - u * 0.012f),
                        size = Size(headW + u * 0.026f, headH + u * 0.022f)
                    )

                    // Volumetric 3D Head Sphere
                    val headLight = Offset(
                        x = headCenter.x - headW * 0.22f - nx * headW * 0.14f,
                        y = headCenter.y - headH * 0.26f - ny * headH * 0.14f
                    )
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF7CF7C8),
                                Color(0xFF17C48B),
                                Color(0xFF05845F),
                                Color(0xFF044434)
                            ),
                            center = headLight,
                            radius = max(headW, headH).coerceAtLeast(1f) * 0.80f
                        ),
                        topLeft = headTopLeft,
                        size = headSize
                    )

                    // Soft Sculpted Specular Forehead Gloss
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                            center = Offset(headCenter.x - headW * 0.16f, headCenter.y - headH * 0.30f),
                            radius = (headW * 0.34f).coerceAtLeast(1f)
                        ),
                        topLeft = Offset(headCenter.x - headW * 0.40f, headCenter.y - headH * 0.42f),
                        size = Size(headW * 0.48f, headH * 0.26f)
                    )

                    // Warm Cream Facial Disc
                    val faceCenter = Offset(
                        x = headCenter.x + nx * headR * 0.36f,
                        y = headCenter.y + headR * 0.05f + ny * headR * 0.22f
                    )
                    val maskEyeW = headR * 0.96f * foreshortenX
                    val maskEyeH = headR * 0.90f
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFECFDF5).copy(alpha = 0.80f), Color(0xFFA7F3D0).copy(alpha = 0.38f)),
                            center = Offset(faceCenter.x - headR * 0.42f * foreshortenX, faceCenter.y),
                            radius = max(maskEyeW, maskEyeH).coerceAtLeast(1f) * 0.65f
                        ),
                        topLeft = Offset(faceCenter.x - headR * 0.42f * foreshortenX - maskEyeW * 0.5f, faceCenter.y - maskEyeH * 0.5f),
                        size = Size(maskEyeW, maskEyeH)
                    )
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFECFDF5).copy(alpha = 0.80f), Color(0xFFA7F3D0).copy(alpha = 0.38f)),
                            center = Offset(faceCenter.x + headR * 0.42f * foreshortenX, faceCenter.y),
                            radius = max(maskEyeW, maskEyeH).coerceAtLeast(1f) * 0.65f
                        ),
                        topLeft = Offset(faceCenter.x + headR * 0.42f * foreshortenX - maskEyeW * 0.5f, faceCenter.y - maskEyeH * 0.5f),
                        size = Size(maskEyeW, maskEyeH)
                    )

                    // Pro Obsidian & Champagne-Gold Studio Wireless Headset
                    if (showTutorHeadset) {
                        // Outer metallic arc
                        drawArc(
                            brush = Brush.horizontalGradient(listOf(Color(0xFF334155), Color(0xFFF5D08A), Color(0xFF334155))),
                            startAngle = 192f,
                            sweepAngle = 156f,
                            useCenter = false,
                            topLeft = Offset(headCenter.x - headW * 0.53f, headCenter.y - headH * 0.56f),
                            size = Size(headW * 1.06f, headH * 1.00f),
                            style = Stroke(width = (u * 0.022f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
                        )
                        // Ear cup cushion + metallic shell
                        val earCupCenter = Offset(
                            x = headCenter.x + headW * 0.50f,
                            y = headCenter.y - headH * 0.02f
                        )
                        drawCircle(
                            color = Color(0xFF0A0F1E),
                            radius = (u * 0.048f).coerceAtLeast(2.5f),
                            center = earCupCenter
                        )
                        drawCircle(
                            color = Color(0xFFF5D08A).copy(alpha = 0.65f),
                            radius = (u * 0.040f).coerceAtLeast(2f),
                            center = earCupCenter,
                            style = Stroke(width = (u * 0.008f).coerceAtLeast(1.2f))
                        )
                        drawCircle(
                            color = auraColor.copy(alpha = 0.85f + speakMix * 0.15f),
                            radius = (u * 0.022f).coerceAtLeast(1.2f),
                            center = earCupCenter
                        )
                        // Slender articulated boom mic + glowing pop tip
                        val micTip = Offset(
                            x = faceCenter.x + headR * 0.30f,
                            y = faceCenter.y + headR * 0.44f
                        )
                        drawLine(
                            brush = Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF94A3B8))),
                            start = earCupCenter,
                            end = micTip,
                            strokeWidth = (u * 0.011f).coerceAtLeast(1.4f),
                            cap = StrokeCap.Round
                        )
                        val micActiveGlow = emotion == HoppyEmotion.SPEAKING || emotion == HoppyEmotion.LISTENING
                        if (micActiveGlow) {
                            drawCircle(
                                color = auraColor.copy(alpha = 0.38f),
                                radius = (u * 0.032f).coerceAtLeast(2f),
                                center = micTip
                            )
                        }
                        drawCircle(
                            color = if (micActiveGlow) auraColor else Color(0xFF64748B),
                            radius = (u * 0.016f).coerceAtLeast(1.4f),
                            center = micTip
                        )
                    }

                    // LAYER 5: Deep Glassy Human-Contact Eyes with Saccades
                    val eyeSpacing = headR * 0.44f * foreshortenX
                    val leftEyeCenter = Offset(faceCenter.x - eyeSpacing, faceCenter.y - headR * 0.08f)
                    val rightEyeCenter = Offset(faceCenter.x + eyeSpacing, faceCenter.y - headR * 0.08f)
                    val eyeR = (headR * 0.31f).coerceAtLeast(2f)

                    val gazeOffset = when (emotion) {
                        HoppyEmotion.THINKING -> Offset(-eyeR * 0.24f + smoothSaccadeX * eyeR, -eyeR * 0.28f + smoothSaccadeY * eyeR)
                        HoppyEmotion.LISTENING -> Offset(eyeR * 0.14f + smoothSaccadeX * eyeR * 0.5f, eyeR * 0.04f + smoothSaccadeY * eyeR * 0.5f)
                        HoppyEmotion.SPEAKING -> Offset(nx * eyeR * 0.20f + smoothSaccadeX * eyeR * 0.6f, smoothSaccadeY * eyeR * 0.5f)
                        else -> Offset(nx * eyeR * 0.24f + smoothSaccadeX * eyeR * 0.7f, ny * eyeR * 0.20f + smoothSaccadeY * eyeR * 0.6f)
                    }

                    val leftSquint = if (happyWink) 0.92f else blinkAmount
                    val rightSquint = blinkAmount
                    drawGlassy3DEye(
                        center = leftEyeCenter,
                        radius = eyeR,
                        squint = leftSquint,
                        isLove = emotion == HoppyEmotion.LOVE,
                        gazeOffset = gazeOffset,
                        scaleXFactor = (1f - nx * 0.12f).coerceIn(0.82f, 1.12f)
                    )
                    drawGlassy3DEye(
                        center = rightEyeCenter,
                        radius = eyeR,
                        squint = rightSquint,
                        isLove = emotion == HoppyEmotion.LOVE,
                        gazeOffset = gazeOffset,
                        scaleXFactor = (1f + nx * 0.12f).coerceIn(0.82f, 1.12f)
                    )

                    // Expressive 3D Eyebrow Ridges (lift naturally on emphasized spoken syllables!)
                    val browLift = exciteMix * 0.15f -
                        thinkMix * 0.06f +
                        listenMix * (0.10f + smoothUserLevel * 0.08f) +
                        speakMix * activeSpeechEnergy * 0.11f +
                        tapBounce * 0.12f
                    val leftBrowSlope = when (emotion) {
                        HoppyEmotion.THINKING -> -0.08f
                        HoppyEmotion.LISTENING -> -0.06f
                        HoppyEmotion.SPEAKING -> if (activeSpeechEnergy > 0.5f) -0.04f else 0.04f
                        else -> 0.05f
                    }
                    val rightBrowSlope = when (emotion) {
                        HoppyEmotion.THINKING -> 0.11f
                        HoppyEmotion.LISTENING -> 0.08f
                        HoppyEmotion.SPEAKING -> if (activeSpeechEnergy > 0.5f) 0.04f else -0.04f
                        else -> -0.05f
                    }
                    drawSculptedEyebrow(
                        center = Offset(leftEyeCenter.x, leftEyeCenter.y - eyeR * (1.24f + browLift)),
                        width = eyeR * 1.38f,
                        slope = leftBrowSlope,
                        thickness = (u * 0.017f).coerceAtLeast(2f)
                    )
                    drawSculptedEyebrow(
                        center = Offset(rightEyeCenter.x, rightEyeCenter.y - eyeR * (1.24f + browLift)),
                        width = eyeR * 1.38f,
                        slope = rightBrowSlope,
                        thickness = (u * 0.017f).coerceAtLeast(2f)
                    )

                    // Soft Rosy Warm Cheeks
                    val cheekAlpha = 0.30f + exciteMix * 0.25f + speakMix * activeSpeechEnergy * 0.12f + (if (happyWink) 0.22f else 0f)
                    val cheekR = (eyeR * 0.58f).coerceAtLeast(1f)
                    val leftCheek = Offset(leftEyeCenter.x - eyeR * 0.36f, faceCenter.y + eyeR * 0.72f)
                    val rightCheek = Offset(rightEyeCenter.x + eyeR * 0.36f, faceCenter.y + eyeR * 0.72f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFB7185).copy(alpha = cheekAlpha), Color.Transparent),
                            center = leftCheek,
                            radius = cheekR
                        ),
                        radius = cheekR,
                        center = leftCheek
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFB7185).copy(alpha = cheekAlpha), Color.Transparent),
                            center = rightCheek,
                            radius = cheekR
                        ),
                        radius = cheekR,
                        center = rightCheek
                    )

                    // LAYER 6: Audio-Amplitude Lip-Synced Two-Piece 3D Beak
                    val beakCenter = Offset(
                        x = faceCenter.x + nx * headR * 0.14f,
                        y = faceCenter.y + headR * 0.24f + ny * headR * 0.10f
                    )
                    val jawOpen = when (emotion) {
                        HoppyEmotion.SPEAKING -> activeSpeechEnergy
                        HoppyEmotion.EXCITED, HoppyEmotion.LOVE, HoppyEmotion.CALLING -> 0.54f
                        HoppyEmotion.LISTENING -> 0.14f + smoothUserLevel * 0.12f
                        HoppyEmotion.THINKING -> 0.04f
                        else -> 0.20f + tapBounce * 0.44f
                    }
                    drawSculptedBeak(
                        upperPath = upperBeakPath,
                        lowerPath = lowerBeakPath,
                        center = beakCenter,
                        width = headR * 0.59f * foreshortenX,
                        height = headR * 0.49f,
                        jawOpen = jawOpen,
                        isThinkingPursed = emotion == HoppyEmotion.THINKING
                    )

                    // Designer Sunglasses Accessory
                    if (equippedAccessory == "sunglasses") {
                        val lensW = eyeR * 2.18f
                        val lensH = eyeR * 1.46f
                        drawRoundRect(
                            color = Color(0xFF0A0F1D).copy(alpha = 0.94f),
                            topLeft = Offset(leftEyeCenter.x - lensW * 0.52f, leftEyeCenter.y - lensH * 0.5f),
                            size = Size(lensW, lensH),
                            cornerRadius = CornerRadius(lensH * 0.36f, lensH * 0.36f)
                        )
                        drawRoundRect(
                            color = Color(0xFF0A0F1D).copy(alpha = 0.94f),
                            topLeft = Offset(rightEyeCenter.x - lensW * 0.48f, rightEyeCenter.y - lensH * 0.5f),
                            size = Size(lensW, lensH),
                            cornerRadius = CornerRadius(lensH * 0.36f, lensH * 0.36f)
                        )
                        drawLine(
                            color = Color(0xFFF5D08A),
                            start = Offset(leftEyeCenter.x + lensW * 0.44f, leftEyeCenter.y - lensH * 0.1f),
                            end = Offset(rightEyeCenter.x - lensW * 0.44f, rightEyeCenter.y - lensH * 0.1f),
                            strokeWidth = (u * 0.014f).coerceAtLeast(2f),
                            cap = StrokeCap.Round
                        )
                    }

                    // Royal Champagne Gold Crown Accessory
                    if (equippedAccessory == "crown") {
                        val crownBase = Offset(
                            x = headCenter.x + nx * headR * 0.12f,
                            y = headCenter.y - headH * 0.48f
                        )
                        val cw = headR * 0.92f * foreshortenX
                        val ch = headR * 0.54f
                        crownPath.reset()
                        crownPath.moveTo(crownBase.x - cw * 0.46f, crownBase.y)
                        crownPath.lineTo(crownBase.x - cw * 0.56f, crownBase.y - ch * 0.82f)
                        crownPath.lineTo(crownBase.x - cw * 0.18f, crownBase.y - ch * 0.42f)
                        crownPath.lineTo(crownBase.x, crownBase.y - ch)
                        crownPath.lineTo(crownBase.x + cw * 0.18f, crownBase.y - ch * 0.42f)
                        crownPath.lineTo(crownBase.x + cw * 0.56f, crownBase.y - ch * 0.82f)
                        crownPath.lineTo(crownBase.x + cw * 0.46f, crownBase.y)
                        crownPath.close()
                        drawPath(
                            path = crownPath,
                            brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFD99A2B)))
                        )
                        drawPath(
                            path = crownPath,
                            color = Color(0xFF92400E),
                            style = Stroke(width = (u * 0.008f).coerceAtLeast(1.5f), join = StrokeJoin.Round)
                        )
                        drawCircle(
                            color = Color(0xFFE11D48),
                            radius = (u * 0.016f).coerceAtLeast(1.5f),
                            center = Offset(crownBase.x, crownBase.y - ch * 0.34f)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSculptedFoot(
    center: Offset,
    u: Float,
    tiltDeg: Float
) {
    rotate(degrees = tiltDeg, pivot = center) {
        val fw = (u * 0.115f).coerceAtLeast(4f)
        val fh = (u * 0.048f).coerceAtLeast(3f)
        drawOval(
            brush = Brush.verticalGradient(listOf(Color(0xFFFDBA74), Color(0xFFF97316), Color(0xFFC2410C))),
            topLeft = Offset(center.x - fw * 0.5f, center.y - fh * 0.5f),
            size = Size(fw, fh)
        )
    }
}

private fun DrawScope.drawLayeredFeatheredWing(
    path: Path,
    detailPath: Path,
    shoulder: Offset,
    u: Float,
    isLeft: Boolean,
    angleDeg: Float,
    scaleFactor: Float,
    rimColor: Color
) {
    val dir = if (isLeft) -1f else 1f
    val wingLen = u * 0.215f * scaleFactor
    val wingThick = u * 0.098f * scaleFactor
    rotate(degrees = angleDeg, pivot = shoulder) {
        // Primary feather silhouette
        path.reset()
        path.moveTo(shoulder.x, shoulder.y - wingThick * 0.36f)
        path.cubicTo(
            shoulder.x + dir * wingLen * 0.72f, shoulder.y - wingThick * 0.16f,
            shoulder.x + dir * wingLen * 1.08f, shoulder.y + wingThick * 0.60f,
            shoulder.x + dir * wingLen * 0.72f, shoulder.y + wingThick * 1.22f
        )
        path.cubicTo(
            shoulder.x + dir * wingLen * 0.32f, shoulder.y + wingThick * 1.30f,
            shoulder.x - dir * wingThick * 0.14f, shoulder.y + wingThick * 0.58f,
            shoulder.x, shoulder.y - wingThick * 0.36f
        )
        path.close()
        drawPath(
            path = path,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF4AE3AE), Color(0xFF059669), Color(0xFF033B2E)),
                center = Offset(shoulder.x + dir * wingLen * 0.32f, shoulder.y + wingThick * 0.22f),
                radius = wingLen.coerceAtLeast(1f)
            )
        )

        // Overlapping secondary feather tier for genuine sculpted depth
        detailPath.reset()
        detailPath.moveTo(shoulder.x + dir * wingLen * 0.16f, shoulder.y + wingThick * 0.18f)
        detailPath.quadraticTo(
            shoulder.x + dir * wingLen * 0.72f, shoulder.y + wingThick * 0.32f,
            shoulder.x + dir * wingLen * 0.60f, shoulder.y + wingThick * 0.86f
        )
        detailPath.quadraticTo(
            shoulder.x + dir * wingLen * 0.34f, shoulder.y + wingThick * 0.84f,
            shoulder.x + dir * wingLen * 0.16f, shoulder.y + wingThick * 0.18f
        )
        detailPath.close()
        drawPath(
            path = detailPath,
            color = Color(0xFF6EE7B7).copy(alpha = 0.26f)
        )

        drawPath(
            path = path,
            color = rimColor.copy(alpha = 0.38f),
            style = Stroke(width = (u * 0.007f).coerceAtLeast(1f))
        )
    }
}

private fun DrawScope.drawGlassy3DEye(
    center: Offset,
    radius: Float,
    squint: Float,
    isLove: Boolean,
    gazeOffset: Offset,
    scaleXFactor: Float
) {
    val ew = (radius * 2f * scaleXFactor).coerceAtLeast(2f)
    if (squint > 0.72f) {
        drawArc(
            color = Color(0xFF043B2C),
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(center.x - ew * 0.45f, center.y - radius * 0.34f),
            size = Size(ew * 0.90f, radius * 0.90f),
            style = Stroke(width = (radius * 0.28f).coerceAtLeast(2f), cap = StrokeCap.Round)
        )
        return
    }

    val openH = (radius * 2f * (1f - squint * 0.85f)).coerceAtLeast(2f)
    // Glossy 3D Sclera with subtle upper eyelid AO shadow
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFCBD5E1), Color.White, Color.White, Color(0xFFE2E8F0)),
            startY = center.y - openH * 0.5f,
            endY = center.y + openH * 0.5f
        ),
        topLeft = Offset(center.x - ew * 0.5f, center.y - openH * 0.5f),
        size = Size(ew, openH)
    )

    val irisCenter = Offset(center.x + gazeOffset.x, center.y + gazeOffset.y * (1f - squint * 0.6f))
    val irisR = (radius * 0.66f * (1f - squint * 0.35f)).coerceAtLeast(1.5f)
    val outerIris = if (isLove) Color(0xFFE11D48) else Color(0xFF0E7490)
    val midIris = if (isLove) Color(0xFF9F1239) else Color(0xFF0F2942)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF04070F), midIris, outerIris),
            center = irisCenter,
            radius = irisR
        ),
        radius = irisR,
        center = irisCenter
    )
    // Deep center pupil
    drawCircle(
        color = Color(0xFF04060D),
        radius = (irisR * 0.54f).coerceAtLeast(1f),
        center = irisCenter
    )
    // Warm lower corneal bounce light
    drawArc(
        color = if (isLove) Color(0xFFFDA4AF).copy(alpha = 0.45f) else Color(0xFF67E8F9).copy(alpha = 0.38f),
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(irisCenter.x - irisR * 0.72f, irisCenter.y - irisR * 0.72f),
        size = Size(irisR * 1.44f, irisR * 1.44f),
        style = Stroke(width = (irisR * 0.16f).coerceAtLeast(1f), cap = StrokeCap.Round)
    )
    // Crisp dual specular studio catchlights
    drawCircle(
        color = Color.White.copy(alpha = 0.96f),
        radius = (irisR * 0.34f).coerceAtLeast(1f),
        center = Offset(irisCenter.x - irisR * 0.32f, irisCenter.y - irisR * 0.32f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.75f),
        radius = (irisR * 0.15f).coerceAtLeast(0.8f),
        center = Offset(irisCenter.x + irisR * 0.30f, irisCenter.y + irisR * 0.28f)
    )
}

private fun DrawScope.drawSculptedEyebrow(
    center: Offset,
    width: Float,
    slope: Float,
    thickness: Float
) {
    val start = Offset(center.x - width * 0.5f, center.y - width * slope)
    val end = Offset(center.x + width * 0.5f, center.y + width * slope)
    drawLine(
        brush = Brush.horizontalGradient(listOf(Color(0xFF065F46), Color(0xFF022C22))),
        start = start,
        end = end,
        strokeWidth = thickness,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawSculptedBeak(
    upperPath: Path,
    lowerPath: Path,
    center: Offset,
    width: Float,
    height: Float,
    jawOpen: Float,
    isThinkingPursed: Boolean
) {
    val safeW = width.coerceAtLeast(4f)
    val safeH = height.coerceAtLeast(4f)
    val shiftX = if (isThinkingPursed) safeW * 0.12f else 0f

    if (jawOpen > 0.08f) {
        val mouthH = (safeH * 0.94f * jawOpen).coerceAtLeast(2f)
        val mouthW = (safeW * 0.74f).coerceAtLeast(2f)
        val mouthTop = center.y - mouthH * 0.12f
        drawOval(
            color = Color(0xFF5F111A),
            topLeft = Offset(center.x - mouthW * 0.5f + shiftX, mouthTop),
            size = Size(mouthW, mouthH)
        )
        drawOval(
            brush = Brush.verticalGradient(listOf(Color(0xFFFDA4AF), Color(0xFFFB7185))),
            topLeft = Offset(center.x - mouthW * 0.30f + shiftX, mouthTop + mouthH * 0.42f),
            size = Size(mouthW * 0.60f, (mouthH * 0.48f).coerceAtLeast(1.5f))
        )
    }

    val lowerDrop = safeH * 0.48f * jawOpen
    lowerPath.reset()
    lowerPath.moveTo(center.x - safeW * 0.38f + shiftX, center.y + safeH * 0.04f)
    lowerPath.cubicTo(
        center.x - safeW * 0.24f + shiftX, center.y + safeH * 0.44f + lowerDrop,
        center.x + safeW * 0.24f + shiftX, center.y + safeH * 0.44f + lowerDrop,
        center.x + safeW * 0.38f + shiftX, center.y + safeH * 0.04f
    )
    lowerPath.close()
    drawPath(
        path = lowerPath,
        brush = Brush.verticalGradient(listOf(Color(0xFFF59E0B), Color(0xFFB45309)))
    )

    val upperLift = safeH * 0.12f * jawOpen
    upperPath.reset()
    upperPath.moveTo(center.x - safeW * 0.50f + shiftX, center.y + safeH * 0.05f - upperLift)
    upperPath.cubicTo(
        center.x - safeW * 0.22f + shiftX, center.y - safeH * 0.46f - upperLift,
        center.x + safeW * 0.22f + shiftX, center.y - safeH * 0.46f - upperLift,
        center.x + safeW * 0.50f + shiftX, center.y + safeH * 0.05f - upperLift
    )
    upperPath.cubicTo(
        center.x + safeW * 0.18f + shiftX, center.y + safeH * 0.24f - upperLift,
        center.x - safeW * 0.18f + shiftX, center.y + safeH * 0.24f - upperLift,
        center.x - safeW * 0.50f + shiftX, center.y + safeH * 0.05f - upperLift
    )
    upperPath.close()
    drawPath(
        path = upperPath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFEF08A), Color(0xFFFBBF24), Color(0xFFEA580C)),
            center = Offset(center.x - safeW * 0.12f + shiftX, center.y - safeH * 0.18f - upperLift),
            radius = max(safeW, safeH).coerceAtLeast(1f) * 0.72f
        )
    )
    // Specular glossy beak highlight ridge
    drawOval(
        color = Color.White.copy(alpha = 0.46f),
        topLeft = Offset(center.x - safeW * 0.18f + shiftX, center.y - safeH * 0.26f - upperLift),
        size = Size(safeW * 0.26f, safeH * 0.14f)
    )
}
