package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.ui.theme.LocalSayItColors
import kotlinx.coroutines.delay

enum class MindfulnessMode {
    CHOOSE,
    BREATHE,
    GROUNDING
}

@Composable
fun MindfulnessDialog(
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val customColors = LocalSayItColors.current
    var currentMode by remember { mutableStateOf(MindfulnessMode.CHOOSE) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (customColors.isDark) Color(0xF2111827) else Color(0xFDF8FAFC)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .border(1.dp, customColors.cardBorder, RoundedCornerShape(28.dp))
                .testTag("mindfulness_dialog")
        ) {
            AnimatedContent(targetState = currentMode, label = "MindfulnessContent") { mode ->
                when (mode) {
                    MindfulnessMode.CHOOSE -> {
                        MindfulnessChoiceView(
                            language = language,
                            onChooseBreathe = { currentMode = MindfulnessMode.BREATHE },
                            onChooseGrounding = { currentMode = MindfulnessMode.GROUNDING },
                            onDismiss = onDismiss
                        )
                    }
                    MindfulnessMode.BREATHE -> {
                        BreathingPracticeView(
                            language = language,
                            onBack = { currentMode = MindfulnessMode.CHOOSE },
                            onFinished = onDismiss
                        )
                    }
                    MindfulnessMode.GROUNDING -> {
                        GroundingPracticeView(
                            language = language,
                            onBack = { currentMode = MindfulnessMode.CHOOSE },
                            onFinished = onDismiss
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MindfulnessChoiceView(
    language: AppLanguage,
    onChooseBreathe: () -> Unit,
    onChooseGrounding: () -> Unit,
    onDismiss: () -> Unit
) {
    val customColors = LocalSayItColors.current

    val title = when (language) {
        AppLanguage.KYRGYZ -> "Дем алуу жана тынчтык"
        AppLanguage.RUSSIAN -> "Дыхание и спокойствие"
        AppLanguage.ENGLISH -> "Breathing & Calm"
    }

    val subtitle = when (language) {
        AppLanguage.KYRGYZ -> "Тынчтануу жана эс алуу үчүн кыска көнүгүүнү тандаңыз"
        AppLanguage.RUSSIAN -> "Выбери короткую практику, чтобы перевести дух и снизить напряжение"
        AppLanguage.ENGLISH -> "Choose a short practice to catch your breath and ease tension"
    }

    val breatheTitle = when (language) {
        AppLanguage.KYRGYZ -> "1 мүнөт дем алуу"
        AppLanguage.RUSSIAN -> "Подышать 1 минуту"
        AppLanguage.ENGLISH -> "Breathe for 1 minute"
    }

    val breatheDesc = when (language) {
        AppLanguage.KYRGYZ -> "Тынчтандыруучу 4-6 дем алуу ыргагы"
        AppLanguage.RUSSIAN -> "Успокаивающий ритм дыхания 4-6"
        AppLanguage.ENGLISH -> "Calming 4-6 breathing rhythm"
    }

    val groundingTitle = when (language) {
        AppLanguage.KYRGYZ -> "5-4-3-2-1 Жердешүү"
        AppLanguage.RUSSIAN -> "Заземление 5-4-3-2-1"
        AppLanguage.ENGLISH -> "Grounding 5-4-3-2-1"
    }

    val groundingDesc = when (language) {
        AppLanguage.KYRGYZ -> "Азыркы учурга кайткан көнүгүү"
        AppLanguage.RUSSIAN -> "Возвращение в настоящий момент"
        AppLanguage.ENGLISH -> "Return to the present moment"
    }

    val closeText = when (language) {
        AppLanguage.KYRGYZ -> "Жабуу"
        AppLanguage.RUSSIAN -> "Закрыть"
        AppLanguage.ENGLISH -> "Close"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = customColors.textPrimary,
                    fontSize = 18.sp
                )
            )

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = closeText,
                    tint = customColors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = customColors.textSecondary,
                fontSize = 13.5.sp,
                lineHeight = 20.sp
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Practice Card 1: Breathe 1 min
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = customColors.pillBackground
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, customColors.pillBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onChooseBreathe)
                .testTag("practice_breathe_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(customColors.releaseButtonColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Air,
                        contentDescription = null,
                        tint = customColors.releaseButtonColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = breatheTitle,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = customColors.textPrimary,
                            fontSize = 14.5.sp
                        )
                    )
                    Text(
                        text = breatheDesc,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = customColors.textMuted,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }

        // Practice Card 2: Grounding 5-4-3-2-1
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = customColors.pillBackground
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, customColors.pillBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onChooseGrounding)
                .testTag("practice_grounding_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(customColors.releaseButtonColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Spa,
                        contentDescription = null,
                        tint = customColors.releaseButtonColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = groundingTitle,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = customColors.textPrimary,
                            fontSize = 14.5.sp
                        )
                    )
                    Text(
                        text = groundingDesc,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = customColors.textMuted,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = customColors.textSecondary
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, customColors.pillBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("mindfulness_not_now_button")
        ) {
            Text(
                text = closeText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            )
        }
    }
}

