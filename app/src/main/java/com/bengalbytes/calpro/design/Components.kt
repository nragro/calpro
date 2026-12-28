package com.bengalbytes.calpro.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CalProLogoMark(
    modifier: Modifier = Modifier,
    topBarColor: Color = MaterialTheme.colorScheme.onSurface,
    checkColor: Color = BrandMint,
    strokeWidthDp: Dp = 8.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val scaleX = w / 108f
        val scaleY = h / 108f
        val sw = strokeWidthDp.toPx()

        // Top bar of equals sign: M32 34H76
        drawLine(
            color = topBarColor,
            start = Offset(32f * scaleX, 34f * scaleY),
            end = Offset(76f * scaleX, 34f * scaleY),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )

        // Lower bar of equals sign as a check mark: M36 58L52 74L74 48
        val checkPath = Path().apply {
            moveTo(36f * scaleX, 58f * scaleY)
            lineTo(52f * scaleX, 74f * scaleY)
            lineTo(74f * scaleX, 48f * scaleY)
        }
        drawPath(
            path = checkPath,
            color = checkColor,
            style = Stroke(
                width = sw,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

enum class KeyType {
    DIGIT, OPERATOR, EQUALS, FUNCTION, ACTION
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeyButton(
    text: String,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    type: KeyType = KeyType.DIGIT,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    val containerColor = when (type) {
        KeyType.DIGIT -> MaterialTheme.colorScheme.surface
        KeyType.OPERATOR -> MaterialTheme.colorScheme.surfaceVariant
        KeyType.EQUALS -> MaterialTheme.colorScheme.primary
        KeyType.FUNCTION -> MaterialTheme.colorScheme.surfaceVariant
        KeyType.ACTION -> MaterialTheme.colorScheme.errorContainer
    }

    val contentColor = when (type) {
        KeyType.DIGIT -> MaterialTheme.colorScheme.onSurface
        KeyType.OPERATOR -> MaterialTheme.colorScheme.primary
        KeyType.EQUALS -> MaterialTheme.colorScheme.onPrimary
        KeyType.FUNCTION -> MaterialTheme.colorScheme.onSurfaceVariant
        KeyType.ACTION -> MaterialTheme.colorScheme.onErrorContainer
    }

    Surface(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(
                onClick = {
                    if (type == KeyType.EQUALS) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    } else {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onClick()
                },
                onLongClick = {
                    if (onLongClick != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                }
            ),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = text,
                fontSize = if (text.length > 3) 15.sp else 22.sp,
                fontWeight = if (type == KeyType.EQUALS || type == KeyType.OPERATOR) FontWeight.Bold else FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ModeStrip(
    selectedMode: String,
    modes: List<String>,
    onModeSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        modes.forEach { mode ->
            val selected = selectedMode == mode
            val bg = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
            val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(bg)
                    .clickable { onModeSelected(mode) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mode,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = fg
                )
            }
        }
    }
}

@Composable
fun BalanceStrip(
    isBalanced: Boolean,
    message: String,
    modifier: Modifier = Modifier
) {
    val bg = if (isBalanced) BrandMint.copy(alpha = 0.2f) else BrandAmber.copy(alpha = 0.2f)
    val fg = if (isBalanced) BrandMint else BrandAmber

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = fg
            )
        }
    }
}
