package com.bengalbytes.calpro.splash

import android.animation.ValueAnimator
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bengalbytes.calpro.design.BrandMint
import com.bengalbytes.calpro.design.CalProLogoMark
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LETTER_STAGGER = 0.06f

internal fun letterProgress(master: Float, index: Int, count: Int): Float {
    val span = 1f - LETTER_STAGGER * (count - 1)
    return ((master - index * LETTER_STAGGER) / span).coerceIn(0f, 1f)
}

@Composable
fun BrandIntro(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val reduceMotion = remember {
        !ValueAnimator.areAnimatorsEnabled()
    }

    val word = "Cal Pro"
    val master = remember { Animatable(0f) }
    val glow = remember { Animatable(0f) }
    val underline = remember { Animatable(0f) }
    val sweep = remember { Animatable(0f) }
    var skipRequested by remember { mutableStateOf(false) }

    val calStyle = MaterialTheme.typography.headlineLarge.copy(
        fontSize = 56.sp,
        fontWeight = FontWeight.Normal,
        color = MaterialTheme.colorScheme.onSurface
    )
    val proStyle = calStyle.copy(fontWeight = FontWeight.Bold, color = BrandMint)

    LaunchedEffect(reduceMotion, skipRequested) {
        if (reduceMotion || skipRequested) {
            master.snapTo(1f)
            glow.snapTo(0.35f)
            underline.snapTo(1f)
            sweep.snapTo(1f)
        } else {
            coroutineScope {
                launch { glow.animateTo(0.35f, tween(600)) }
                launch { underline.animateTo(1f, tween(400, delayMillis = 300)) }
                master.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                } else {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
                sweep.animateTo(1f, tween(600, easing = LinearEasing))
            }
        }
        delay(200)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { skipRequested = true },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(280.dp)
                .graphicsLayer { alpha = glow.value }
                .background(Brush.radialGradient(listOf(BrandMint.copy(alpha = 0.5f), Color.Transparent)), CircleShape)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // App Logo solved equals mark
            CalProLogoMark(
                modifier = Modifier
                    .size(96.dp)
                    .graphicsLayer {
                        alpha = master.value
                        scaleX = 0.8f + (master.value * 0.2f)
                        scaleY = 0.8f + (master.value * 0.2f)
                    },
                topBarColor = MaterialTheme.colorScheme.onSurface,
                checkColor = BrandMint,
                strokeWidthDp = 9.dp
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.drawWithContent {
                    drawContent()
                    val x = size.width * (sweep.value * 1.4f - 0.2f)
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.65f), Color.Transparent),
                            start = Offset(x - size.width * 0.15f, 0f),
                            end = Offset(x + size.width * 0.15f, 0f)
                        ),
                        blendMode = BlendMode.SrcAtop
                    )
                }
            ) {
                word.forEachIndexed { index, letter ->
                    Text(
                        text = letter.toString(),
                        style = if (index < 3) calStyle else proStyle,
                        modifier = Modifier.graphicsLayer {
                            val p = letterProgress(master.value, index, word.length)
                            alpha = p
                            translationY = (1f - p) * 24.dp.toPx()
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(3.dp)
                    .graphicsLayer {
                        scaleX = underline.value
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .background(BrandMint)
            )

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Solve the number.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.graphicsLayer { alpha = master.value }
            )
        }
    }
}
