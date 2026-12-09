package com.example.mayuranddhyeyinternshipproject.widget

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.mayuranddhyeyinternshipproject.MainActivity
import com.example.mayuranddhyeyinternshipproject.R
import com.example.mayuranddhyeyinternshipproject.data.local.MedMateDatabase
import com.example.mayuranddhyeyinternshipproject.data.local.TodayDose
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val EmeraldWidgetBg = Color(0xFF0D221D)
private val EmeraldWidgetInner = Color(0xFF14322B)
private val EmeraldAccent = Color(0xFF2EE59D)
private val EmeraldOnAccent = Color(0xFF061310)
private val EmeraldTextPrimary = Color(0xFFF2FBF7)
private val EmeraldTextSecondary = Color(0xFFA2C4B8)

private data class WidgetUiSnapshot(
    val isSignedIn: Boolean,
    val nextPendingDose: TodayDose?,
    val formattedTime: String,
    val pendingCount: Int,
    val totalCount: Int
)

class MedMateWidget : GlanceAppWidget() {

    companion object {
        private val SMALL_SIZE = DpSize(120.dp, 120.dp)
        private val MEDIUM_SIZE = DpSize(240.dp, 120.dp)
        val DOSE_ID_PARAM = ActionParameters.Key<String>("dose_id")

        fun selectNextPendingDose(
            pendingDoses: List<TodayDose>,
            nowMillis: Long = System.currentTimeMillis()
        ): TodayDose? {
            if (pendingDoses.isEmpty()) return null
            return pendingDoses
                .filter { it.scheduledTime >= nowMillis }
                .minByOrNull { it.scheduledTime }
                ?: pendingDoses.minByOrNull { it.scheduledTime }
        }
    }

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(SMALL_SIZE, MEDIUM_SIZE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            AppLanguageManager.init(context)
            try {
                if (FirebaseApp.getApps(context).isEmpty()) {
                    FirebaseApp.initializeApp(context)
                }
            } catch (_: Exception) {
            }

            val isSignedIn = try {
                FirebaseAuth.getInstance().currentUser != null ||
                    !SecurityPreferences(context).cachedUserId.isNullOrBlank()
            } catch (_: Exception) {
                false
            }

            if (!isSignedIn) {
                WidgetUiSnapshot(
                    isSignedIn = false,
                    nextPendingDose = null,
                    formattedTime = "",
                    pendingCount = 0,
                    totalCount = 0
                )
            } else {
                val todayKey = WidgetCacheSyncHelper.currentDateKey()
                val dao = MedMateDatabase.getInstance(context).widgetDao()
                val allToday = dao.getTodayDoses(todayKey)
                val pending = allToday.filter { it.status == TodayDose.STATUS_PENDING }
                val nextDose = selectNextPendingDose(pending)
                val formattedTime = nextDose?.let { formatTimeForDisplay(context, it) }.orEmpty()

                WidgetUiSnapshot(
                    isSignedIn = true,
                    nextPendingDose = nextDose,
                    formattedTime = formattedTime,
                    pendingCount = pending.size,
                    totalCount = allToday.size
                )
            }
        }

        provideContent {
            MedMateWidgetContent(snapshot = snapshot)
        }
    }

    private fun formatTimeForDisplay(context: Context, dose: TodayDose): String {
        val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "hh:mm a"
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(dose.scheduledTime))
    }
}

