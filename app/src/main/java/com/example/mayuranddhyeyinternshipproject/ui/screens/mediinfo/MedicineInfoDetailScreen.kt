package com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.example.mayuranddhyeyinternshipproject.R
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugInfoErrorType
import com.example.mayuranddhyeyinternshipproject.data.repository.LocalAppLanguage
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.medMateSharedBounds
import com.example.mayuranddhyeyinternshipproject.ui.components.floatingMotion
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedMedMateDialog
import com.example.mayuranddhyeyinternshipproject.ui.motion.SmoothAccordionCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldGlassCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.rememberEmeraldTapGlow
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError

private data class FullTextDialogData(
    val title: String,
    val body: String
)

@Composable
fun MedicineInfoDetailScreen(
    medicineId: String,
    onNavigateBack: () -> Unit,
    viewModel: MedicineInfoDetailViewModel = viewModel()
) {
    val palette = MedMateColors.current
    val context = LocalContext.current
    val isHindi = LocalAppLanguage.current == AppLanguage.HINDI
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val videoOpenErrorText = stringResource(R.string.medicine_detail_video_open_error)
    var fullTextDialog by remember { mutableStateOf<FullTextDialogData?>(null) }

    LaunchedEffect(medicineId, isHindi) {
        viewModel.load(medicineId = medicineId, context = context)
    }

    fullTextDialog?.let { dialogData ->
        AnimatedMedMateDialog(
            onDismissRequest = { fullTextDialog = null }
        ) {
            Text(
                text = dialogData.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = dialogData.body,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    ),
                    color = palette.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { fullTextDialog = null }) {
                    Text(
                        text = stringResource(R.string.medicine_detail_close),
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                }
            }
        }
    }

    EmeraldScreenBackground {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                MedMateTopAppBar(
                    title = uiState.detail?.brandName
                        ?: stringResource(R.string.medicine_info_detail_title),
                    subtitle = stringResource(R.string.medi_info_section_name),
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            val errorType = uiState.errorType
            val detail = uiState.detail
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EmeraldCard(
                            modifier = Modifier.fillMaxWidth(),
                            elevated = false,
                            contentPadding = PaddingValues(24.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    color = palette.accent,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = stringResource(R.string.medicine_detail_loading),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }

                errorType != null -> {
                    val errorText = when (errorType) {
                        DrugInfoErrorType.NO_INTERNET ->
                            stringResource(R.string.dawai_jaankari_error_no_internet)
                        DrugInfoErrorType.RATE_LIMIT ->
                            stringResource(R.string.dawai_jaankari_error_rate_limit)
                        DrugInfoErrorType.SERVER_ERROR ->
                            stringResource(R.string.dawai_jaankari_error_server)
                    }
                    val errorTint = if (palette.isDark) Color(0xFFFCA5A5) else StatusError

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(20.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        EmeraldCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = StatusError.copy(alpha = if (palette.isDark) 0.16f else 0.08f),
                            borderColor = StatusError.copy(alpha = 0.35f),
                            showGlow = false,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = errorTint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = errorText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = errorTint,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        viewModel.load(
                                            medicineId = medicineId,
                                            context = context,
                                            forceReload = true
                                        )
                                    }
                                ) {
                                    Text(
                                        text = stringResource(R.string.dawai_jaankari_retry),
                                        fontWeight = FontWeight.Bold,
                                        color = palette.accent
                                    )
                                }
                            }
                        }
                    }
                }

                uiState.notFound || detail == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(20.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        EmeraldCard(
                            modifier = Modifier.fillMaxWidth(),
                            elevated = false,
                            contentPadding = PaddingValues(20.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.medicine_detail_not_found),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                else -> {
                    val usesTitle = stringResource(R.string.medicine_detail_section_uses)
                    val howToTakeTitle = stringResource(R.string.medicine_detail_section_how_to_take)
                    val missingLabelText = stringResource(R.string.medicine_detail_label_not_available)

                    val rawUsesText = detail.indicationsText.ifBlank { missingLabelText }
                    val formattedDosageFull = remember(detail.dosageText, missingLabelText) {
                        MediInfoTextFormatter.formatDosageAsBullets(detail.dosageText)
                            .ifBlank { missingLabelText }
                    }
                    val (usesPreview, usesHasMore) = remember(rawUsesText) {
                        MediInfoTextFormatter.preview500(rawUsesText)
                    }
                    val (dosagePreview, dosageHasMore) = remember(formattedDosageFull) {
                        MediInfoTextFormatter.preview500(formattedDosageFull)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Top Medicine Photo + Name / Generic / Form Card
                        StaggeredReveal(index = 0) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 22.dp)
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val photoShape = RoundedCornerShape(24.dp)
                                Box(
                                    modifier = Modifier
                                        .size(150.dp)
                                        .floatingMotion(amplitudeDp = 8.dp, durationMs = 3800)
                                        .medMateSharedBounds(key = "drug-shot-$medicineId")
                                        .clip(photoShape)
                                        .background(palette.inputBackground, photoShape)
                                        .border(1.dp, palette.cardBorder, photoShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Crossfade(
                                        targetState = uiState.localBitmap,
                                        animationSpec = tween(220),
                                        label = "heroPhoto"
                                    ) { bitmap ->
                                        if (bitmap != null) {
                                            Image(
                                                bitmap = bitmap.asImageBitmap(),
                                                contentDescription = stringResource(
                                                    R.string.medicine_detail_photo_desc,
                                                    detail.brandName
                                                ),
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(8.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                            )
                                        } else {
                                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Medication,
                                                    contentDescription = detail.brandName,
                                                    tint = palette.accent,
                                                    modifier = Modifier.size(60.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = detail.brandName,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.textPrimary
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = stringResource(
                                        R.string.dawai_jaankari_generic_prefix,
                                        detail.genericName
                                    ),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = palette.textSecondary
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                DetailBadgesRow(
                                    formText = stringResource(
                                        R.string.medicine_detail_form_prefix,
                                        detail.dosageForm
                                    ),
                                    categoryText = uiState.verifiedGuide?.localizedCategory(isHindi)
                                )

                                val commonBrands = uiState.verifiedGuide?.localizedCommonBrands(isHindi).orEmpty()
                                if (commonBrands.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = stringResource(
                                            R.string.medicine_detail_brands_prefix,
                                            commonBrands
                                        ),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }

                        val guide = uiState.verifiedGuide
                        if (guide != null) {
                            val guideUsesText = guide.localizedUses(isHindi)
                            if (guideUsesText.isNotBlank()) {
                                val (guideUsesPreview, guideUsesHasMore) = remember(guideUsesText) {
                                    MediInfoTextFormatter.preview500(guideUsesText)
                                }
                                LabelSectionCard(
                                    title = usesTitle,
                                    previewText = guideUsesPreview,
                                    showReadFull = guideUsesHasMore,
                                    onReadFullClick = {
                                        fullTextDialog = FullTextDialogData(
                                            title = usesTitle,
                                            body = guideUsesText
                                        )
                                    }
                                )
                            }

                            // Verified Safe-Use & Overdose Risk Card (NHS / MedlinePlus / Mayo Clinic / FDA)
                            VerifiedGuideCard(
                                guide = guide,
                                isHindi = isHindi
                            )

                            // Verified Safe-Use YouTube Videos Card (placed high for quick visual access)
                            if (uiState.videos.isNotEmpty()) {
                                SafeUseVideosCard(
                                    videos = uiState.videos,
                                    isHindi = isHindi,
                                    onVideoClick = { video ->
                                        val opened = openYouTubeVideo(context, video.youtubeId)
                                        if (!opened) {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(videoOpenErrorText)
                                            }
                                        }
                                    }
                                )
                                Text(
                                    text = stringResource(R.string.medicine_detail_video_note),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    ),
                                    color = palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }

                            val guideWarnings = guide.localizedWarnings(isHindi)
                            if (guideWarnings.isNotBlank()) {
                                ExpandableSafetySectionCard(
                                    title = stringResource(R.string.medicine_detail_section_warnings),
                                    fullText = guideWarnings
                                )
                            }

                            val guideWhenDoctor = guide.localizedWhenDoctor(isHindi)
                            if (guideWhenDoctor.isNotBlank()) {
                                ExpandableSafetySectionCard(
                                    title = stringResource(R.string.medicine_detail_section_when_doctor),
                                    fullText = guideWhenDoctor
                                )
                            }
                        } else {
                            // Uncurated openFDA label fallback
                            if (isHindi) {
                                EmeraldCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = palette.refillWarningBg,
                                    borderColor = palette.refillWarningText.copy(alpha = 0.30f),
                                    showGlow = false,
                                    cornerRadius = 16.dp,
                                    contentPadding = PaddingValues(12.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.medicine_detail_fda_english_notice),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp
                                        ),
                                        color = palette.textPrimary
                                    )
                                }
                            }

                            // Verified Safe-Use YouTube Videos Card if matched locally
                            if (uiState.videos.isNotEmpty()) {
                                SafeUseVideosCard(
                                    videos = uiState.videos,
                                    isHindi = isHindi,
                                    onVideoClick = { video ->
                                        val opened = openYouTubeVideo(context, video.youtubeId)
                                        if (!opened) {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(videoOpenErrorText)
                                            }
                                        }
                                    }
                                )
                                Text(
                                    text = stringResource(R.string.medicine_detail_video_note),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    ),
                                    color = palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }

                        // Official openFDA Label Details (shown for uncurated FDA medicines, or English-only extra label sections)
                        if (guide == null && !detail.id.startsWith(VerifiedMedicineGuideResolver.GUIDE_ID_PREFIX)) {
                            if (detail.indicationsText.isNotBlank()) {
                                LabelSectionCard(
                                    title = usesTitle,
                                    previewText = usesPreview,
                                    showReadFull = usesHasMore,
                                    onReadFullClick = {
                                        fullTextDialog = FullTextDialogData(
                                            title = usesTitle,
                                            body = rawUsesText
                                        )
                                    }
                                )
                            }

                            if (detail.dosageText.isNotBlank()) {
                                LabelSectionCard(
                                    title = howToTakeTitle,
                                    previewText = dosagePreview,
                                    showReadFull = dosageHasMore,
                                    onReadFullClick = {
                                        fullTextDialog = FullTextDialogData(
                                            title = howToTakeTitle,
                                            body = formattedDosageFull
                                        )
                                    }
                                )
                            }

                            if (detail.adverseReactionsText.isNotBlank()) {
                                ExpandableSafetySectionCard(
                                    title = stringResource(R.string.medicine_detail_section_side_effects),
                                    fullText = detail.adverseReactionsText
                                )
                            }

                            if (detail.warningsText.isNotBlank()) {
                                ExpandableSafetySectionCard(
                                    title = stringResource(R.string.medicine_detail_section_warnings),
                                    fullText = detail.warningsText
                                )
                            }

                            if (detail.overdosageText.isNotBlank()) {
                                ExpandableSafetySectionCard(
                                    title = stringResource(R.string.medicine_detail_section_overdosage),
                                    fullText = detail.overdosageText
                                )
                            }

                            if (detail.doNotUseText.isNotBlank()) {
                                ExpandableSafetySectionCard(
                                    title = stringResource(R.string.medicine_detail_section_do_not_use),
                                    fullText = detail.doNotUseText
                                )
                            }

                            val whenDoctorText = detail.whenToSeeDoctorText.ifBlank {
                                stringResource(R.string.medicine_detail_when_doctor_missing)
                            }
                            ExpandableSafetySectionCard(
                                title = stringResource(R.string.medicine_detail_section_when_doctor),
                                fullText = whenDoctorText
                            )
                        }

                        // Safe use tips card
                        SafeUseTipsCard()

                        // Bottom Permanent English Disclaimer
                        EmeraldCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = palette.refillWarningBg,
                            borderColor = palette.refillWarningText.copy(alpha = 0.35f),
                            showGlow = false,
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                EmeraldIconBox(
                                    size = 34.dp,
                                    cornerRadius = 10.dp,
                                    containerColor = palette.card,
                                    borderColor = palette.refillWarningText.copy(alpha = 0.30f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = palette.refillWarningText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.dawai_jaankari_disclaimer_en),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 16.sp
                                    ),
                                    color = palette.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LabelSectionCard(
    title: String,
    previewText: String,
    showReadFull: Boolean,
    onReadFullClick: () -> Unit
) {
    val palette = MedMateColors.current
    var isExpanded by rememberSaveable(title) { mutableStateOf(true) }

    SmoothAccordionCard(
        title = title,
        subtitle = if (isExpanded) "" else previewText.lineSequence().firstOrNull().orEmpty(),
        expanded = isExpanded,
        onToggle = { isExpanded = !isExpanded },
        icon = Icons.Default.Info
    ) {
        Text(
            text = previewText,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                lineHeight = 23.sp
            ),
            color = palette.textPrimary
        )
        if (showReadFull) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onReadFullClick,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = stringResource(R.string.medicine_detail_read_full),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = palette.accent
                )
            }
        }
    }
}

@Composable
private fun ExpandableSafetySectionCard(
    title: String,
    fullText: String
) {
    val palette = MedMateColors.current
    var isCardExpanded by rememberSaveable(title) { mutableStateOf(true) }
    var isFullTextExpanded by rememberSaveable(title) { mutableStateOf(false) }

    val (previewText, hasMore) = remember(fullText) {
        MediInfoTextFormatter.previewChars(
            fullText,
            MediInfoTextFormatter.EXPANDABLE_SECTION_PREVIEW_CHARS
        )
    }

    SmoothAccordionCard(
        title = title,
        subtitle = if (isCardExpanded) "" else previewText.lineSequence().firstOrNull().orEmpty(),
        expanded = isCardExpanded,
        onToggle = { isCardExpanded = !isCardExpanded },
        icon = Icons.Default.Warning
    ) {
        Text(
            text = if (isFullTextExpanded) fullText else previewText,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.sp,
                lineHeight = 22.sp
            ),
            color = palette.textPrimary
        )
        if (hasMore) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = { isFullTextExpanded = !isFullTextExpanded },
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = stringResource(
                        if (isFullTextExpanded) {
                            R.string.medicine_detail_show_less_toggle
                        } else {
                            R.string.medicine_detail_read_more_toggle
                        }
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = palette.accent
                )
            }
        }
    }
}

