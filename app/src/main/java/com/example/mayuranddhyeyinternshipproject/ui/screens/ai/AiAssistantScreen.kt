package com.example.mayuranddhyeyinternshipproject.ui.screens.ai

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mayuranddhyeyinternshipproject.data.model.AiMedicinePrefillHolder
import com.example.mayuranddhyeyinternshipproject.data.model.ScannedMedicineDraft
import com.example.mayuranddhyeyinternshipproject.data.repository.AiQuotaLevel
import com.example.mayuranddhyeyinternshipproject.data.repository.AiQuotaStatus
import com.example.mayuranddhyeyinternshipproject.data.repository.AiQuotaSyncError
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.ui.components.AppDialog
import com.example.mayuranddhyeyinternshipproject.ui.components.Chip
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPillButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.IconTile
import com.example.mayuranddhyeyinternshipproject.ui.components.bioluminescentGlow
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedMedMateDialog
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldFocusHalo
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldGlassCard
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalAnimationsActive
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateGlow
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAddMedicineWithPrefill: () -> Unit,
    viewModel: AiAssistantViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val palette = MedMateColors.current

    var inputText by rememberSaveable { mutableStateOf("") }
    var showScanSourceDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showPhotoEditor by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val listState = rememberLazyListState()

    LaunchedEffect(uiState.messages.size, uiState.isSending) {
        val targetIndex = uiState.messages.size + if (uiState.isSending) 1 else 0
        if (targetIndex > 0) {
            listState.animateScrollToItem(targetIndex - 1)
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            viewModel.attachImageFromUri(context, uri)
        }
        pendingCameraUri = null
    }

    fun launchCameraCapture() {
        val uri = createTempScanUri(context)
        if (uri != null) {
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            viewModel.reportError(
                AppLanguageManager.tr(
                    "Unable to open camera capture. Please check storage and try again.",
                    "कैमरा कैप्चर शुरू नहीं हो सका। कृपया पुनः प्रयास करें।"
                )
            )
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            viewModel.reportError(
                AppLanguageManager.tr(
                    "Camera permission is required to scan medicine strips. You can also choose a photo from Gallery.",
                    "दवाई की स्ट्रिप स्कैन करने के लिए कैमरा अनुमति आवश्यक है। आप गैलरी से भी फोटो चुन सकते हैं।"
                )
            )
        }
    }

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.attachImageFromUri(context, uri)
        }
    }

    fun requestCameraOrLaunch() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            launchCameraCapture()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (showClearDialog) {
        AnimatedMedMateDialog(onDismissRequest = { showClearDialog = false }) {
            Text(
                text = tr("Clear AI Chat?", "AI चैट साफ़ करें?"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = tr(
                    "This removes all saved AI chat messages from this device.",
                    "इससे इस डिवाइस पर सेव किए गए सभी AI चैट संदेश हट जाएंगे।"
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
                    onClick = { showClearDialog = false },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Text(tr("Cancel", "रद्द करें"), color = palette.textPrimary)
                }
                EmeraldPillButton(
                    text = tr("Clear", "साफ़ करें"),
                    onClick = {
                        showClearDialog = false
                        viewModel.clearChatHistory()
                    }
                )
            }
        }
    }

    if (showScanSourceDialog) {
        AnimatedMedMateDialog(onDismissRequest = { showScanSourceDialog = false }) {
            Text(
                text = tr("Scan Medicine or Prescription", "दवाई या प्रिस्क्रिप्शन स्कैन करें"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = tr(
                        "Take a clear photo of a medicine strip or prescription, or choose one from your gallery.",
                        "दवाई की स्ट्रिप या प्रिस्क्रिप्शन की साफ़ फोटो लें, या गैलरी से चुनें।"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                EmeraldCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    showGlow = false,
                    onClick = {
                        showScanSourceDialog = false
                        requestCameraOrLaunch()
                    },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EmeraldIconBox(size = 40.dp, cornerRadius = 12.dp) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = tr("Take Photo (Camera)", "फोटो लें (कैमरा)"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = tr("Best for medicine strips & prescriptions", "दवाई की स्ट्रिप और पर्चे के लिए"),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                EmeraldCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    showGlow = false,
                    onClick = {
                        showScanSourceDialog = false
                        pickPhotoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EmeraldIconBox(size = 40.dp, cornerRadius = 12.dp) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = tr("Choose from Gallery", "गैलरी से चुनें"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = tr("Pick an existing photo on your phone", "फोन में मौजूद फोटो चुनें"),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { showScanSourceDialog = false }) {
                    Text(tr("Close", "बंद करें"), color = palette.textSecondary)
                }
            }
        }
    }

    if (showPhotoEditor) {
        uiState.pendingScanBitmap?.let { bmp ->
            PhotoCropRotateDialog(
                sourceBitmap = bmp,
                onDismiss = { showPhotoEditor = false },
                onApply = { editedBitmap ->
                    showPhotoEditor = false
                    viewModel.updatePendingImage(editedBitmap)
                }
            )
        }
    }

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                AiTopBar(
                    hasMessages = uiState.messages.isNotEmpty(),
                    onNavigateBack = onNavigateBack,
                    onClearChat = { showClearDialog = true }
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // Compact Medical Disclaimer
                StaggeredReveal(index = 0) {
                    EmeraldCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        containerColor = palette.refillWarningBg,
                        borderColor = palette.refillWarningText.copy(alpha = 0.35f),
                        showGlow = false,
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = palette.refillWarningText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(
                                    "AI guidance is informational only. Always consult a doctor before changing medicines or doses.",
                                    "AI जानकारी केवल मार्गदर्शन के लिए है। दवा या खुराक बदलने से पहले डॉक्टर से सलाह लें।"
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                                color = palette.textPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Daily AI Token & Quota Bar (with automatic low-quota warning)
                StaggeredReveal(index = 1) {
                    AiDailyQuotaBanner(
                        quota = uiState.quotaStatus,
                        isSyncingQuota = uiState.isSyncingQuota,
                        syncError = uiState.quotaSyncError
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Chat Messages List or Welcome Suggestions
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.messages.isEmpty() && !uiState.isSending) {
                        item {
                            AiWelcomeSection(
                                onQuickPrompt = { prompt -> viewModel.sendMessage(prompt) },
                                onScanClick = { showScanSourceDialog = true }
                            )
                        }
                    } else {
                        items(uiState.messages, key = { it.id }, contentType = { if (it.isUser) "user_msg" else "ai_msg" }) { msg ->
                            AiChatBubble(
                                message = msg,
                                onAddScannedMedicine = { draft ->
                                    AiMedicinePrefillHolder.set(draft)
                                    onNavigateToAddMedicineWithPrefill()
                                }
                            )
                        }
                    }

                    if (uiState.isSending) {
                        item(key = "typing_indicator") {
                            AiThinkingBubble()
                        }
                    }
                }

                // Error Banner (e.g., image load failure, camera permission denied, AI error)
                AnimatedVisibility(visible = uiState.errorMessage != null) {
                    uiState.errorMessage?.let { errMsg ->
                        val errTint = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                        EmeraldCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            containerColor = StatusError.copy(alpha = if (palette.isDark) 0.16f else 0.08f),
                            borderColor = errTint.copy(alpha = 0.35f),
                            showGlow = false,
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = errMsg,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = errTint,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { viewModel.clearError() },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = tr("Dismiss", "बंद करें"),
                                        tint = errTint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Pending Scanned Photo Preview (with Edit / Crop & Rotate button)
                AnimatedVisibility(visible = uiState.pendingScanBitmap != null || uiState.isDecodingImage) {
                    val bmp = uiState.pendingScanBitmap
                    if (bmp == null) {
                        EmeraldCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            cornerRadius = 16.dp,
                            showGlow = false,
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    color = palette.accent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = tr("Loading photo...", "फोटो लोड हो रही है..."),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    } else {
                        EmeraldCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            cornerRadius = 16.dp,
                            showGlow = false,
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, palette.cardBorder, RoundedCornerShape(10.dp))
                                        .clickable { showPhotoEditor = true }
                                ) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = tr("Attached scan photo", "संलग्न स्कैन फोटो"),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (uiState.isSending && LocalAnimationsActive.current && !LocalReducedMotion.current) {
                                        val laserInf = rememberInfiniteTransition(label = "rxLaser")
                                        val laserFracState = laserInf.animateFloat(
                                            initialValue = 0f,
                                            targetValue = 1f,
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
                                                repeatMode = RepeatMode.Reverse
                                            ),
                                            label = "rxLaserY"
                                        )
                                        val maxTravelPx = with(LocalDensity.current) { 49.dp.toPx() }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(2.5.dp)
                                                .graphicsLayer {
                                                    translationY = maxTravelPx * laserFracState.value
                                                }
                                                .background(MedMateGlow)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { showPhotoEditor = true }
                                ) {
                                    Text(
                                        text = tr("Photo ready to scan", "स्कैन के लिए फोटो तैयार"),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = tr(
                                            "Tap Edit to crop/rotate or Send to scan",
                                            "क्रॉप/घुमाने के लिए संपादित करें या भेजें दबाएं"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { showPhotoEditor = true },
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.accentSoft,
                                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Crop,
                                            contentDescription = tr("Edit photo", "फोटो संपादित करें"),
                                            tint = palette.accent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = tr("Edit", "संपादित"),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = palette.accent
                                        )
                                    }
                                }
                                IconButton(onClick = { viewModel.clearPendingImage() }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = tr("Remove photo", "फोटो हटाएं"),
                                        tint = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Composer Bar
                HorizontalDivider(thickness = 1.dp, color = palette.bottomNavBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.bottomNavBg)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EmeraldIconBox(
                        size = 44.dp,
                        cornerRadius = 14.dp,
                        containerColor = palette.accentSoft,
                        borderColor = palette.cardBorder,
                        onClick = { if (!uiState.isSending) showScanSourceDialog = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = tr("Scan medicine or prescription", "दवा या पर्चा स्कैन करें"),
                            tint = palette.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    val composerInteraction = remember { MutableInteractionSource() }
                    val composerFocused by composerInteraction.collectIsFocusedAsState()
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = tr(
                                    "Ask MedMate AI or scan Rx...",
                                    "MedMate AI से पूछें या फोटो स्कैन करें..."
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 14.sp
                            )
                        },
                        maxLines = 3,
                        interactionSource = composerInteraction,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.inputBackground,
                            unfocusedContainerColor = palette.inputBackground,
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            focusedPlaceholderColor = palette.textMuted,
                            unfocusedPlaceholderColor = palette.textMuted,
                            cursorColor = palette.accent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .emeraldFocusHalo(composerFocused, cornerRadius = 16.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    val canSend = uiState.quotaStatus.canSend &&
                        !uiState.isSyncingQuota &&
                        !uiState.isSending &&
                        (inputText.isNotBlank() || uiState.pendingScanBitmap != null)
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .then(
                                if (canSend) {
                                    Modifier.bioluminescentGlow(
                                        glowColor = palette.buttonGlow,
                                        cornerRadius = 14.dp,
                                        blurRadius = 12.dp
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (canSend) palette.primaryButtonBrush else androidx.compose.ui.graphics.SolidColor(palette.accentSoft)
                            )
                            .clickable(enabled = canSend) {
                                val textToSend = inputText
                                inputText = ""
                                viewModel.sendMessage(textToSend)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = tr("Send", "भेजें"),
                            tint = if (canSend) palette.primaryButtonText else palette.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiTopBar(
    hasMessages: Boolean,
    onNavigateBack: () -> Unit,
    onClearChat: () -> Unit
) {
    val palette = MedMateColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        EmeraldIconBox(
            size = 42.dp,
            cornerRadius = 14.dp,
            containerColor = palette.card,
            borderColor = palette.cardBorder,
            onClick = onNavigateBack
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = tr("Back", "वापस"),
                tint = palette.accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tr("MedMate AI", "MedMate AI"),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Text(
                text = tr("Health Assistant & Rx Scanner", "स्वास्थ्य सहायक और प्रिस्क्रिप्शन स्कैनर"),
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (hasMessages) {
            EmeraldIconBox(
                size = 42.dp,
                cornerRadius = 14.dp,
                containerColor = palette.card,
                borderColor = palette.cardBorder,
                onClick = onClearChat
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = tr("Clear chat", "चैट साफ़ करें"),
                    tint = palette.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun AiDailyQuotaBanner(
    quota: AiQuotaStatus,
    isSyncingQuota: Boolean = false,
    syncError: AiQuotaSyncError? = null
) {
    val palette = MedMateColors.current
    val isLow = !isSyncingQuota && quota.level == AiQuotaLevel.LOW
    val isExhausted = !isSyncingQuota && quota.level == AiQuotaLevel.EXHAUSTED
    val statusColor = when {
        isExhausted -> if (palette.isDark) Color(0xFFFCA5A5) else StatusError
        isLow -> palette.refillWarningText
        else -> palette.accent
    }
    val containerColor = when {
        isExhausted -> StatusError.copy(alpha = if (palette.isDark) 0.16f else 0.08f)
        isLow -> palette.refillWarningBg
        else -> palette.card
    }
    val borderColor = when {
        isExhausted -> StatusError.copy(alpha = 0.40f)
        isLow -> palette.refillWarningText.copy(alpha = 0.45f)
        else -> palette.cardBorder
    }

    EmeraldCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        containerColor = containerColor,
        borderColor = borderColor,
        showGlow = false,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isLow || isExhausted) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                }
                Text(
                    text = if (isSyncingQuota) {
                        tr(
                            "Syncing daily AI quota...",
                            "दैनिक AI कोटा सिंक हो रहा है..."
                        )
                    } else {
                        tr(
                            "Daily AI Quota: ${quota.requestsRemaining}/${quota.requestLimit} left",
                            "दैनिक AI कोटा: ${quota.requestsRemaining}/${quota.requestLimit} शेष"
                        )
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isLow || isExhausted) statusColor else palette.textPrimary
                )
            }
            Text(
                text = if (isSyncingQuota) {
                    tr("Please wait...", "कृपया प्रतीक्षा करें...")
                } else {
                    tr(
                        "${quota.tokensRemaining} / ${quota.tokenLimit} tok",
                        "${quota.tokensRemaining} / ${quota.tokenLimit} टोकन"
                    )
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        val reducedMotionQuota = LocalReducedMotion.current
        val animatedQuotaFraction by animateFloatAsState(
            targetValue = quota.remainingFraction,
            animationSpec = tween(
                durationMillis = if (reducedMotionQuota) MedMateMotion.REDUCED_FEEDBACK_MS else 700,
                easing = MedMateMotionSpecs.SmoothDecel
            ),
            label = "aiQuotaBar"
        )
        LinearProgressIndicator(
            progress = { animatedQuotaFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = statusColor,
            trackColor = palette.ringTrack
        )
        if (isLow || isExhausted) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = if (isExhausted) {
                    tr(
                        "Daily token limit reached. Quota resets automatically tomorrow.",
                        "आज की दैनिक टोकन सीमा समाप्त हो गई है। कोटा कल अपने आप रीसेट होगा।"
                    )
                } else {
                    tr(
                        "Low token warning: Use focused medicine questions so today's quota lasts.",
                        "कम टोकन चेतावनी: कृपया केवल ज़रूरी दवाइयों के सवाल पूछें।"
                    )
                },
                style = MaterialTheme.typography.labelSmall,
                color = statusColor
            )
        }
        if (syncError != null && !isSyncingQuota) {
            Spacer(modifier = Modifier.height(4.dp))
            val syncWarningText = when (syncError) {
                AiQuotaSyncError.PERMISSION_DENIED -> tr(
                    "Cloud quota sync blocked — publish latest Firestore rules.",
                    "क्लाउड कोटा सिंक ब्लॉक है — नवीनतम Firestore नियम प्रकाशित करें।"
                )
                AiQuotaSyncError.NETWORK_OR_TIMEOUT -> tr(
                    "Cloud quota offline — will sync when online.",
                    "क्लाउड कोटा ऑफ़लाइन है — ऑनलाइन होने पर सिंक होगा।"
                )
                AiQuotaSyncError.UNKNOWN -> tr(
                    "Cloud quota sync unavailable right now.",
                    "क्लाउड कोटा सिंक अभी उपलब्ध नहीं है।"
                )
            }
            Text(
                text = syncWarningText,
                style = MaterialTheme.typography.labelSmall,
                color = if (syncError == AiQuotaSyncError.PERMISSION_DENIED) {
                    if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                } else {
                    palette.refillWarningText
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiWelcomeSection(
    onQuickPrompt: (String) -> Unit,
    onScanClick: () -> Unit
) {
    val palette = MedMateColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StaggeredReveal(index = 2) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 22.dp)
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EmeraldIconBox(
                        size = 48.dp,
                        cornerRadius = 16.dp,
                        containerColor = palette.accentSoft,
                        borderColor = palette.cardBorder,
                        glowColor = palette.cardGlow
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("Namaste! I'm MedMate AI", "नमस्ते! मैं MedMate AI हूँ"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
                        )
                        Text(
                            text = tr(
                                "Ask about your daily doses, stock, or scan a medicine strip/prescription to auto-add it.",
                                "अपनी दैनिक खुराक, स्टॉक के बारे में पूछें या दवाई की स्ट्रिप/पर्चा स्कैन करें।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                EmeraldPillButton(
                    text = tr("Scan Prescription / Strip", "पर्चा / दवाई स्कैन करें"),
                    leadingIcon = Icons.Default.CameraAlt,
                    onClick = onScanClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Text(
            text = tr("Try asking:", "यह पूछकर देखें:"),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textSecondary
        )

        val quickPrompts = listOf(
            tr("Which medicines are left for me today?", "आज मेरी कौनसी दवाइयां लेनी बाकी हैं?"),
            tr("Check my low stock medicines", "मेरी कम स्टॉक वाली दवाइयां चेक करें"),
            tr("Explain my current medicines & timing", "मेरी मौजूदा दवाइयां और उनका समय समझाएं"),
            tr("Summarize my recent BP and sugar logs", "मेरे हाल के BP और शुगर लॉग का सारांश बताएं")
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPrompts.forEach { prompt ->
                Chip(
                    text = prompt,
                    selected = false,
                    onClick = { onQuickPrompt(prompt) }
                )
            }
        }
    }
}

@Composable
private fun AiChatBubble(
    message: AiChatMessageUi,
    onAddScannedMedicine: (ScannedMedicineDraft) -> Unit
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    var alreadyAnimated by rememberSaveable(message.id) { mutableStateOf(false) }
    val skipAnim = reducedMotion || alreadyAnimated
    val alphaAnim = remember(message.id) { Animatable(if (skipAnim) 1f else 0f) }
    val riseAnim = remember(message.id) { Animatable(if (skipAnim) 0f else 1f) }
    val risePx = with(LocalDensity.current) { 10.dp.toPx() }

    LaunchedEffect(message.id) {
        if (!skipAnim) {
            alphaAnim.animateTo(1f, tween(380, easing = MedMateMotionSpecs.SmoothDecel))
            alreadyAnimated = true
        } else {
            alphaAnim.snapTo(1f)
            alreadyAnimated = true
        }
    }
    LaunchedEffect(message.id) {
        if (!skipAnim) {
            riseAnim.animateTo(0f, tween(380, easing = MedMateMotionSpecs.SmoothDecel))
        } else {
            riseAnim.snapTo(0f)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = alphaAnim.value
                translationY = risePx * riseAnim.value
                val s = 0.96f + 0.04f * (1f - riseAnim.value)
                scaleX = s
                scaleY = s
            },
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (message.isUser) {
            Box(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp))
                    .background(palette.primaryButtonBrush)
                    .padding(horizontal = 15.dp, vertical = 12.dp)
            ) {
                Column {
                    if (message.hasImageAttachment) {
                        EmeraldStatusBadge(
                            text = tr("Photo Attached", "फोटो संलग्न"),
                            leadingIcon = Icons.Default.CameraAlt,
                            containerColor = Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White,
                            borderColor = Color.White.copy(alpha = 0.35f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp, lineHeight = 21.sp),
                        color = Color.White
                    )
                }
            }
        } else {
            val borderColor = if (message.isError) StatusError.copy(alpha = 0.4f) else palette.cardBorder
            val bgColor = if (message.isError) StatusError.copy(alpha = if (palette.isDark) 0.16f else 0.08f) else palette.card

            Column(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .then(
                        if (message.isError) {
                            Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(bgColor, RoundedCornerShape(18.dp))
                                .border(1.dp, borderColor, RoundedCornerShape(18.dp))
                        } else {
                            Modifier.emeraldGlassCard(isDark = palette.isDark, cornerRadius = 18.dp)
                        }
                    )
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = if (message.isError) StatusError else palette.accent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "MedMate AI",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (message.isError) StatusError else palette.accent
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = palette.textPrimary
                )

                message.scannedDraft?.let { draft ->
                    Spacer(modifier = Modifier.height(12.dp))
                    ScannedMedicineDraftCard(
                        draft = draft,
                        onAddClick = { onAddScannedMedicine(draft) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScannedMedicineDraftCard(
    draft: ScannedMedicineDraft,
    onAddClick: () -> Unit
) {
    val palette = MedMateColors.current
    EmeraldCard(
        modifier = Modifier.fillMaxWidth(),
        elevated = true,
        cornerRadius = 16.dp,
        borderColor = palette.accent.copy(alpha = 0.45f),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmeraldIconBox(size = 36.dp, cornerRadius = 10.dp) {
                Icon(
                    imageVector = Icons.Default.Medication,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = draft.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.textPrimary
                )
                Text(
                    text = "${draft.dosage} • ${draft.form.localizedDisplayName()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val slotNames = draft.suggestedSlots.joinToString(", ") { it.localizedTitle() }
        Text(
            text = tr("Suggested slots: $slotNames", "सुझाए गए समय: $slotNames"),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary
        )
        if (draft.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tr("Notes: ${draft.notes}", "नोट्स: ${draft.notes}"),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        EmeraldPillButton(
            text = tr("Review & Add Medicine", "समीक्षा करें और जोड़ें"),
            leadingIcon = Icons.Default.Add,
            onClick = onAddClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AiThinkingBubble() {
    val palette = MedMateColors.current
    val animate = com.example.mayuranddhyeyinternshipproject.ui.theme.LocalAnimationsActive.current && !LocalReducedMotion.current

    val dotStates = if (animate) {
        val inf = rememberInfiniteTransition(label = "aiTypingDots")
        List(3) { i ->
            inf.animateFloat(
                initialValue = 0f,
                targetValue = -1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 525, delayMillis = i * 150, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$i"
            )
        }
    } else {
        emptyList()
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 20.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (i in 0 until 3) {
                    val state = dotStates.getOrNull(i)
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .graphicsLayer { translationY = (state?.value ?: 0f) * 6f }
                            .background(MedMateTeal, CircleShape)
                    )
                }
            }
        }
    }
}

private fun createTempScanUri(context: Context): Uri? {
    return try {
        val dir = File(context.cacheDir, "ai_scans").apply { mkdirs() }
        val file = File(dir, "rx_scan_${System.currentTimeMillis()}.jpg")
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    } catch (_: Exception) {
        null
    }
}
