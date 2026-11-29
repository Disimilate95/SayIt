package com.example.ui.components

import android.view.View
import android.view.ViewTreeObserver
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.model.SayItStrings
import com.example.ui.theme.AccentRedRecord
import com.example.ui.theme.AccentRedRecordGlow
import com.example.ui.theme.LocalSayItColors
import kotlin.math.roundToInt

/**
 * 6.2: Modern Messenger Bottom Dock:
 * - Left: Voice Recording button
 * - Middle: Multiline expandable Text Input Field (up to maxInputHeight with internal scroll)
 * - Right: "Отпустить" (Release) button (tap immediately releases; heavy text/audio offers Undo during Stage 1)
 */
@Composable
fun ModernMessengerBottomDock(
    text: String,
    isRecording: Boolean,
    hasRecording: Boolean,
    isReleasing: Boolean,
    isPlaying: Boolean,
    durationSeconds: Int,
    playbackProgress: Float,
    amplitudes: List<Float>,
    volume: Float,
    strings: SayItStrings,
    shakeOffset: Float,
    animatedMicScale: Float,
    animatedReleaseScale: Float,
    planeFlightOffset: Float,
    maxInputHeight: Dp = 180.dp,
    focusRequester: FocusRequester = remember { FocusRequester() },
    onTextChanged: (String) -> Unit,
    onMicClick: () -> Unit,
    onReleaseClick: () -> Unit,
    onStopRecording: () -> Unit,
    onTogglePlay: () -> Unit,
    onRerecord: () -> Unit,
    onDeleteRecording: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    micInteractionSource: MutableInteractionSource,
    releaseInteractionSource: MutableInteractionSource
) {
    val customColors = LocalSayItColors.current
    val hasContent = text.trim().isNotEmpty() || ((hasRecording || isRecording) && !isReleasing)
    val inputScrollState = rememberScrollState()

    val view = LocalView.current
    val density = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val navBottomPx = WindowInsets.navigationBars.getBottom(density)

    var baselineBottomOnScreenPx by remember { mutableIntStateOf(0) }
    var currentBottomOnScreenPx by remember { mutableIntStateOf(0) }

    DisposableEffect(view) {
        val loc = IntArray(2)
        fun updateViewBounds() {
            view.getLocationOnScreen(loc)
            val bottom = loc[1] + view.height
            if (bottom > 0) {
                currentBottomOnScreenPx = bottom
                val rootInsets = ViewCompat.getRootWindowInsets(view)
                val imeNow = rootInsets?.getInsets(WindowInsetsCompat.Type.ime())?.bottom ?: 0
                if (imeNow == 0 || baselineBottomOnScreenPx == 0 || bottom > baselineBottomOnScreenPx) {
                    baselineBottomOnScreenPx = bottom
                }
            }
        }
        updateViewBounds()
        val globalLayoutListener = ViewTreeObserver.OnGlobalLayoutListener { updateViewBounds() }
        val scrollChangedListener = ViewTreeObserver.OnScrollChangedListener { updateViewBounds() }
        val layoutChangeListener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> updateViewBounds() }
        view.viewTreeObserver.addOnGlobalLayoutListener(globalLayoutListener)
        view.viewTreeObserver.addOnScrollChangedListener(scrollChangedListener)
        view.addOnLayoutChangeListener(layoutChangeListener)
        onDispose {
            view.viewTreeObserver.removeOnGlobalLayoutListener(globalLayoutListener)
            view.viewTreeObserver.removeOnScrollChangedListener(scrollChangedListener)
            view.removeOnLayoutChangeListener(layoutChangeListener)
        }
    }

    val osShiftedBottomPx = if (baselineBottomOnScreenPx > 0 && currentBottomOnScreenPx > 0) {
        (baselineBottomOnScreenPx - currentBottomOnScreenPx).coerceAtLeast(0)
    } else {
        0
    }
    val effectiveNavPx = (navBottomPx - osShiftedBottomPx).coerceAtLeast(0)
    val effectiveImePx = (imeBottomPx - osShiftedBottomPx).coerceAtLeast(0)
    val bottomInsetDp = with(density) { maxOf(effectiveNavPx, effectiveImePx).toDp() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = bottomInsetDp)
            .consumeWindowInsets(PaddingValues(bottom = bottomInsetDp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .offset { IntOffset(shakeOffset.roundToInt(), 0) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Expandable voice recording player card above the dock (immediately hides on release)
        AnimatedVisibility(
            visible = (isRecording || hasRecording) && !isReleasing,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            VoiceRecordBar(
                isRecording = isRecording,
                hasRecording = hasRecording,
                isPlaying = isPlaying,
                durationSeconds = durationSeconds,
                playbackProgress = playbackProgress,
                amplitudes = amplitudes,
                volume = volume,
                strings = strings,
                onStopRecording = onStopRecording,
                onTogglePlay = onTogglePlay,
                onRerecord = onRerecord,
                onDelete = onDeleteRecording,
                onVolumeChange = onVolumeChange,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Modern Messenger Input Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(28.dp),
            color = customColors.dockBackground,
            border = BorderStroke(1.dp, customColors.dockBorder),
            shadowElevation = 14.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. LEFT: Voice Recording Button
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .scale(animatedMicScale)
                        .shadow(
                            elevation = if (isRecording) 12.dp else 2.dp,
                            shape = CircleShape,
                            spotColor = if (isRecording) AccentRedRecordGlow else Color(0x30000000)
                        )
                        .clip(CircleShape)
                        .background(
                            if (isRecording) {
                                Brush.radialGradient(listOf(AccentRedRecord, Color(0xFFDC2626)))
                            } else {
                                SolidColor(customColors.micIdleBackground)
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = if (isRecording) Color(0x80FFFFFF) else customColors.pillBorder,
                            shape = CircleShape
                        )
                        .clickable(
                            interactionSource = micInteractionSource,
                            indication = null,
                            onClick = onMicClick
                        )
                        .testTag("microphone_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isRecording) strings.stopRecording else strings.recordVoice,
                        tint = if (isRecording) Color.White else customColors.micIdleIconColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // 2. MIDDLE: Multiline Rounded Text Input Field
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp, max = maxInputHeight)
                        .clip(RoundedCornerShape(23.dp))
                        .background(customColors.inputBackground)
                        .border(1.dp, customColors.inputBorder, RoundedCornerShape(23.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(inputScrollState)
                        ) {
                            BasicTextField(
                                value = text,
                                onValueChange = onTextChanged,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                                    .testTag("thought_text_field"),
                                keyboardOptions = KeyboardOptions(
                                    autoCorrectEnabled = false,
                                    capitalization = KeyboardCapitalization.Sentences
                                ),
                                // Note: In Compose BasicTextField, imeOptions cannot directly set
                                // EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING without an AndroidView wrapper.
                                // Setting autoCorrectEnabled = false instructs the IME not to autocorrect or predict.
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = customColors.textPrimary,
                                    fontSize = 15.sp,
                                    lineHeight = 21.sp
                                ),
                                cursorBrush = SolidColor(customColors.releaseButtonColor),
                                decorationBox = { innerTextField ->
                                    if (text.isEmpty()) {
                                        Text(
                                            text = strings.placeholder.lines().firstOrNull() ?: strings.placeholder,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = customColors.textMuted,
                                                fontSize = 14.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                        }

                        // Clear button if user has entered text
                        if (text.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onTextChanged("") }
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = strings.clearText,
                                    tint = customColors.textMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // 3. RIGHT: "Отпустить" (Release) Button
                Box(
                    modifier = Modifier
                        .height(46.dp)
                        .scale(animatedReleaseScale)
                        .shadow(
                            elevation = if (hasContent) 10.dp else 2.dp,
                            shape = RoundedCornerShape(23.dp),
                            spotColor = if (hasContent) Color(0x500284C7) else Color(0x20000000)
                        )
                        .clip(RoundedCornerShape(23.dp))
                        .background(
                            brush = if (hasContent) {
                                Brush.horizontalGradient(customColors.releaseButtonGradient)
                            } else {
                                Brush.horizontalGradient(
                                    listOf(
                                        customColors.releaseButtonColor.copy(alpha = 0.55f),
                                        customColors.releaseButtonColor.copy(alpha = 0.45f)
                                    )
                                )
                            }
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(Color(0x50FFFFFF), Color(0x10FFFFFF))
                            ),
                            shape = RoundedCornerShape(23.dp)
                        )
                        .clickable(
                            interactionSource = releaseInteractionSource,
                            indication = null,
                            onClick = onReleaseClick
                        )
                        .padding(horizontal = 14.dp)
                        .testTag("release_button"),
                    contentAlignment = Alignment.Center
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = strings.releaseButton,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(16.dp)
                                .offset(
                                    x = planeFlightOffset.dp,
                                    y = (-planeFlightOffset).dp
                                )
                        )
                    }
                }
            }
        }
    }
}