@Composable
private fun SafeUseTipsCard() {
    val palette = MedMateColors.current
    var isExpanded by rememberSaveable { mutableStateOf(true) }
    val tips = listOf(
        stringResource(R.string.medicine_detail_safe_tip_1),
        stringResource(R.string.medicine_detail_safe_tip_2),
        stringResource(R.string.medicine_detail_safe_tip_3),
        stringResource(R.string.medicine_detail_safe_tip_4)
    )

    SmoothAccordionCard(
        title = stringResource(R.string.medicine_detail_safe_use_title),
        subtitle = if (isExpanded) "" else tips.firstOrNull().orEmpty(),
        expanded = isExpanded,
        onToggle = { isExpanded = !isExpanded },
        icon = Icons.Default.Shield
    ) {
        tips.forEach { tip ->
            Text(
                text = "• $tip",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                ),
                color = palette.textPrimary,
                modifier = Modifier.padding(vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun SafeUseVideosCard(
    videos: List<MedicineVideoItem>,
    isHindi: Boolean,
    onVideoClick: (MedicineVideoItem) -> Unit
) {
    val palette = MedMateColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 20.dp)
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.medicine_detail_videos_title),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold
            ),
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))
        videos.forEachIndexed { index, video ->
            val vidInteraction = remember { MutableInteractionSource() }
            val vidPressed by vidInteraction.collectIsPressedAsState()
            val slideXState = androidx.compose.animation.core.animateDpAsState(
                targetValue = if (vidPressed) 4.dp else 0.dp,
                animationSpec = tween(durationMillis = 180),
                label = "vidSlide_$index"
            )
            val pressScaleState = androidx.compose.animation.core.animateFloatAsState(
                targetValue = if (vidPressed) 0.97f else 1f,
                animationSpec = androidx.compose.animation.core.spring(
                    dampingRatio = 0.7f,
                    stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                ),
                label = "vidScale_$index"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationX = slideXState.value.toPx()
                        val s = pressScaleState.value
                        scaleX = s
                        scaleY = s
                    }
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.inputBackground)
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(14.dp))
                    .clickable(
                        interactionSource = vidInteraction,
                        indication = rememberEmeraldTapGlow(onPrimary = false),
                        onClick = { onVideoClick(video) }
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFDC2626)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.medicine_detail_video_play_desc),
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.localizedTitle(isHindi),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 20.sp
                        ),
                        color = palette.textPrimary
                    )
                    if (video.channel.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = video.channel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = palette.accent
                        )
                    }
                }
            }
            if (index < videos.lastIndex) {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailBadgesRow(
    formText: String,
    categoryText: String?
) {
    val palette = MedMateColors.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        EmeraldStatusBadge(
            text = formText,
            containerColor = palette.accentSoft,
            contentColor = palette.accent,
            borderColor = palette.cardBorder
        )
        if (!categoryText.isNullOrBlank()) {
            EmeraldStatusBadge(
                text = categoryText,
                containerColor = palette.takenBadgeBg,
                contentColor = palette.takenBadgeText,
                borderColor = palette.cardBorder
            )
        }
    }
}

