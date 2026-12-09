package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.GameCatalog
import com.example.data.RunSummary
import com.example.ui.components.AnimatedNeonLogo
import com.example.ui.components.CharacterAnimState
import com.example.ui.components.GlowingArcadeButton
import com.example.ui.components.NeonScreenHeader
import com.example.ui.components.drawRunnerCharacter
import com.example.ui.components.formatNumber
import com.example.ui.theme.CoinGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotPink
import com.example.ui.theme.NeonDeepIndigo
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonSurface
import com.example.ui.theme.NeonVoid
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File
import java.io.FileOutputStream

@Composable
fun ShareCardScreen(
    playerName: String,
    playerLevel: Int,
    summary: RunSummary,
    bestScore: Int,
    coins: Int,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val character = GameCatalog.characterById(summary.characterId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NeonDeepIndigo, NeonVoid)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NeonScreenHeader(
            title = "SHARE SCORE",
            coins = coins,
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Visual Viral Score Card Preview
        Box(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .aspectRatio(0.76f)
                .clip(RoundedCornerShape(26.dp))
                .border(2.dp, Brush.linearGradient(listOf(ElectricCyan, HotPink)), RoundedCornerShape(26.dp))
                .background(NeonVoid)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_share_banner),
                contentDescription = "Neon Rush victory banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.55f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(NeonVoid.copy(alpha = 0.65f), Color.Transparent, NeonVoid.copy(alpha = 0.90f))
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                AnimatedNeonLogo(compact = true)

                Canvas(
                    modifier = Modifier
                        .size(130.dp)
                ) {
                    drawRunnerCharacter(
                        character = character,
                        centerX = size.width * 0.5f,
                        groundY = size.height * 0.85f,
                        scale = 1.25f,
                        animTime = 0.4f,
                        animState = CharacterAnimState.JUMP,
                        jumpOffsetPx = 10f
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$playerName  •  LVL $playerLevel",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatNumber(summary.score),
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 40.sp,
                        color = if (summary.isNewRecord) CoinGold else Color.White
                    )
                    Text(
                        text = if (summary.isNewRecord) "NEW RECORD!" else "BEST: ${formatNumber(bestScore)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = HotPink
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NeonSurface.copy(alpha = 0.88f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ShareStatCol("DIST", "${summary.distanceMeters}m", ElectricCyan)
                        ShareStatCol("COINS", "+${summary.coinsCollected}", CoinGold)
                        ShareStatCol("COMBO", "x${summary.maxCombo}", HotPink)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        GlowingArcadeButton(
            text = "SHARE NOW",
            icon = Icons.Default.Share,
            onClick = {
                shareScoreCardImage(
                    context = context,
                    playerName = playerName,
                    playerLevel = playerLevel,
                    summary = summary,
                    bestScore = bestScore,
                    characterName = character.name,
                    primaryColor = character.primaryColor.toArgb()
                )
            },
            testTag = "share_intent_button",
            gradientColors = listOf(ElectricCyan, HotPink),
            glowColor = HotPink,
            pulseScale = true,
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        )
    }
}

@Composable
private fun ShareStatCol(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(
            text = value,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = color
        )
    }
}

private fun shareScoreCardImage(
    context: Context,
    playerName: String,
    playerLevel: Int,
    summary: RunSummary,
    bestScore: Int,
    characterName: String,
    primaryColor: Int
) {
    runCatching {
        val w = 900
        val h = 1150
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)

        val bg = BitmapFactory.decodeResource(context.resources, R.drawable.img_share_banner)
        if (bg != null) {
            canvas.drawBitmap(bg, null, Rect(0, 0, w, h), null)
        }
        val overlayPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(0xCC070918.toInt(), 0x88070918.toInt(), 0xEE070918.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), overlayPaint)

        val borderPaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 12f
            color = ElectricCyan.toArgb()
        }
        canvas.drawRoundRect(RectF(18f, 18f, w - 18f, h - 18f), 42f, 42f, borderPaint)

        val titlePaint = Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 86f
            color = ElectricCyan.toArgb()
        }
        canvas.drawText("NEON RUSH", w / 2f, 160f, titlePaint)

        val subPaint = Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = 36f
            color = primaryColor
        }
        canvas.drawText("$playerName • LVL $playerLevel • $characterName", w / 2f, 240f, subPaint)

        val scorePaint = Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 136f
            color = if (summary.isNewRecord) CoinGold.toArgb() else Color.White.toArgb()
        }
        canvas.drawText(formatNumber(summary.score), w / 2f, 590f, scorePaint)

        val recPaint = Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 42f
            color = HotPink.toArgb()
        }
        canvas.drawText(
            if (summary.isNewRecord) "NEW PERSONAL RECORD!" else "BEST: ${formatNumber(bestScore)}",
            w / 2f,
            665f,
            recPaint
        )

        val statsPaint = Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = 40f
            color = Color.White.toArgb()
        }
        canvas.drawText(
            "DIST ${summary.distanceMeters}m   |   COINS +${summary.coinsCollected}   |   COMBO x${summary.maxCombo}",
            w / 2f,
            920f,
            statsPaint
        )

        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "neon_rush_score.png")
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "I just scored ${formatNumber(summary.score)} in NEON RUSH (${summary.distanceMeters}m, x${summary.maxCombo} combo)! Can you beat my run?"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Neon Rush Score"))
    }.onFailure {
        // Fallback text share if bitmap fails
        val textIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "I just scored ${formatNumber(summary.score)} in NEON RUSH (${summary.distanceMeters}m, x${summary.maxCombo} combo)!"
            )
        }
        context.startActivity(Intent.createChooser(textIntent, "Share Neon Rush Score"))
    }
}
