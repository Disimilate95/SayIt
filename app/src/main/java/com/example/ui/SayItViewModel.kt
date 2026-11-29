package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioRecorderManager
import com.example.model.AppLanguage
import com.example.model.InfoDialogType
import com.example.model.SayItStrings
import com.example.model.ThemeMode
import com.example.model.TranslationProvider
import com.example.model.TriggerCategory
import com.example.model.TriggerSystem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SayItUiState(
    val text: String = "",
    val isRecording: Boolean = false,
    val hasRecording: Boolean = false,
    val isPlaying: Boolean = false,
    val durationSeconds: Int = 0,
    val playbackProgress: Float = 0f,
    val amplitudes: List<Float> = List(28) { 0.15f },
    val volume: Float = 1.0f,
    val isReleasing: Boolean = false,
    val releaseStage: Int = 0, // 0: idle, 1: messenger bubble 2s, 2: smooth dissolve, 3: supportive message, 4: fade message
    val canUndoRelease: Boolean = false,
    val sentText: String? = null,
    val sentHasAudio: Boolean = false,
    val sentDurationSeconds: Int = 0,
    val sentTime: String = "",
    val recipient: String = "В пустоту",
    val sentRecipient: String = "В пустоту",
    val showRecipientPicker: Boolean = false,
    val supportMessage: String? = null,
    val activeTriggerCategory: TriggerCategory = TriggerCategory.NEUTRAL,
    val shakeTrigger: Long = 0L,
    val currentLanguage: AppLanguage = AppLanguage.RUSSIAN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showDisclaimer: Boolean = false,
    val showCrisisDialog: Boolean = false,
    val showMindfulnessDialog: Boolean = false,
    val showMenu: Boolean = false,
    val activeInfoDialog: InfoDialogType? = null,
    val toastMessage: String? = null
)

class SayItViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("sayit_prefs", Context.MODE_PRIVATE)
    val recorderManager = AudioRecorderManager(application)

    private val savedLangCode = prefs.getString("key_language", AppLanguage.RUSSIAN.code) ?: AppLanguage.RUSSIAN.code
    private val initialLang = AppLanguage.values().firstOrNull { it.code == savedLangCode } ?: AppLanguage.RUSSIAN

    private val defaultRecipient = when (initialLang) {
        AppLanguage.KYRGYZ -> "Ааламга"
        AppLanguage.RUSSIAN -> "В пустоту"
        AppLanguage.ENGLISH -> "Into the void"
    }
    private val savedRecipient = prefs.getString("key_recipient", defaultRecipient) ?: defaultRecipient

    private val savedTheme = prefs.getString("key_theme", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
    private val initialTheme = try { ThemeMode.valueOf(savedTheme) } catch (e: Exception) { ThemeMode.SYSTEM }

    private val hasSeenDisclaimer = prefs.getBoolean("key_has_seen_disclaimer", false)

    // 6.3: Unified MutableStateFlow<SayItUiState> replacing nested combines and PartialStates
    private val _uiState = MutableStateFlow(
        SayItUiState(
            currentLanguage = initialLang,
            recipient = savedRecipient,
            sentRecipient = savedRecipient,
            themeMode = initialTheme,
            showDisclaimer = !hasSeenDisclaimer
        )
    )
    val uiState: StateFlow<SayItUiState> = _uiState.asStateFlow()

    private var releaseJob: Job? = null

    init {
        recorderManager.onAutoStopMaxDuration = {
            vibrateDevice(50)
            showToast(getStrings().maxDurationReached)
        }

        // Collect recorder states into single _uiState
        viewModelScope.launch {
            recorderManager.isRecording.collect { rec -> _uiState.update { it.copy(isRecording = rec) } }
        }
        viewModelScope.launch {
            recorderManager.hasRecording.collect { has -> _uiState.update { it.copy(hasRecording = has) } }
        }
        viewModelScope.launch {
            recorderManager.isPlaying.collect { play -> _uiState.update { it.copy(isPlaying = play) } }
        }
        viewModelScope.launch {
            recorderManager.durationSeconds.collect { dur -> _uiState.update { it.copy(durationSeconds = dur) } }
        }
        viewModelScope.launch {
            recorderManager.playbackProgress.collect { prog -> _uiState.update { it.copy(playbackProgress = prog) } }
        }
        viewModelScope.launch {
            recorderManager.amplitudes.collect { amps -> _uiState.update { it.copy(amplitudes = amps) } }
        }
        viewModelScope.launch {
            recorderManager.volume.collect { vol -> _uiState.update { it.copy(volume = vol) } }
        }
    }

    fun getStrings(): SayItStrings = TranslationProvider.get(_uiState.value.currentLanguage)

    fun onTextChanged(newText: String) {
        _uiState.update { it.copy(text = newText) }
    }

    fun setRecipient(newRecipient: String) {
        val trimmed = newRecipient.trim()
        if (trimmed.isNotEmpty()) {
            _uiState.update { it.copy(recipient = trimmed, sentRecipient = trimmed) }
            prefs.edit().putString("key_recipient", trimmed).apply()
        }
    }

    fun openRecipientPicker() {
        _uiState.update { it.copy(showRecipientPicker = true) }
    }

    fun closeRecipientPicker() {
        _uiState.update { it.copy(showRecipientPicker = false) }
    }

    fun startRecording(hasPermission: Boolean) {
        if (!hasPermission) {
            showToast(getStrings().micPermissionRequired)
            return
        }
        vibrateDevice(40)
        val started = recorderManager.startRecording()
        if (!started) {
            showToast(getStrings().micAccessError)
        }
    }

    fun stopRecording() {
        vibrateDevice(40)
        recorderManager.stopRecording()
    }

    fun togglePlayback() {
        recorderManager.togglePlayback()
    }

    fun deleteRecording() {
        vibrateDevice(20)
        recorderManager.wipeData()
    }

    fun setVolume(vol: Float) {
        recorderManager.setVolume(vol)
    }

    fun releaseThought() {
        if (_uiState.value.isReleasing) return

        val rawText = _uiState.value.text.trim()
        val hasText = rawText.isNotEmpty()
        val wasRecording = recorderManager.isRecording.value
        val hasAudio = recorderManager.hasRecording.value || wasRecording

        if (!hasText && !hasAudio) {
            _uiState.update { it.copy(shakeTrigger = System.currentTimeMillis()) }
            vibrateDevice(60)
            showToast(getStrings().emptyWarning)
            return
        }

        // 1. Precise trigger detection
        val category = TriggerSystem.detectCategory(rawText)

        // 1.2: If CRISIS, do NOT dissolve or play thought-released animation.
        // Show supportive CrisisSupportDialog and do not erase text.
        if (category == TriggerCategory.CRISIS) {
            if (wasRecording) {
                recorderManager.stopRecording()
            }
            _uiState.update {
                it.copy(
                    activeTriggerCategory = TriggerCategory.CRISIS,
                    showCrisisDialog = true
                )
            }
            vibrateDevice(60)
            return
        }

        performReleaseSequence(rawText, hasText, hasAudio, category)
    }

    private fun performReleaseSequence(
        rawText: String,
        hasText: Boolean,
        hasAudio: Boolean,
        category: TriggerCategory
    ) {
        val wasRecording = recorderManager.isRecording.value
        val preStopDuration = recorderManager.durationSeconds.value
        if (wasRecording) {
            recorderManager.stopRecording()
        }
        recorderManager.pausePlayback()

        val finalHasAudio = hasAudio && (recorderManager.hasRecording.value || wasRecording)
        val finalDuration = if (finalHasAudio) {
            maxOf(1, maxOf(preStopDuration, recorderManager.durationSeconds.value))
        } else {
            0
        }

        val message = TriggerSystem.getSupportMessage(category, _uiState.value.currentLanguage)
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val allowUndo = (category != TriggerCategory.CRISIS) && (finalHasAudio || rawText.length > 80)

        _uiState.update {
            it.copy(
                activeTriggerCategory = category,
                supportMessage = message,
                sentText = if (hasText) rawText else null,
                sentHasAudio = finalHasAudio,
                sentDurationSeconds = finalDuration,
                sentTime = timeFormat,
                sentRecipient = it.recipient,
                text = "", // Clear input field immediately
                isReleasing = true,
                releaseStage = 1,
                canUndoRelease = allowUndo
            )
        }

        vibrateDevice(45)

        releaseJob?.cancel()
        releaseJob = viewModelScope.launch {
            val animScale = try {
                android.provider.Settings.Global.getFloat(
                    getApplication<Application>().contentResolver,
                    android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                    1.0f
                )
            } catch (e: Exception) {
                1.0f
            }

            if (animScale == 0f) {
                // 4.2: Fast 300ms fade when animations are disabled by user system setting
                delay(150L)
                recorderManager.wipeData()
                _uiState.update { it.copy(releaseStage = 2, canUndoRelease = false) }
                delay(150L)
                wipeSentData(offerMindfulness = (category != TriggerCategory.CRISIS))
                return@launch
            }

            // Stage 1: Messenger bubble appears in the conversation area and stays for 2 seconds
            delay(2000L)

            // Stage 2: Permanently wipe audio & dissolve bubble smoothly into the void
            recorderManager.wipeData()
            _uiState.update { it.copy(releaseStage = 2, canUndoRelease = false) }
            delay(700L)

            // Stage 3: Peaceful supportive message manifests
            _uiState.update { it.copy(releaseStage = 3) }
            delay(2400L)

            // Stage 4: Supportive message gently fades away
            _uiState.update { it.copy(releaseStage = 4) }
            delay(500L)

            // Reset back to idle state with all memory permanently cleared
            // and 5.1: Offer optional mindfulness practice
            wipeSentData(offerMindfulness = (category != TriggerCategory.CRISIS))
        }
    }

    /**
     * Allow undoing release of voice message or long text (>80 chars) during Stage 1.
     */
    fun undoRelease() {
        val current = _uiState.value
        if (!current.isReleasing || current.releaseStage != 1 || !current.canUndoRelease) return

        releaseJob?.cancel()
        releaseJob = null
        vibrateDevice(25)

        _uiState.update {
            it.copy(
                text = current.sentText ?: "",
                isReleasing = false,
                releaseStage = 0,
                canUndoRelease = false,
                sentText = null,
                sentHasAudio = false,
                sentDurationSeconds = 0,
                sentTime = "",
                supportMessage = null
            )
        }
    }

    private fun wipeSentData(offerMindfulness: Boolean = false) {
        recorderManager.wipeData()
        _uiState.update {
            it.copy(
                sentText = null,
                sentHasAudio = false,
                sentDurationSeconds = 0,
                sentTime = "",
                releaseStage = 0,
                supportMessage = null,
                isReleasing = false,
                canUndoRelease = false,
                showMindfulnessDialog = offerMindfulness
            )
        }
    }

    /**
     * 4.2: Tapping the screen while isReleasing == true skips the animation
     * and immediately wipes the ephemeral data.
     */
    fun skipReleaseAnimation() {
        if (!_uiState.value.isReleasing) return
        releaseJob?.cancel()
        wipeSentData(offerMindfulness = false)
    }

    fun dismissCrisisDialog() {
        _uiState.update { it.copy(showCrisisDialog = false) }
    }

    fun forceReleaseCrisis() {
        _uiState.update { it.copy(showCrisisDialog = false) }
        val rawText = _uiState.value.text.trim()
        val hasText = rawText.isNotEmpty()
        val hasAudio = recorderManager.hasRecording.value || recorderManager.isRecording.value
        performReleaseSequence(rawText, hasText, hasAudio, TriggerCategory.CRISIS)
    }

    fun dismissMindfulnessDialog() {
        _uiState.update { it.copy(showMindfulnessDialog = false) }
    }

    fun setLanguage(lang: AppLanguage) {
        prefs.edit().putString("key_language", lang.code).apply()
        val oldDefaults = listOf("В пустоту", "Ааламга", "Into the void")
        val newDefault = when (lang) {
            AppLanguage.KYRGYZ -> "Ааламга"
            AppLanguage.RUSSIAN -> "В пустоту"
            AppLanguage.ENGLISH -> "Into the void"
        }
        _uiState.update { current ->
            val updatedRecipient = if (current.recipient in oldDefaults) newDefault else current.recipient
            current.copy(
                currentLanguage = lang,
                recipient = updatedRecipient,
                sentRecipient = updatedRecipient
            )
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("key_theme", mode.name).apply()
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun dismissDisclaimer() {
        prefs.edit().putBoolean("key_has_seen_disclaimer", true).apply()
        _uiState.update { it.copy(showDisclaimer = false) }
    }

    fun openMenu() {
        _uiState.update { it.copy(showMenu = true) }
    }

    fun closeMenu() {
        _uiState.update { it.copy(showMenu = false) }
    }

    fun openInfoDialog(type: InfoDialogType) {
        _uiState.update { it.copy(activeInfoDialog = type) }
    }

    fun closeInfoDialog() {
        _uiState.update { it.copy(activeInfoDialog = null) }
    }

    fun shareApp() {
        val strings = getStrings()
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, strings.shareContent)
            type = "text/plain"
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val shareIntent = Intent.createChooser(sendIntent, strings.shareApp).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        getApplication<Application>().startActivity(shareIntent)
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
        viewModelScope.launch {
            delay(2500)
            if (_uiState.value.toastMessage == msg) {
                _uiState.update { it.copy(toastMessage = null) }
            }
        }
    }

    private fun vibrateDevice(durationMs: Long) {
        try {
            val app = getApplication<Application>()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (e: Exception) {
            // Ignore
        }
    }

    override fun onCleared() {
        super.onCleared()
        recorderManager.wipeData()
    }
}