@Composable
private fun MedMateWidgetContent(snapshot: WidgetUiSnapshot) {
    val size = LocalSize.current
    val isMedium = size.width >= 200.dp

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(R.drawable.widget_emerald_bg))
            .cornerRadius(18.dp)
            .padding(if (isMedium) 14.dp else 12.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.Top
    ) {
        // Header Row
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = AppLanguageManager.tr("Today's Medicines", "आज की दवाइयां"),
                style = TextStyle(
                    color = ColorProvider(EmeraldAccent),
                    fontSize = if (isMedium) 14.sp else 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            if (isMedium && snapshot.isSignedIn && snapshot.pendingCount > 0) {
                Box(
                    modifier = GlanceModifier
                        .background(ImageProvider(R.drawable.widget_card_inner_bg))
                        .cornerRadius(10.dp)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppLanguageManager.tr("${snapshot.pendingCount} pending", "${snapshot.pendingCount} बाकी"),
                        style = TextStyle(
                            color = ColorProvider(EmeraldTextSecondary),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = GlanceModifier.height(if (isMedium) 10.dp else 8.dp))

        when {
            !snapshot.isSignedIn -> {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ImageProvider(R.drawable.widget_card_inner_bg))
                        .cornerRadius(12.dp)
                        .padding(10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = AppLanguageManager.tr(
                            "Sign in to MedMate to view today's doses",
                            "आज की खुराक देखने के लिए MedMate में साइन इन करें"
                        ),
                        style = TextStyle(
                            color = ColorProvider(EmeraldTextSecondary),
                            fontSize = 12.sp
                        ),
                        maxLines = 3
                    )
                }
            }

            snapshot.nextPendingDose == null -> {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ImageProvider(R.drawable.widget_card_inner_bg))
                        .cornerRadius(12.dp)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = AppLanguageManager.tr("All doses taken today", "आज की सभी खुराकें ली जा चुकी हैं"),
                        style = TextStyle(
                            color = ColorProvider(EmeraldTextPrimary),
                            fontSize = if (isMedium) 14.sp else 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 3
                    )
                }
            }

            isMedium -> {
                Row(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ImageProvider(R.drawable.widget_card_inner_bg))
                        .cornerRadius(12.dp)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = snapshot.nextPendingDose.medicineName,
                            style = TextStyle(
                                color = ColorProvider(EmeraldTextPrimary),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 2
                        )
                        Spacer(modifier = GlanceModifier.height(3.dp))
                        Text(
                            text = snapshot.formattedTime,
                            style = TextStyle(
                                color = ColorProvider(EmeraldTextSecondary),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = GlanceModifier.width(10.dp))
                    TakenPillButton(doseId = snapshot.nextPendingDose.id, isCompact = false)
                }
            }

            else -> {
                // Small 2x2 layout
                Column(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = snapshot.nextPendingDose.medicineName,
                        style = TextStyle(
                            color = ColorProvider(EmeraldTextPrimary),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 2
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = snapshot.formattedTime,
                        style = TextStyle(
                            color = ColorProvider(EmeraldTextSecondary),
                            fontSize = 11.sp
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    TakenPillButton(doseId = snapshot.nextPendingDose.id, isCompact = true)
                }
            }
        }
    }
}

@Composable
private fun TakenPillButton(
    doseId: String,
    isCompact: Boolean
) {
    Box(
        modifier = GlanceModifier
            .then(
                if (isCompact) GlanceModifier.fillMaxWidth() else GlanceModifier
            )
            .background(ImageProvider(R.drawable.widget_taken_btn_bg))
            .cornerRadius(12.dp)
            .clickable(
                actionRunCallback<TakenDoseActionCallback>(
                    actionParametersOf(MedMateWidget.DOSE_ID_PARAM to doseId)
                )
            )
            .padding(
                horizontal = if (isCompact) 10.dp else 16.dp,
                vertical = if (isCompact) 8.dp else 10.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = AppLanguageManager.tr("Taken", "ली गई"),
            style = TextStyle(
                color = ColorProvider(EmeraldOnAccent),
                fontSize = if (isCompact) 13.sp else 14.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}

/**
 * Glance ActionCallback executed when user taps "Taken" in the widget:
 * 1. Updates TodayDose status to TAKEN in Room (off main thread).
 * 2. Inserts a PendingSync row atomically.
 * 3. Calls updateAll on MedMateWidget for instant UI refresh.
 * 4. Enqueues WorkManager sync job (never calls Firestore directly).
 */
class TakenDoseActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val doseId = parameters[MedMateWidget.DOSE_ID_PARAM] ?: return
        val appContext = context.applicationContext

        val updated = withContext(Dispatchers.IO) {
            MedMateDatabase.getInstance(appContext).markDoseTakenOffline(doseId)
        }

        try {
            MedMateWidget().updateAll(appContext)
        } catch (_: Exception) {
        }

        if (updated) {
            WidgetSyncScheduler.enqueueSync(appContext)
        }
    }
}
