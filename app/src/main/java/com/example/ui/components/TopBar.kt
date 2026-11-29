package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.SayItStrings
import com.example.ui.theme.LocalSayItColors

/**
 * 6.2: Modern TopBar extracted from SayItScreen.kt
 */
@Composable
fun ModernTopBar(
    strings: SayItStrings,
    currentLanguage: AppLanguage,
    isDarkActive: Boolean,
    onOpenMenu: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val customColors = LocalSayItColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: SayIt Brand Pill
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(22.dp))
                .background(customColors.pillBackground)
                .border(1.dp, customColors.pillBorder, RoundedCornerShape(22.dp))
                .clickable(onClick = onOpenDisclaimer)
                .padding(start = 12.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF38BDF8), Color(0xFF0284C7))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }

            Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = customColors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    letterSpacing = 0.5.sp
                )
            )

            // Privacy indicator dot
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF38BDF8))
            )
        }

        // Right Action Cluster: Language pill + Theme toggle + Menu
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Language selector button
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(customColors.pillBackground)
                    .border(1.dp, customColors.pillBorder, RoundedCornerShape(19.dp))
                    .clickable(onClick = onToggleLanguage)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currentLanguage.badge,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = customColors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                )
            }

            // Theme toggle button
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(customColors.pillBackground)
                    .border(1.dp, customColors.pillBorder, CircleShape)
                    .clickable(onClick = onToggleTheme),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isDarkActive) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = strings.themeLabel,
                    tint = customColors.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // More / Menu button
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(customColors.pillBackground)
                    .border(1.dp, customColors.pillBorder, CircleShape)
                    .clickable(onClick = onOpenMenu),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreHoriz,
                    contentDescription = strings.menuTitle,
                    tint = customColors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * 6.2: Interactive Recipient Row extracted from SayItScreen.kt
 */
@Composable
fun InteractiveRecipientRow(
    recipient: String,
    strings: SayItStrings,
    onClick: () -> Unit
) {
    val customColors = LocalSayItColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(customColors.pillBackground)
                .border(1.dp, customColors.pillBorder, RoundedCornerShape(20.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 7.dp)
                .testTag("recipient_row")
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = customColors.releaseButtonColor,
                modifier = Modifier.size(13.dp)
            )

            Text(
                text = "Кому:",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = customColors.textSecondary,
                    fontSize = 12.5.sp
                )
            )

            Text(
                text = recipient,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = customColors.releaseButtonColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            )

            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = strings.changeRecipient,
                tint = customColors.releaseButtonColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
