package com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mayuranddhyeyinternshipproject.R
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugInfoErrorType
import com.example.mayuranddhyeyinternshipproject.data.repository.LocalAppLanguage
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.EmptyStateView
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.components.medMateFieldColors
import com.example.mayuranddhyeyinternshipproject.ui.components.medMateSharedBounds
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldGlassCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.rememberFocusedIconScaleState
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.BottomNavTab
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.MedMateBottomNavigation
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError

@Composable
fun DawaiJaankariScreen(
    onNavigateBack: () -> Unit,
    onMedicineClick: (String) -> Unit,
    onNavigateToHome: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToMedicines: () -> Unit = {},
    onNavigateToWellness: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    viewModel: DawaiJaankariViewModel = viewModel()
) {
    val palette = MedMateColors.current
    val context = LocalContext.current
    val currentLanguage = LocalAppLanguage.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(currentLanguage) {
        viewModel.attachContext(context)
    }

    val fieldColors = medMateFieldColors()
    val searchInteractionSource = remember { MutableInteractionSource() }
    val searchFocused by searchInteractionSource.collectIsFocusedAsState()
    val searchIconScaleState = rememberFocusedIconScaleState(searchFocused)

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = stringResource(R.string.medi_info_section_name),
                    subtitle = stringResource(R.string.dawai_jaankari_entry_subtitle),
                    canNavigateBack = false,
                    onNavigateBack = onNavigateBack,
                    useLargeTitle = true,
                    showNotificationIcon = false
                )
            },
            bottomBar = {
                MedMateBottomNavigation(
                    selectedTab = BottomNavTab.MEDI_INFO,
                    onNavigateToHome = onNavigateToHome,
                    onNavigateToHistory = onNavigateToHistory,
                    onNavigateToMedicines = onNavigateToMedicines,
                    onNavigateToWellness = onNavigateToWellness,
                    onNavigateToMediInfo = {},
                    onNavigateToProfile = onNavigateToProfile
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .padding(horizontal = 20.dp)
            ) {
                // Permanent Bilingual Disclaimer at Top of Screen
                StaggeredReveal(index = 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(palette.refillWarningBg, RoundedCornerShape(18.dp))
                            .border(
                                1.dp,
                                palette.refillWarningText.copy(alpha = 0.35f),
                                RoundedCornerShape(18.dp)
                            )
                            .padding(14.dp)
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
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Search Bar with 400 ms debounce in ViewModel
                StaggeredReveal(index = 1) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.dawai_jaankari_search_hint),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.graphicsLayer {
                                    val s = searchIconScaleState.value
                                    scaleX = s
                                    scaleY = s
                                }
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.dawai_jaankari_clear_search),
                                        tint = palette.textSecondary
                                    )
                                }
                            }
                        },
                        interactionSource = searchInteractionSource,
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Search States: loading; error; empty results; featured/search results list
                val errorType = uiState.errorType
                when {
                    uiState.isLoading -> {
                        EmeraldCard(
                            modifier = Modifier.fillMaxWidth(),
                            elevated = false,
                            contentPadding = PaddingValues(20.dp)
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
                                    text = stringResource(R.string.dawai_jaankari_loading),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary
                                )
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
                                TextButton(onClick = { viewModel.retrySearch() }) {
                                    Text(
                                        text = stringResource(R.string.dawai_jaankari_retry),
                                        fontWeight = FontWeight.Bold,
                                        color = palette.accent
                                    )
                                }
                            }
                        }
                    }

                    uiState.isEmpty -> {
                        EmeraldCard(
                            modifier = Modifier.fillMaxWidth(),
                            elevated = false,
                            contentPadding = PaddingValues(20.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.dawai_jaankari_empty_result),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }

                    else -> {
                        if (uiState.searchQuery.trim().isEmpty() && uiState.results.isNotEmpty()) {
                            StaggeredReveal(index = 2) {
                                Column {
                                    Text(
                                        text = stringResource(R.string.dawai_jaankari_popular_header),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = stringResource(R.string.dawai_jaankari_popular_hint),
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                        color = palette.textSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(
                                items = uiState.results,
                                key = { _, drug -> drug.id },
                                contentType = { _, _ -> "drug_card" }
                            ) { index, drug ->
                                val thumb = uiState.thumbnails[drug.id]
                                val isVerifiedGuide = uiState.verifiedGuideIds.contains(drug.id)
                                StaggeredReveal(index = (index + 2).coerceAtMost(10)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 20.dp)
                                            .bouncyPress(
                                                pressedScale = 0.98f,
                                                onClick = { onMedicineClick(drug.id) }
                                            )
                                            .padding(horizontal = 14.dp, vertical = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val thumbShape = RoundedCornerShape(16.dp)
                                            Box(
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .medMateSharedBounds(key = "drug-shot-${drug.id}")
                                                    .clip(thumbShape)
                                                    .background(palette.inputBackground, thumbShape)
                                                    .border(1.dp, palette.cardBorder, thumbShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Crossfade(
                                                    targetState = thumb,
                                                    animationSpec = tween(220),
                                                    label = "thumb_${drug.id}"
                                                ) { bmp ->
                                                    if (bmp != null) {
                                                        Image(
                                                            bitmap = bmp.asImageBitmap(),
                                                            contentDescription = drug.brandName,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = Icons.Default.Medication,
                                                                contentDescription = null,
                                                                tint = palette.accent,
                                                                modifier = Modifier.size(26.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(end = 8.dp)
                                            ) {
                                                Text(
                                                    text = drug.brandName,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontFamily = PlusJakartaSansFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = palette.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(
                                                    text = stringResource(
                                                        R.string.dawai_jaankari_generic_prefix,
                                                        drug.genericName
                                                    ),
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                                    color = palette.textSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (isVerifiedGuide) {
                                                        Icon(
                                                            imageVector = Icons.Default.Verified,
                                                            contentDescription = stringResource(R.string.dawai_jaankari_verified_badge),
                                                            tint = palette.accent,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = drug.manufacturer,
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.SemiBold
                                                            ),
                                                            color = palette.accent,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    } else {
                                                        Text(
                                                            text = stringResource(
                                                                R.string.dawai_jaankari_manufacturer_prefix,
                                                                drug.manufacturer
                                                            ),
                                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                                            color = palette.textMuted,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                            EmeraldStatusBadge(
                                                text = drug.dosageForm,
                                                containerColor = palette.accentSoft,
                                                contentColor = palette.accent,
                                                borderColor = palette.cardBorder,
                                                modifier = Modifier.widthIn(max = 128.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
