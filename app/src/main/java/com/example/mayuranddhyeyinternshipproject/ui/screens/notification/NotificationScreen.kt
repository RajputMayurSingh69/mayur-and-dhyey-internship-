package com.example.mayuranddhyeyinternshipproject.ui.screens.notification

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.MedMateNotification
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.LegacyDataLocalizer
import com.example.mayuranddhyeyinternshipproject.data.repository.LocalAppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.NotificationRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.IconTile
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedMedMateDialog
import com.example.mayuranddhyeyinternshipproject.ui.motion.RadarPulseRings
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldGlassCard
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalAnimationsActive
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val repository = remember { NotificationRepository(context) }
    val notifications by NotificationRepository.notificationsFlow.collectAsState()
    val palette = MedMateColors.current

    var showClearConfirmDialog by remember { mutableStateOf(false) }

    if (showClearConfirmDialog) {
        AnimatedMedMateDialog(onDismissRequest = { showClearConfirmDialog = false }) {
            Text(
                text = tr("Clear All Notifications", "सभी सूचनाएं साफ़ करें"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = tr(
                    "Are you sure you want to clear all medicine reminders and alerts?",
                    "क्या आप वाकई सभी दवाई रिमाइंडर और अलर्ट हटाना चाहते हैं?"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
            ) {
                OutlinedButton(
                    onClick = { showClearConfirmDialog = false },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Text(tr("Cancel", "रद्द करें"), color = palette.textPrimary)
                }
                Button(
                    onClick = {
                        coroutineScope.launch {
                            repository.clearAllNotifications()
                        }
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(tr("Clear All", "सभी हटाएं"), color = Color.White)
                }
            }
        }
    }

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = tr("Notifications & Reminders", "सूचनाएं और रिमाइंडर"),
                    subtitle = tr("Recent medicine alarms and intake alerts", "हाल के दवाई अलार्म और खुराक अलर्ट"),
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack,
                    useLargeTitle = false,
                    showNotificationIcon = false
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // Header Row with Clear Button if not empty
                if (notifications.isNotEmpty()) {
                    val errorTint = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr(
                                "${notifications.size} Notification${if (notifications.size > 1) "s" else ""}",
                                "${notifications.size} ${if (notifications.size == 1) "सूचना" else "सूचनाएं"}"
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )

                        OutlinedButton(
                            onClick = { showClearConfirmDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, errorTint.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = errorTint,
                                containerColor = errorTint.copy(alpha = 0.08f)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = tr("Clear All", "सभी हटाएं"),
                                modifier = Modifier.size(16.dp),
                                tint = errorTint
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tr("Clear All", "सभी हटाएं"),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = errorTint
                            )
                        }
                    }
                }

                if (notifications.isEmpty()) {
                    StaggeredReveal(index = 0, modifier = Modifier.fillMaxSize()) {
                        PulsingEmptyNotificationsView()
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(
                            items = notifications,
                            key = { _, item -> item.id },
                            contentType = { _, _ -> "notification_card" }
                        ) { index, item ->
                            StaggeredReveal(
                                index = index.coerceAtMost(10),
                                modifier = Modifier.animateItem()
                            ) {
                                NotificationItemCard(
                                    notification = item,
                                    onDelete = {
                                        coroutineScope.launch {
                                            repository.deleteNotification(item.id)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItemCard(
    notification: MedMateNotification,
    onDelete: () -> Unit
) {
    val palette = MedMateColors.current
    val currentLang = LocalAppLanguage.current
    val isHindi = currentLang == AppLanguage.HINDI
    val displayNotification = remember(notification, isHindi) {
        LegacyDataLocalizer.localizeNotification(notification, isHindi)
    }
    val formattedTime = remember(notification.timestamp, currentLang) {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.forLanguageTag(currentLang.code))
        sdf.format(Date(notification.timestamp))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 22.dp)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            IconTile(
                icon = Icons.Default.Alarm,
                size = 44.dp,
                cornerRadius = 14.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayNotification.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .bouncyPress(pressedScale = 0.88f, onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = tr("Delete", "हटाएं"),
                            tint = palette.textMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = displayNotification.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                    color = palette.textMuted
                )
            }
        }
    }
}

@Composable
private fun PulsingEmptyNotificationsView() {
    val palette = MedMateColors.current
    val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
    val bellPulseState = if (animate) {
        val inf = rememberInfiniteTransition(label = "emptyBellPulse")
        inf.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600),
                repeatMode = RepeatMode.Reverse
            ),
            label = "emptyBellScale"
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(116.dp),
            contentAlignment = Alignment.Center
        ) {
            RadarPulseRings(
                active = animate,
                color = MedMateTeal,
                durationMs = 2200,
                offsetMs = 1100,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .graphicsLayer {
                        val s = bellPulseState.value
                        scaleX = s
                        scaleY = s
                    }
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.accentSoft, RoundedCornerShape(24.dp))
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsNone,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = tr("No New Notifications", "कोई नई सूचना नहीं"),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold
            ),
            color = palette.textPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = tr(
                "You're all caught up! Medicine reminders will appear here when scheduled times arrive.",
                "सब अपडेट है! निर्धारित समय आने पर दवाई के रिमाइंडर यहां दिखेंगे।"
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}