@Composable
private fun VerifiedGuideCard(
    guide: VerifiedMedicineGuide,
    isHindi: Boolean
) {
    val palette = MedMateColors.current
    val errorText = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
    val errorBg = StatusError.copy(alpha = if (palette.isDark) 0.16f else 0.08f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 20.dp)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmeraldIconBox(
                size = 34.dp,
                cornerRadius = 10.dp,
                containerColor = palette.accentSoft,
                borderColor = palette.cardBorder
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.medicine_detail_section_verified_guide),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 1. Proper Way to Use
        Text(
            text = stringResource(R.string.medicine_detail_proper_use),
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold
            ),
            color = palette.accent
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = guide.localizedProperUse(isHindi),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.sp,
                lineHeight = 22.sp
            ),
            color = palette.textPrimary
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Excess Intake & Overdose Damage Warning Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(errorBg)
                .border(1.dp, errorText.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = errorText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.medicine_detail_overdose_damage),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = errorText
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = guide.localizedOverdoseDamage(isHindi),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.5.sp,
                    lineHeight = 21.sp
                ),
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Common & Serious Side Effects
        Text(
            text = stringResource(R.string.medicine_detail_verified_side_effects),
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold
            ),
            color = palette.accent
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = guide.localizedSideEffects(isHindi),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.sp,
                lineHeight = 22.sp
            ),
            color = palette.textPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.medicine_detail_sources_prefix, guide.sources),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = palette.textSecondary
        )
    }
}

private fun openYouTubeVideo(context: Context, youtubeId: String): Boolean {
    val url = MedicineVideoResolver.buildYouTubeWatchUrl(youtubeId) ?: return false
    val uri = Uri.parse(url)

    val youtubeIntent = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage("com.google.android.youtube")
    }
    return try {
        context.startActivity(youtubeIntent)
        true
    } catch (_: ActivityNotFoundException) {
        val browserIntent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(browserIntent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    } catch (_: Exception) {
        false
    }
}
