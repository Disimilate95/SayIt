package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SayItStrings
import com.example.ui.theme.LocalSayItColors
import kotlin.math.roundToInt

/**
 * 6.2: Outgoing messenger bubble appearing during releaseStage 1 and dissolving in stage 2
 */
@Composable
fun ReleaseBubble(
    releaseStage: Int,
    sentRecipient: String,
    sentText: String?,
    sentHasAudio: Boolean,
    sentDurationSeconds: Int,
    sentTime: String,
    strings: SayItStrings,
    modifier: Modifier = Modifier
) {
    val customColors = LocalSayItColors.current
    val isBubbleVisible = releaseStage in 1..2

    val bubbleAlpha by animateFloatAsState(
        targetValue = when (releaseStage) {
            1 -> 1f
            2 -> 0f // smooth evaporation into the void
            else -> 0f
        },
        animationSpec = tween(
            durationMillis = if (releaseStage == 2) 650 else 250,
            easing = FastOutSlowInEasing
        ),
        label = "MessengerBubbleAlpha"
    )

    val bubbleOffsetY by animateFloatAsState(
        targetValue = when (releaseStage) {
            1 -> 0f
            2 -> -32f // floats smoothly upward
            else -> 16f
        },
        animationSpec = tween(
            durationMillis = if (releaseStage == 2) 650 else 250,
            easing = FastOutSlowInEasing
        ),
        label = "MessengerBubbleOffsetY"
    )

    val bubbleScale by animateFloatAsState(
        targetValue = when (releaseStage) {
            1 -> 1f
            2 -> 1.04f // gentle expansion as it dissolves
            else -> 0.94f
        },
        animationSpec = tween(
            durationMillis = if (releaseStage == 2) 650 else 250,
            easing = FastOutSlowInEasing
        ),
        label = "MessengerBubbleScale"
    )

    if (isBubbleVisible && bubbleAlpha > 0.01f) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .offset { IntOffset(0, bubbleOffsetY.roundToInt()) }
                .scale(bubbleScale)
                .alpha(bubbleAlpha),
            horizontalAlignment = Alignment.End
        ) {
            // Outgoing messenger bubble
            val outgoingBubbleShape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = 18.dp,
                bottomEnd = 4.dp
            )

            Box(
                modifier = Modifier
                    .shadow(
                        elevation = 6.dp,
                        shape = outgoingBubbleShape,
                        ambientColor = Color(0x33000000),
                        spotColor = Color(0x33000000)
                    )
                    .clip(outgoingBubbleShape)
                    .background(
                        brush = Brush.horizontalGradient(customColors.bubbleGradient)
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(Color(0x55FFFFFF), Color(0x18FFFFFF))
                        ),
                        shape = outgoingBubbleShape
                    )
                    .widthIn(min = 130.dp, max = 320.dp)
                    .testTag("thought_bubble_card")
            ) {
                Column(
                    modifier = Modifier.padding(
                        start = 13.dp,
                        end = 13.dp,
                        top = 9.dp,
                        bottom = 7.dp
                    )
                ) {
                    // Header inside bubble: Recipient indication badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .padding(bottom = 5.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x28FFFFFF))
                            .padding(horizontal = 7.dp, vertical = 2.5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.95f),
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "${strings.recipientPrefix} $sentRecipient",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }

                    // Audio message snippet
                    if (sentHasAudio) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x22FFFFFF))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            val m = sentDurationSeconds / 60
                            val s = sentDurationSeconds % 60
                            Text(
                                text = String.format("%02d:%02d", m, s),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            )
                            Text(
                                text = strings.voiceBubbleLabel,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    // Text snippet
                    sentText?.let { textMsg ->
                        Text(
                            text = textMsg,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = Color.White,
                                fontSize = 15.sp,
                                lineHeight = 21.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            modifier = Modifier.padding(top = 1.dp)
                        )
                    }

                    // Messenger timestamp & read checks
                    Row(
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = sentTime,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.80f),
                                fontSize = 12.sp
                            )
                        )
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            // Ephemeral note under the message
            Text(
                text = strings.dissolveIn2Sec,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = customColors.textMuted,
                    fontSize = 12.sp
                ),
                modifier = Modifier.padding(top = 6.dp, end = 4.dp)
            )
        }
    }
}
