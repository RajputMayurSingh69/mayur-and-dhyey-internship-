package com.example.mayuranddhyeyinternshipproject.ui.screens.notification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.MedMateNotification
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.LegacyDataLocalizer
import com.example.mayuranddhyeyinternshipproject.data.repository.LocalAppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.NotificationRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.ui.components.AppDialog
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmptyStateView
import com.example.mayuranddhyeyinternshipproject.ui.components.IconTile
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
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
        AppDialog(onDismissRequest = { showClearConfirmDialog = false }) {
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
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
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
                                "${notifications.size} सूचनाएं"
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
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
                    EmptyStateView(
                        icon = Icons.Default.NotificationsNone,
                        title = tr("No New Notifications", "कोई नई सूचना नहीं"),
                        description = tr(
                            "You're all caught up! Medicine reminders will appear here when scheduled times arrive.",
                            "सब अपडेट है! निर्धारित समय आने पर दवाई के रिमाइंडर यहां दिखेंगे।"
                        )
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(notifications, key = { it.id }, contentType = { "notification_card" }) { item ->
                            androidx.compose.foundation.layout.Box(modifier = Modifier.animateItem()) {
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

    EmeraldCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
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

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = tr("Delete", "हटाएं"),
                            tint = palette.textMuted,
                            modifier = Modifier.size(18.dp)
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