/**
 * 1-minute 4-6 breathing practice with pulsating circle
 */
@Composable
private fun BreathingPracticeView(
    language: AppLanguage,
    onBack: () -> Unit,
    onFinished: () -> Unit
) {
    val customColors = LocalSayItColors.current
    var secondsLeft by remember { mutableIntStateOf(60) }
    var phase by remember { mutableStateOf("inhale") } // "inhale" (4s) or "exhale" (6s)

    val scaleAnim = remember { Animatable(0.75f) }

    val inhaleLabel = when (language) {
        AppLanguage.KYRGYZ -> "Дем алыңыз..."
        AppLanguage.RUSSIAN -> "Вдох..."
        AppLanguage.ENGLISH -> "Inhale..."
    }

    val exhaleLabel = when (language) {
        AppLanguage.KYRGYZ -> "Дем чыгарыңыз..."
        AppLanguage.RUSSIAN -> "Выдох..."
        AppLanguage.ENGLISH -> "Exhale..."
    }

    val finishText = when (language) {
        AppLanguage.KYRGYZ -> "Бүттү"
        AppLanguage.RUSSIAN -> "Закончить"
        AppLanguage.ENGLISH -> "Done"
    }

    val backLabel = when (language) {
        AppLanguage.KYRGYZ -> "Артка"
        AppLanguage.RUSSIAN -> "Назад"
        AppLanguage.ENGLISH -> "Back"
    }

    val secondsUnit = when (language) {
        AppLanguage.KYRGYZ -> "сек"
        AppLanguage.RUSSIAN -> "сек"
        AppLanguage.ENGLISH -> "s"
    }

    // Timer countdown 60 seconds
    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
        onFinished()
    }

    // Breathing rhythm: 4s inhale, 6s exhale
    LaunchedEffect(Unit) {
        while (true) {
            phase = "inhale"
            scaleAnim.animateTo(
                targetValue = 1.25f,
                animationSpec = tween(durationMillis = 4000, easing = FastOutSlowInEasing)
            )
            phase = "exhale"
            scaleAnim.animateTo(
                targetValue = 0.75f,
                animationSpec = tween(durationMillis = 6000, easing = FastOutSlowInEasing)
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = backLabel,
                    tint = customColors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = when (language) {
                    AppLanguage.KYRGYZ -> "Тынч дем алуу"
                    AppLanguage.RUSSIAN -> "Дыхание 4-6"
                    AppLanguage.ENGLISH -> "Calm Breathing"
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = customColors.textPrimary,
                    fontSize = 17.sp
                )
            )

            IconButton(
                onClick = onFinished,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = finishText,
                    tint = customColors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Pulsing Circle Visual
        Box(
            modifier = Modifier
                .size(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .scale(scaleAnim.value)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                customColors.releaseButtonColor.copy(alpha = 0.35f),
                                customColors.releaseButtonColor.copy(alpha = 0.08f)
                            )
                        )
                    )
                    .border(
                        1.5.dp,
                        customColors.releaseButtonColor.copy(alpha = 0.6f),
                        CircleShape
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (phase == "inhale") inhaleLabel else exhaleLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = customColors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "$secondsLeft $secondsUnit",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = customColors.textMuted,
                        fontSize = 12.sp
                    )
                )
            }
        }

        Button(
            onClick = onFinished,
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = customColors.releaseButtonColor,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = finishText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp
                )
            )
        }
    }
}

