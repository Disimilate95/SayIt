package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.model.SayItStrings
import com.example.ui.theme.LocalSayItColors

/**
 * 3-step modern onboarding disclaimer (Stage 3.1):
 * 1. The Idea (Выскажись и отпусти)
 * 2. Privacy (Полная приватность, 0 следов)
 * 3. Scope ("Это не терапия", безопасное пространство)
 */
@Composable
fun DisclaimerDialog(
    strings: SayItStrings,
    currentLanguage: AppLanguage = AppLanguage.RUSSIAN,
    onDismiss: () -> Unit
) {
    val customColors = LocalSayItColors.current
    var step by remember { mutableIntStateOf(0) }

    data class OnboardingStep(
        val icon: ImageVector,
        val accentColor: Color,
        val title: String,
        val description: String
    )

    val steps = when (currentLanguage) {
        AppLanguage.KYRGYZ -> listOf(
            OnboardingStep(
                icon = Icons.Default.AutoAwesome,
                accentColor = customColors.releaseButtonColor,
                title = "Ойлоруңузду бошотуңуз",
                description = "Ичиңиздеги ойду же сезимди жазыңыз же үн менен айтыңыз, анан «Коё берүү» баскычын басыңыз. Мысал ааламга сиңип, эс тутумдан толугу менен өчөт."
            ),
            OnboardingStep(
                icon = Icons.Default.Lock,
                accentColor = Color(0xFF10B981),
                title = "100% купуялуулук",
                description = "Аккаунттар жок, тарых жок, серверлер жок. Баары түзмөктүн оперативдүү эсинде гана болот жана коё берилгенден кийин кайтарылгыс түрдө өчүрүлөт."
            ),
            OnboardingStep(
                icon = Icons.Default.HealthAndSafety,
                accentColor = customColors.accentCoral,
                title = "Бул терапия эмес",
                description = "SayIt медициналык же психотерапиялык жардам болуп саналбайт. Бул жөн гана оор ойлорду убактылуу чыгарып салуучу тынч мейкиндик."
            )
        )
        AppLanguage.ENGLISH -> listOf(
            OnboardingStep(
                icon = Icons.Default.AutoAwesome,
                accentColor = customColors.releaseButtonColor,
                title = "Speak Out and Let Go",
                description = "Write or voice anything you keep inside, then tap \"Release\". Your thought dissolves into peace and vanishes forever."
            ),
            OnboardingStep(
                icon = Icons.Default.Lock,
                accentColor = Color(0xFF10B981),
                title = "Total Ephemeral Privacy",
                description = "No accounts, no history, no servers. Everything stays purely in volatile device memory and is permanently destroyed upon release."
            ),
            OnboardingStep(
                icon = Icons.Default.HealthAndSafety,
                accentColor = customColors.accentCoral,
                title = "This Is Not Therapy",
                description = "SayIt is not medical, psychological, or psychiatric care. It is a calm, self-soothing space to unburden thoughts without judgement."
            )
        )
        AppLanguage.RUSSIAN -> listOf(
            OnboardingStep(
                icon = Icons.Default.AutoAwesome,
                accentColor = customColors.releaseButtonColor,
                title = "Выскажись и отпусти",
                description = "Напиши или надиктуй то, что держишь в себе, и нажми «Отпустить». Мысль растворится, унося напряжение."
            ),
            OnboardingStep(
                icon = Icons.Default.Lock,
                accentColor = Color(0xFF10B981),
                title = "Полная приватность",
                description = "Никаких аккаунтов, облаков, истории и серверов. Всё существует только в оперативной памяти и исчезает без следа."
            ),
            OnboardingStep(
                icon = Icons.Default.HealthAndSafety,
                accentColor = customColors.accentCoral,
                title = "Это не терапия",
                description = "SayIt не заменяет медицинскую, психологическую или психиатрическую помощь. Это спокойное пространство для сиюминутной разгрузки."
            )
        )
    }

    val currentStep = steps[step.coerceIn(0, 2)]

    val nextButtonLabel = when {
        step < 2 -> when (currentLanguage) {
            AppLanguage.KYRGYZ -> "Кийинки"
            AppLanguage.ENGLISH -> "Next"
            AppLanguage.RUSSIAN -> "Далее"
        }
        else -> strings.disclaimerButton
    }

    val skipLabel = when (currentLanguage) {
        AppLanguage.KYRGYZ -> "Өткөрүп жиберүү"
        AppLanguage.ENGLISH -> "Skip"
        AppLanguage.RUSSIAN -> "Пропустить"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (customColors.isDark) Color(0xF2111827) else Color(0xFDF8FAFC)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .border(
                    width = 1.dp,
                    color = customColors.cardBorder,
                    shape = RoundedCornerShape(28.dp)
                )
                .testTag("disclaimer_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Step Indicator Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0..2) {
                        Box(
                            modifier = Modifier
                                .width(if (i == step) 22.dp else 7.dp)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (i == step) currentStep.accentColor else customColors.textMuted.copy(alpha = 0.3f)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "OnboardingContent"
                ) { target ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Icon circle
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(target.accentColor.copy(alpha = 0.22f), Color.Transparent)
                                    )
                                )
                                .border(1.5.dp, target.accentColor.copy(alpha = 0.55f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = target.icon,
                                contentDescription = null,
                                tint = target.accentColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Text(
                            text = target.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = customColors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp
                            ),
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = target.description,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = customColors.textSecondary,
                                fontSize = 14.5.sp,
                                lineHeight = 22.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Primary Next / Finish Button
                Button(
                    onClick = {
                        if (step < 2) {
                            step += 1
                        } else {
                            onDismiss()
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = currentStep.accentColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("disclaimer_confirm_button")
                ) {
                    Text(
                        text = nextButtonLabel,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp
                        )
                    )
                }

                // Skip button on steps 0 and 1
                if (step < 2) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = skipLabel,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = customColors.textMuted,
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
