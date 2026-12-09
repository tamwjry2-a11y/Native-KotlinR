package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.CharacterStyle
import com.example.data.RunnerCharacter
import com.example.data.TrailSkin
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CharacterAnimState {
    IDLE,
    RUN,
    JUMP,
    SLIDE,
    CRASH
}

/**
 * Draws any of the 8 original stylized 2D cartoon cyberpunk runners with unique silhouettes,
 * palettes, and real-time procedural limb/visor/aura animations.
 */
fun DrawScope.drawRunnerCharacter(
    character: RunnerCharacter,
    centerX: Float,
    groundY: Float,
    scale: Float,
    animTime: Float,
    animState: CharacterAnimState,
    jumpOffsetPx: Float = 0f,
    trailSkin: TrailSkin? = null
) {
    val primary = character.primaryColor
    val secondary = character.secondaryColor
    val accent = character.accentColor

    val isSliding = animState == CharacterAnimState.SLIDE
    val isJumping = animState == CharacterAnimState.JUMP
    val isCrashed = animState == CharacterAnimState.CRASH

    val squashY = when (animState) {
        CharacterAnimState.SLIDE -> 0.56f
        CharacterAnimState.JUMP -> 1.08f
        CharacterAnimState.CRASH -> 0.85f
        CharacterAnimState.RUN -> 1f + sin(animTime * 18f) * 0.04f
        CharacterAnimState.IDLE -> 1f + sin(animTime * 4f) * 0.03f
    }
    val stretchX = when (animState) {
        CharacterAnimState.SLIDE -> 1.24f
        CharacterAnimState.JUMP -> 0.92f
        else -> 1f
    }

    val bobY = when (animState) {
        CharacterAnimState.IDLE -> sin(animTime * 4.2f) * 5f * scale
        CharacterAnimState.RUN -> -kotlin.math.abs(sin(animTime * 14f)) * 7f * scale
        else -> 0f
    }

    val charBottomY = groundY - jumpOffsetPx + bobY
    val bodyH = 74f * scale * squashY
    val bodyW = 40f * scale * stretchX

    // Ground holo shadow
    val shadowScale = (1f - (jumpOffsetPx / (150f * scale)).coerceIn(0f, 0.65f))
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(primary.copy(alpha = 0.48f * shadowScale), Color.Transparent),
            center = Offset(centerX, groundY),
            radius = 38f * scale * shadowScale
        ),
        topLeft = Offset(centerX - 38f * scale * shadowScale, groundY - 11f * scale * shadowScale),
        size = Size(76f * scale * shadowScale, 22f * scale * shadowScale)
    )

    val tiltDeg = when (animState) {
        CharacterAnimState.SLIDE -> -28f
        CharacterAnimState.CRASH -> 24f * sin(animTime * 20f)
        CharacterAnimState.JUMP -> -8f
        else -> 0f
    }

    rotate(degrees = tiltDeg, pivot = Offset(centerX, charBottomY - bodyH * 0.4f)) {
        // Skin aura / thruster glow behind character
        val auraColor = trailSkin?.primaryColor ?: primary
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auraColor.copy(alpha = 0.32f), Color.Transparent),
                center = Offset(centerX, charBottomY - bodyH * 0.55f),
                radius = 48f * scale
            ),
            radius = 48f * scale,
            center = Offset(centerX, charBottomY - bodyH * 0.55f)
        )

        // Character-specific back accessories (wings, scarf, cape, crown halo)
        when (character.style) {
            CharacterStyle.JETPACK_RACER -> {
                val wingFlap = sin(animTime * 16f) * 6f * scale
                val leftWing = Path().apply {
                    moveTo(centerX - 10f * scale, charBottomY - bodyH * 0.55f)
                    lineTo(centerX - 42f * scale, charBottomY - bodyH * 0.78f + wingFlap)
                    lineTo(centerX - 24f * scale, charBottomY - bodyH * 0.38f)
                    close()
                }
                val rightWing = Path().apply {
                    moveTo(centerX + 10f * scale, charBottomY - bodyH * 0.55f)
                    lineTo(centerX + 42f * scale, charBottomY - bodyH * 0.78f + wingFlap)
                    lineTo(centerX + 24f * scale, charBottomY - bodyH * 0.38f)
                    close()
                }
                drawPath(leftWing, secondary)
                drawPath(rightWing, secondary)
                drawPath(leftWing, accent, style = Stroke(width = 2f * scale))
                drawPath(rightWing, accent, style = Stroke(width = 2f * scale))
            }
            CharacterStyle.PHANTOM_NINJA -> {
                val wave = sin(animTime * 12f) * 8f * scale
                val scarf = Path().apply {
                    moveTo(centerX + 8f * scale, charBottomY - bodyH * 0.68f)
                    quadraticTo(
                        centerX + 34f * scale, charBottomY - bodyH * 0.62f + wave,
                        centerX + 46f * scale, charBottomY - bodyH * 0.45f - wave
                    )
                    lineTo(centerX + 36f * scale, charBottomY - bodyH * 0.38f - wave)
                    close()
                }
                drawPath(scarf, secondary.copy(alpha = 0.85f))
            }
            CharacterStyle.NEON_OVERLORD -> {
                val haloY = charBottomY - bodyH - 22f * scale + sin(animTime * 6f) * 3f * scale
                drawOval(
                    color = primary,
                    topLeft = Offset(centerX - 18f * scale, haloY - 5f * scale),
                    size = Size(36f * scale, 10f * scale),
                    style = Stroke(width = 3f * scale)
                )
            }
            else -> {}
        }

        // Legs
        val legSwing = when (animState) {
            CharacterAnimState.RUN -> sin(animTime * 16f) * 14f * scale
            CharacterAnimState.JUMP -> 10f * scale
            CharacterAnimState.SLIDE -> 16f * scale
            else -> 0f
        }
        val hipY = charBottomY - bodyH * 0.35f
        val footY = charBottomY - 2f * scale

        // Left leg
        drawLine(
            color = secondary,
            start = Offset(centerX - 7f * scale, hipY),
            end = Offset(centerX - 9f * scale - legSwing * 0.5f, footY - (if (isJumping) 8f * scale else 0f)),
            strokeWidth = 8.5f * scale,
            cap = StrokeCap.Round
        )
        // Right leg
        drawLine(
            color = primary,
            start = Offset(centerX + 7f * scale, hipY),
            end = Offset(centerX + 9f * scale + legSwing * 0.5f, footY - (if (isSliding) 4f * scale else 0f)),
            strokeWidth = 8.5f * scale,
            cap = StrokeCap.Round
        )

        // Boots glow
        drawCircle(accent, 4.5f * scale, Offset(centerX - 9f * scale - legSwing * 0.5f, footY))
        drawCircle(accent, 4.5f * scale, Offset(centerX + 9f * scale + legSwing * 0.5f, footY))

        // Torso / Jacket
        val torsoTop = charBottomY - bodyH * 0.74f
        val torsoH = bodyH * 0.44f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(primary, secondary)),
            topLeft = Offset(centerX - bodyW * 0.42f, torsoTop),
            size = Size(bodyW * 0.84f, torsoH),
            cornerRadius = CornerRadius(11f * scale, 11f * scale)
        )
        drawRoundRect(
            color = Color(0xFF070918),
            topLeft = Offset(centerX - bodyW * 0.42f, torsoTop),
            size = Size(bodyW * 0.84f, torsoH),
            cornerRadius = CornerRadius(11f * scale, 11f * scale),
            style = Stroke(width = 2.2f * scale)
        )

        // Chest emblem stripe
        drawLine(
            color = accent,
            start = Offset(centerX, torsoTop + 5f * scale),
            end = Offset(centerX, torsoTop + torsoH - 5f * scale),
            strokeWidth = 3f * scale,
            cap = StrokeCap.Round
        )

        // Arms
        val armSwing = if (animState == CharacterAnimState.RUN) cos(animTime * 16f) * 12f * scale else 4f * scale
        drawLine(
            color = primary,
            start = Offset(centerX - bodyW * 0.42f, torsoTop + 6f * scale),
            end = Offset(centerX - bodyW * 0.62f, torsoTop + 20f * scale + armSwing),
            strokeWidth = 6.5f * scale,
            cap = StrokeCap.Round
        )
        drawLine(
            color = primary,
            start = Offset(centerX + bodyW * 0.42f, torsoTop + 6f * scale),
            end = Offset(centerX + bodyW * 0.62f, torsoTop + 20f * scale - armSwing),
            strokeWidth = 6.5f * scale,
            cap = StrokeCap.Round
        )

        // Head / Helmet
        val headRadius = 17f * scale * (if (isSliding) 0.9f else 1f)
        val headCenterY = torsoTop - headRadius * 0.78f

        // Character-specific ears/crest/hood
        when (character.style) {
            CharacterStyle.FOX_PARKOUR -> {
                val earL = Path().apply {
                    moveTo(centerX - 13f * scale, headCenterY - 8f * scale)
                    lineTo(centerX - 19f * scale, headCenterY - 27f * scale)
                    lineTo(centerX - 3f * scale, headCenterY - 15f * scale)
                    close()
                }
                val earR = Path().apply {
                    moveTo(centerX + 13f * scale, headCenterY - 8f * scale)
                    lineTo(centerX + 19f * scale, headCenterY - 27f * scale)
                    lineTo(centerX + 3f * scale, headCenterY - 15f * scale)
                    close()
                }
                drawPath(earL, primary)
                drawPath(earR, primary)
            }
            CharacterStyle.SKATER_HOODIE -> {
                drawCircle(
                    color = secondary,
                    radius = headRadius * 1.18f,
                    center = Offset(centerX, headCenterY + 1f * scale)
                )
            }
            CharacterStyle.EXO_MECH -> {
                drawRoundRect(
                    color = secondary,
                    topLeft = Offset(centerX - headRadius * 1.12f, headCenterY - headRadius * 1.05f),
                    size = Size(headRadius * 2.24f, headRadius * 2.0f),
                    cornerRadius = CornerRadius(7f * scale, 7f * scale)
                )
            }
            CharacterStyle.CRYO_ANDROID -> {
                val crown = Path().apply {
                    moveTo(centerX, headCenterY - headRadius * 1.65f)
                    lineTo(centerX - 8f * scale, headCenterY - headRadius * 0.85f)
                    lineTo(centerX + 8f * scale, headCenterY - headRadius * 0.85f)
                    close()
                }
                drawPath(crown, accent)
            }
            else -> {}
        }

        // Main helmet sphere
        drawCircle(
            brush = Brush.linearGradient(listOf(Color(0xFF1A2456), Color(0xFF0A0F29))),
            radius = headRadius,
            center = Offset(centerX, headCenterY)
        )
        drawCircle(
            color = primary,
            radius = headRadius,
            center = Offset(centerX, headCenterY),
            style = Stroke(width = 2.6f * scale)
        )

        // Glowing Cyber Visor
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(primary, accent, secondary)),
            topLeft = Offset(centerX - headRadius * 0.72f, headCenterY - 5f * scale),
            size = Size(headRadius * 1.44f, 10.5f * scale),
            cornerRadius = CornerRadius(6f * scale, 6f * scale)
        )

        // Visor highlight or crash X-eyes
        if (isCrashed) {
            drawLine(
                Color.White,
                Offset(centerX - 7f * scale, headCenterY - 3f * scale),
                Offset(centerX - 2f * scale, headCenterY + 2f * scale),
                strokeWidth = 2.2f * scale
            )
            drawLine(
                Color.White,
                Offset(centerX + 2f * scale, headCenterY - 3f * scale),
                Offset(centerX + 7f * scale, headCenterY + 2f * scale),
                strokeWidth = 2.2f * scale
            )
        } else {
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(centerX - headRadius * 0.45f, headCenterY - 2f * scale),
                end = Offset(centerX + headRadius * 0.1f, headCenterY - 2f * scale),
                strokeWidth = 2.2f * scale,
                cap = StrokeCap.Round
            )
        }

        // Dizzy stars if crashed
        if (isCrashed) {
            for (s in 0..2) {
                val angle = animTime * 7f + s * (2f * PI.toFloat() / 3f)
                val sx = centerX + cos(angle) * 24f * scale
                val sy = headCenterY - 24f * scale + sin(angle) * 6f * scale
                drawCircle(Color(0xFFFFD700), 3.8f * scale, Offset(sx, sy))
            }
        }
    }
}
