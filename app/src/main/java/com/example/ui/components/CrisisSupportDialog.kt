package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.ui.theme.LocalSayItColors

/**
 * Crisis Support Dialog (1.2).
 * Shows when crisis keywords are detected. Does NOT erase user thought until user chooses.
 * Provides immediate dial intents (111, 112) and reach-out option without sending user's private text.
 */
@Composable
fun CrisisSupportDialog(
    language: AppLanguage,
    onForceRelease: () -> Unit,
    onStayAndWrite: () -> Unit
) {
    val context = LocalContext.current
    val customColors = LocalSayItColors.current

    val messageText = when (language) {
        AppLanguage.RUSSIAN -> "То, что ты написал(а), звучит очень тяжело. Ты не обязан(а) справляться с этим один(а). Поговори с кем-то прямо сейчас."
        AppLanguage.KYRGYZ -> "Сен жазган сөздөр абдан оор угулуп жатат. Муну жалгыз көтөрүүгө милдеттүү эмессиң. Азыр бирөө менен сүйлөшүп көр."
        AppLanguage.ENGLISH -> "What you wrote sounds very heavy. You don't have to carry this alone. Please talk to someone right now."
    }

    val call111Label = when (language) {
        AppLanguage.RUSSIAN -> "Позвонить 111 (Психологическая помощь)"
        AppLanguage.KYRGYZ -> "111 номерине чалуу (Психологиялык жардам)"
        AppLanguage.ENGLISH -> "Call 111 (Mental Health Helpline)"
    }

    val call112Label = when (language) {
        AppLanguage.RUSSIAN -> "Позвонить 112 (Экстренные службы)"
        AppLanguage.KYRGYZ -> "112 номерине чалуу (Куткаруу кызматы)"
        AppLanguage.ENGLISH -> "Call 112 (Emergency Services)"
    }

    val reachOutLabel = when (language) {
        AppLanguage.RUSSIAN -> "Написать близкому человеку"
        AppLanguage.KYRGYZ -> "Жакын адамыңа билдирүү жазуу"
        AppLanguage.ENGLISH -> "Message someone you trust"
    }

    val forceReleaseLabel = when (language) {
        AppLanguage.RUSSIAN -> "Всё равно отпустить мысль"
        AppLanguage.KYRGYZ -> "Баары бир ойду коё берүү"
        AppLanguage.ENGLISH -> "Release this thought anyway"
    }

    val stayLabel = when (language) {
        AppLanguage.RUSSIAN -> "Остаться и продолжить писать"
        AppLanguage.KYRGYZ -> "Калып, жазууну улантуу"
        AppLanguage.ENGLISH -> "Stay and keep writing"
    }

    fun dialNumber(number: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$number")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun shareGenericReachOut() {
        try {
            // Empty template without user's private text
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                val defaultMsg = when (language) {
                    AppLanguage.RUSSIAN -> "Привет. Мне сейчас непросто, можем поговорить?"
                    AppLanguage.KYRGYZ -> "Салам. Мага азыр оор болуп турат, сүйлөшө алабызбы?"
                    AppLanguage.ENGLISH -> "Hey, I'm going through a hard time right now. Can we talk?"
                }
                putExtra(Intent.EXTRA_TEXT, defaultMsg)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(Intent.createChooser(intent, reachOutLabel))
        } catch (_: Exception) {}
    }

    Dialog(
        onDismissRequest = onStayAndWrite,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("crisis_support_dialog"),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (customColors.isDark) Color(0xFF131C2E) else Color(0xFFFFFFFF)
            ),
            border = BorderStroke(1.5.dp, Color(0xFFEF4444).copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Warm protective emblem
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFEF4444).copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                        .border(1.5.dp, Color(0xFFEF4444).copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = messageText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = customColors.textPrimary,
                        fontSize = 16.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action 1: Call 111 (Free psychological helpline)
                Button(
                    onClick = { dialNumber("111") },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("crisis_call_111_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = call111Label,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action 2: Call 112 (Emergency services)
                OutlinedButton(
                    onClick = { dialNumber("112") },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, customColors.releaseButtonColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("crisis_call_112_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        tint = customColors.releaseButtonColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = call112Label,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = customColors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action 3: Message someone trusted
                OutlinedButton(
                    onClick = { shareGenericReachOut() },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, customColors.dockBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        tint = customColors.textPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = reachOutLabel,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = customColors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Secondary choice: Stay and continue writing
                TextButton(
                    onClick = onStayAndWrite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stayLabel,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = customColors.releaseButtonColor,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    )
                }

                // Tertiary choice: Force release thought anyway
                TextButton(
                    onClick = onForceRelease,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = forceReleaseLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = customColors.textMuted,
                            fontSize = 12.5.sp
                        )
                    )
                }
            }
        }
    }
}