/**
 * 5-4-3-2-1 Grounding Practice View
 */
@Composable
private fun GroundingPracticeView(
    language: AppLanguage,
    onBack: () -> Unit,
    onFinished: () -> Unit
) {
    val customColors = LocalSayItColors.current
    var currentStep by remember { mutableIntStateOf(5) } // 5, 4, 3, 2, 1

    val steps = listOf(
        Triple(
            5,
            when (language) {
                AppLanguage.KYRGYZ -> "5 нерсени көз менен көрүңүз"
                AppLanguage.RUSSIAN -> "5 предметов вокруг, которые ты видишь"
                AppLanguage.ENGLISH -> "5 things you can see around you"
            },
            "👀"
        ),
        Triple(
            4,
            when (language) {
                AppLanguage.KYRGYZ -> "4 нерсени кармап көрүңүз"
                AppLanguage.RUSSIAN -> "4 вещи, которые ты можешь потрогать"
                AppLanguage.ENGLISH -> "4 things you can touch or feel"
            },
            "✋"
        ),
        Triple(
            3,
            when (language) {
                AppLanguage.KYRGYZ -> "3 үндү угуп байкаңыз"
                AppLanguage.RUSSIAN -> "3 звука, которые ты слышишь вокруг"
                AppLanguage.ENGLISH -> "3 sounds you can hear right now"
            },
            "👂"
        ),
        Triple(
            2,
            when (language) {
                AppLanguage.KYRGYZ -> "2 жытты сезип көрүңүз"
                AppLanguage.RUSSIAN -> "2 запаха, которые ты чувствуешь"
                AppLanguage.ENGLISH -> "2 scents you can smell"
            },
            "👃"
        ),
        Triple(
            1,
            when (language) {
                AppLanguage.KYRGYZ -> "1 жакшы ой же даам"
                AppLanguage.RUSSIAN -> "1 вещь, за которую ты благодарен(на)"
                AppLanguage.ENGLISH -> "1 thing you are grateful for"
            },
            "❤️"
        )
    )

    val currentData = steps.firstOrNull { it.first == currentStep } ?: steps.first()

    val nextText = when (language) {
        AppLanguage.KYRGYZ -> if (currentStep > 1) "Кийинки" else "Бүттү"
        AppLanguage.RUSSIAN -> if (currentStep > 1) "Далее" else "Готово"
        AppLanguage.ENGLISH -> if (currentStep > 1) "Next" else "Done"
    }

    val backLabel = when (language) {
        AppLanguage.KYRGYZ -> "Артка"
        AppLanguage.RUSSIAN -> "Назад"
        AppLanguage.ENGLISH -> "Back"
    }

    val closeLabel = when (language) {
        AppLanguage.KYRGYZ -> "Жабуу"
        AppLanguage.RUSSIAN -> "Закрыть"
        AppLanguage.ENGLISH -> "Close"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = backLabel,
                    tint = customColors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = when (language) {
                    AppLanguage.KYRGYZ -> "Жердешүү 5-4-3-2-1"
                    AppLanguage.RUSSIAN -> "Заземление 5-4-3-2-1"
                    AppLanguage.ENGLISH -> "5-4-3-2-1 Grounding"
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = customColors.textPrimary,
                    fontSize = 17.sp
                )
            )

            IconButton(
                onClick = onFinished,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = closeLabel,
                    tint = customColors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Large Emoji & Number
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(customColors.pillBackground)
                .border(1.5.dp, customColors.releaseButtonColor.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = currentData.third, fontSize = 32.sp)
                Text(
                    text = "${currentData.first}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = customColors.releaseButtonColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                )
            }
        }

        Text(
            text = currentData.second,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = customColors.textPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 15.5.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onFinished,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = customColors.textSecondary
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, customColors.pillBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(
                    text = closeLabel,
                    fontSize = 13.5.sp
                )
            }

            Button(
                onClick = {
                    if (currentStep > 1) {
                        currentStep--
                    } else {
                        onFinished()
                    }
                },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = customColors.releaseButtonColor,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(
                    text = nextText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
