package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalSayItColors
import kotlin.math.roundToInt

/**
 * 6.2: Soothing Support Message emergence card shown during releaseStage 3 & 4
 */
@Composable
fun SupportMessageCard(
    releaseStage: Int,
    supportMessage: String?,
    modifier: Modifier = Modifier
) {
    val customColors = LocalSayItColors.current
    val isMessagePhase = releaseStage in 3..4

    val messageAlpha by animateFloatAsState(
        targetValue = when (releaseStage) {
            3 -> 1f
            else -> 0f
        },
        animationSpec = tween(
            durationMillis = if (releaseStage == 3) 550 else 450,
            easing = FastOutSlowInEasing
        ),
        label = "SupportMessageAlpha"
    )

    val messageOffsetY by animateFloatAsState(
        targetValue = when (releaseStage) {
            3 -> 0f
            4 -> -22f
            else -> 16f
        },
        animationSpec = tween(
            durationMillis = if (releaseStage == 3) 550 else 450,
            easing = FastOutSlowInEasing
        ),
        label = "SupportMessageOffset"
    )

    val messageScale by animateFloatAsState(
        targetValue = when (releaseStage) {
            3 -> 1.0f
            else -> 0.94f
        },
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "SupportMessageScale"
    )

    if (isMessagePhase && messageAlpha > 0.01f && supportMessage != null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 420.dp)
                .offset { IntOffset(0, messageOffsetY.roundToInt()) }
                .scale(messageScale)
                .alpha(messageAlpha)
        ) {
            // Soft ethereal back-glow halo
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(130.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                customColors.releaseButtonColor.copy(alpha = 0.20f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Glass supportive card
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = if (customColors.isDark) Color(0xF2111827) else Color(0xFDF8FAFC),
                border = BorderStroke(1.dp, customColors.cardBorder),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Soothing glowing emblem
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        customColors.releaseButtonColor.copy(alpha = 0.22f),
                                        customColors.releaseButtonColor.copy(alpha = 0.06f)
                                    )
                                )
                            )
                            .border(1.dp, customColors.releaseButtonColor.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = customColors.releaseButtonColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Text(
                        text = supportMessage,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = customColors.textPrimary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.5.sp,
                            lineHeight = 24.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
