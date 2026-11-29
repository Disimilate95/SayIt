package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Air
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.AppLanguage
import com.example.model.InfoDialogType
import com.example.model.ThemeMode
import com.example.ui.components.BackgroundGlow
import com.example.ui.components.CrisisSupportDialog
import com.example.ui.components.DisclaimerDialog
import com.example.ui.components.InfoDetailsDialog
import com.example.ui.components.InteractiveRecipientRow
import com.example.ui.components.MenuSheet
import com.example.ui.components.MindfulnessDialog
import com.example.ui.components.ModernMessengerBottomDock
import com.example.ui.components.ModernTopBar
import com.example.ui.components.RecipientPickerDialog
import com.example.ui.components.ReleaseBubble
import com.example.ui.components.SupportMessageCard
import com.example.ui.theme.LocalSayItColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * 6.2: Modular SayItScreen orchestrating the ephemeral void experience
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SayItScreen(
    viewModel: SayItViewModel,
    modifier: Modifier = Modifier,
    focusInputOnStart: Boolean = false
) {
    val state by viewModel.uiState.collectAsState()
    val strings = viewModel.getStrings()
    val customColors = LocalSayItColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val inputFocusRequester = remember { FocusRequester() }

    LaunchedEffect(focusInputOnStart) {
        if (focusInputOnStart && !state.showDisclaimer) {
            try {
                inputFocusRequester.requestFocus()
            } catch (_: Exception) {
                // Focus requester not yet attached
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startRecording(true)
        } else {
            viewModel.showToast(strings.micPermissionRequired)
        }
    }

    // Shake offset for empty state warning
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(state.shakeTrigger) {
        if (state.shakeTrigger > 0L) {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(-14f, tween(45))
            shakeOffset.animateTo(14f, tween(50))
            shakeOffset.animateTo(-10f, tween(45))
            shakeOffset.animateTo(10f, tween(45))
            shakeOffset.animateTo(-4f, tween(40))
            shakeOffset.animateTo(0f, tween(40))
        }
    }

    // Airplane flight animation in release button
    val planeFlightOffset = remember { Animatable(0f) }
    LaunchedEffect(state.isReleasing) {
        if (state.isReleasing) {
            planeFlightOffset.animateTo(40f, tween(500, easing = FastOutSlowInEasing))
            planeFlightOffset.snapTo(0f)
        }
    }

    // Pulsing mic button animation
    val infiniteTransition = rememberInfiniteTransition(label = "MicPulseTransition")
    val micPulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "MicScale"
    )

    // Touch interaction scales
    val micInteractionSource = remember { MutableInteractionSource() }
    val isMicPressed by micInteractionSource.collectIsPressedAsState()
    val animatedMicTouchScale by animateFloatAsState(
        targetValue = if (isMicPressed) 0.90f else 1f,
        animationSpec = tween(100),
        label = "MicTouchScale"
    )

    val releaseInteractionSource = remember { MutableInteractionSource() }
    val isReleasePressed by releaseInteractionSource.collectIsPressedAsState()
    val animatedReleaseTouchScale by animateFloatAsState(
        targetValue = if (isReleasePressed) 0.92f else 1f,
        animationSpec = tween(100),
        label = "ReleaseTouchScale"
    )

    // 3.2: Vertical swipe up drag state to release thought
    val dragOffsetY = remember { Animatable(0f) }
    val swipeAlpha = ((140f - (-dragOffsetY.value)) / 140f).coerceIn(0.2f, 1f)

    BackgroundGlow(modifier = modifier) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .pointerInput(state.isReleasing) {
                    if (state.isReleasing) {
                        detectTapGestures(
                            onTap = { viewModel.skipReleaseAnimation() }
                        )
                    }
                }
        ) {
            val maxDockInputHeight = (maxHeight * 0.40f).coerceIn(110.dp, 260.dp)

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. TOP BAR (SayIt Brand Pill, Language, Theme, Menu)
                ModernTopBar(
                    strings = strings,
                    currentLanguage = state.currentLanguage,
                    isDarkActive = customColors.isDark,
                    onOpenMenu = { viewModel.openMenu() },
                    onOpenDisclaimer = { viewModel.openInfoDialog(InfoDialogType.DISCLAIMER) },
                    onToggleLanguage = {
                        val nextLang = when (state.currentLanguage) {
                            AppLanguage.RUSSIAN -> AppLanguage.KYRGYZ
                            AppLanguage.KYRGYZ -> AppLanguage.ENGLISH
                            AppLanguage.ENGLISH -> AppLanguage.RUSSIAN
                        }
                        viewModel.setLanguage(nextLang)
                    },
                    onToggleTheme = {
                        val nextMode = when (state.themeMode) {
                            ThemeMode.SYSTEM -> if (customColors.isDark) ThemeMode.LIGHT else ThemeMode.DARK
                            ThemeMode.LIGHT -> ThemeMode.DARK
                            ThemeMode.DARK -> ThemeMode.LIGHT
                        }
                        viewModel.setThemeMode(nextMode)
                    }
                )

                // 2. WORKING RECIPIENT SELECTOR ROW
                InteractiveRecipientRow(
                    recipient = state.recipient,
                    strings = strings,
                    onClick = { viewModel.openRecipientPicker() }
                )

                // 3. CENTRAL CHAT AREA & EPHEMERAL VOID
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val chatScrollState = rememberScrollState()

                    // --- IDLE STATE: Serene empty void (no input field in the middle) ---
                    if (state.releaseStage == 0) {
                        val idleScrollState = rememberScrollState()
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(idleScrollState)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
                                .alpha(swipeAlpha)
                                .pointerInput(state.text, state.hasRecording) {
                                    detectVerticalDragGestures(
                                        onDragEnd = {
                                            if (dragOffsetY.value <= -110f) {
                                                viewModel.releaseThought()
                                            }
                                            scope.launch { dragOffsetY.animateTo(0f, spring()) }
                                        },
                                        onDragCancel = {
                                            scope.launch { dragOffsetY.animateTo(0f, spring()) }
                                        },
                                        onVerticalDrag = { change, dragAmount ->
                                            change.consume()
                                            val newOffset = (dragOffsetY.value + dragAmount).coerceIn(-160f, 0f)
                                            scope.launch { dragOffsetY.snapTo(newOffset) }
                                        }
                                    )
                                }
                        ) {
                            // Serene status badge
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(customColors.pillBackground)
                                    .border(1.dp, customColors.pillBorder, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 16.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "✨",
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = strings.quietTitle,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = customColors.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = strings.quietSubtitle,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = customColors.textSecondary,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.widthIn(max = 320.dp)
                            )

                            Spacer(modifier = Modifier.height(22.dp))

                            // On-demand Breathing & Mindfulness feature button
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = customColors.pillBackground,
                                border = BorderStroke(1.dp, customColors.pillBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .clickable { viewModel.openMindfulnessDialog() }
                                    .testTag("breathing_exercises_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Air,
                                        contentDescription = strings.breathingExercises,
                                        tint = customColors.releaseButtonColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.breathingExercises,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = customColors.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // --- STAGE 1 & 2: OUTGOING MESSENGER MESSAGE BUBBLE ---
                    if (state.releaseStage in 1..2) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(chatScrollState),
                            horizontalAlignment = Alignment.End
                        ) {
                            ReleaseBubble(
                                releaseStage = state.releaseStage,
                                sentRecipient = state.sentRecipient,
                                sentText = state.sentText,
                                sentHasAudio = state.sentHasAudio,
                                sentDurationSeconds = state.sentDurationSeconds,
                                sentTime = state.sentTime,
                                strings = strings
                            )

                            if (state.releaseStage == 1 && state.canUndoRelease) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(customColors.pillBackground)
                                        .border(1.dp, customColors.pillBorder, RoundedCornerShape(18.dp))
                                        .clickable { viewModel.undoRelease() }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                        .testTag("undo_release_button"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Undo,
                                        contentDescription = strings.undoRelease,
                                        tint = customColors.textPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = strings.undoRelease,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = customColors.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // --- STAGE 3 & 4: SUPPORTIVE MESSAGE EMERGENCE ---
                    SupportMessageCard(
                        releaseStage = state.releaseStage,
                        supportMessage = state.supportMessage
                    )
                }

                // 4. BOTTOM DOCK (Voice Recording, Multiline Text Input, Instant Release)
                ModernMessengerBottomDock(
                    text = state.text,
                    isRecording = state.isRecording,
                    hasRecording = state.hasRecording,
                    isReleasing = state.isReleasing,
                    isPlaying = state.isPlaying,
                    durationSeconds = state.durationSeconds,
                    playbackProgress = state.playbackProgress,
                    amplitudes = state.amplitudes,
                    volume = state.volume,
                    strings = strings,
                    shakeOffset = shakeOffset.value,
                    animatedMicScale = if (state.isRecording) micPulseScale * animatedMicTouchScale else animatedMicTouchScale,
                    animatedReleaseScale = animatedReleaseTouchScale,
                    planeFlightOffset = planeFlightOffset.value,
                    maxInputHeight = maxDockInputHeight,
                    focusRequester = inputFocusRequester,
                    onTextChanged = { viewModel.onTextChanged(it) },
                    onMicClick = {
                        if (state.isRecording) {
                            viewModel.stopRecording()
                        } else {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPermission) {
                                viewModel.startRecording(true)
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    onReleaseClick = { viewModel.releaseThought() },
                    onStopRecording = { viewModel.stopRecording() },
                    onTogglePlay = { viewModel.togglePlayback() },
                    onRerecord = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPermission) {
                            viewModel.startRecording(true)
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    onDeleteRecording = { viewModel.deleteRecording() },
                    onVolumeChange = { viewModel.setVolume(it) },
                    micInteractionSource = micInteractionSource,
                    releaseInteractionSource = releaseInteractionSource
                )
            }

            // Floating Toast notification
            state.toastMessage?.let { toast ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 70.dp)
                        .align(Alignment.TopCenter),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (customColors.isDark) Color(0xE6111827) else Color(0xFAF8FAFC),
                        border = BorderStroke(1.dp, customColors.cardBorder),
                        shadowElevation = 10.dp
                    ) {
                        Text(
                            text = toast,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = customColors.textPrimary,
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }

    // Modal Recipient Picker Dialog
    if (state.showRecipientPicker) {
        RecipientPickerDialog(
            currentRecipient = state.recipient,
            currentLanguage = state.currentLanguage,
            onRecipientSelected = { viewModel.setRecipient(it) },
            onDismiss = { viewModel.closeRecipientPicker() }
        )
    }

    // Modal Crisis Support Dialog (1.2)
    if (state.showCrisisDialog) {
        CrisisSupportDialog(
            language = state.currentLanguage,
            onForceRelease = { viewModel.forceReleaseCrisis() },
            onStayAndWrite = { viewModel.dismissCrisisDialog() }
        )
    }

    // On-demand Breathing & Mindfulness Dialog
    if (state.showMindfulnessDialog) {
        MindfulnessDialog(
            language = state.currentLanguage,
            onDismiss = { viewModel.dismissMindfulnessDialog() }
        )
    }

    // Modal Disclaimer (Onboarding)
    if (state.showDisclaimer) {
        DisclaimerDialog(
            strings = strings,
            currentLanguage = state.currentLanguage,
            onDismiss = { viewModel.dismissDisclaimer() }
        )
    }

    // Modal Info Dialog (About, Support with hotlines)
    state.activeInfoDialog?.let { dialogType ->
        InfoDetailsDialog(
            type = dialogType,
            strings = strings,
            onDismiss = { viewModel.closeInfoDialog() }
        )
    }

    // Modal Bottom Sheet Menu
    if (state.showMenu) {
        MenuSheet(
            sheetState = sheetState,
            currentLanguage = state.currentLanguage,
            currentThemeMode = state.themeMode,
            strings = strings,
            onLanguageSelected = { viewModel.setLanguage(it) },
            onThemeModeSelected = { viewModel.setThemeMode(it) },
            onOpenBreathing = { viewModel.openMindfulnessDialog() },
            onOpenInfoDialog = { viewModel.openInfoDialog(it) },
            onShareApp = { viewModel.shareApp() },
            onDismiss = { viewModel.closeMenu() }
        )
    }
}
