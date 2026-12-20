package com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugDetail
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugDetailResult
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugInfoErrorType
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugInfoRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugInfoRepositoryProvider
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugInfoSearchResult
import com.example.mayuranddhyeyinternshipproject.data.repository.LegacyDataLocalizer
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MedicineDetailUiState(
    val isLoading: Boolean = true,
    val detail: DrugDetail? = null,
    val verifiedGuide: VerifiedMedicineGuide? = null,
    val localBitmap: Bitmap? = null,
    val videos: List<MedicineVideoItem> = emptyList(),
    val notFound: Boolean = false,
    val errorType: DrugInfoErrorType? = null
)

object MediInfoTextFormatter {
    const val PREVIEW_MAX_CHARS = 500
    const val EXPANDABLE_SECTION_PREVIEW_CHARS = 400

    fun preview500(fullText: String): Pair<String, Boolean> = previewChars(fullText, PREVIEW_MAX_CHARS)

    fun previewChars(fullText: String, maxChars: Int): Pair<String, Boolean> {
        val trimmed = fullText.trim()
        if (trimmed.length <= maxChars) {
            return trimmed to false
        }
        return "${trimmed.take(maxChars).trimEnd()}…" to true
    }

    /**
     * Formats dosage_and_administration label lines into concise bullet points without altering meaning.
     */
    fun formatDosageAsBullets(rawDosageText: String): String {
        val clean = rawDosageText.trim()
        if (clean.isEmpty()) return ""

        val lines = clean
            .split(Regex("\\n+"))
            .flatMap { paragraph ->
                val trimmedLine = paragraph.trim()
                if (trimmedLine.length > 140) {
                    trimmedLine.split(Regex("(?<=[.!?])\\s+(?=[A-Z0-9])"))
                } else {
                    listOf(trimmedLine)
                }
            }
            .map { line ->
                line.trim()
                    .removePrefix("•")
                    .removePrefix("-")
                    .removePrefix("*")
                    .trim()
            }
            .filter { it.isNotEmpty() }

        if (lines.isEmpty()) return clean
        return lines.joinToString("\n\n") { "• $it" }
    }
}

class MedicineInfoDetailViewModel(
    private val repository: DrugInfoRepository = DrugInfoRepositoryProvider.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicineDetailUiState())
    val uiState: StateFlow<MedicineDetailUiState> = _uiState.asStateFlow()

    private var loadedMedicineId: String? = null
    private var loadedIsHindi: Boolean? = null
    private var activeLoadJob: Job? = null

    fun load(medicineId: String, context: Context, forceReload: Boolean = false) {
        val isHindi = AppLanguageManager.isHindi()
        if (!forceReload && loadedMedicineId == medicineId && loadedIsHindi == isHindi && _uiState.value.detail != null) {
            return
        }
        loadedMedicineId = medicineId
        loadedIsHindi = isHindi
        val appContext = context.applicationContext

        _uiState.update {
            it.copy(
                isLoading = true,
                notFound = false,
                errorType = null
            )
        }

        activeLoadJob?.cancel()
        activeLoadJob = viewModelScope.launch {
            if (medicineId.startsWith(VerifiedMedicineGuideResolver.GUIDE_ID_PREFIX)) {
                val guide = VerifiedMedicineGuideResolver.findById(appContext, medicineId)
                if (guide == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            detail = null,
                            verifiedGuide = null,
                            localBitmap = null,
                            videos = emptyList(),
                            notFound = true,
                            errorType = null
                        )
                    }
                    return@launch
                }

                val bitmap = MedicineImageResolver.loadBitmapForMedicine(
                    context = appContext,
                    brandName = guide.displayName,
                    genericName = guide.genericName,
                    maxSizePx = MedicineImageResolver.HERO_MAX_PX
                )
                val videos = MedicineVideoResolver.loadVideosForMedicine(
                    context = appContext,
                    brandName = guide.displayName,
                    genericName = guide.genericName
                )

                val fallbackDetail = guide.toFallbackDrugDetail(isHindi)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        detail = fallbackDetail,
                        verifiedGuide = guide,
                        localBitmap = bitmap,
                        videos = videos,
                        notFound = false,
                        errorType = null
                    )
                }

                // In Hindi mode, keep the 100% localized verified guide without overwriting it with raw English FDA text.
                if (!isHindi) {
                    val queryTerm = guide.keys.firstOrNull() ?: guide.genericName
                    val fdaSearch = repository.searchDrugs(queryTerm)
                    if (fdaSearch is DrugInfoSearchResult.Success) {
                        val firstMatch = fdaSearch.items.firstOrNull()
                        if (firstMatch != null) {
                            val fdaDetailRes = repository.getDrugDetail(firstMatch.id)
                            if (fdaDetailRes is DrugDetailResult.Success) {
                                val enriched = fdaDetailRes.detail.copy(
                                    brandName = guide.localizedDisplayName(false),
                                    genericName = guide.localizedGenericName(false),
                                    dosageForm = guide.localizedDosageForm(false)
                                )
                                _uiState.update { current ->
                                    current.copy(detail = enriched)
                                }
                            }
                        }
                    }
                }
                return@launch
            }

            when (val result = repository.getDrugDetail(medicineId)) {
                is DrugDetailResult.Success -> {
                    val bitmap = MedicineImageResolver.loadBitmapForMedicine(
                        context = appContext,
                        brandName = result.detail.brandName,
                        genericName = result.detail.genericName,
                        maxSizePx = MedicineImageResolver.HERO_MAX_PX
                    )
                    val videos = MedicineVideoResolver.loadVideosForMedicine(
                        context = appContext,
                        brandName = result.detail.brandName,
                        genericName = result.detail.genericName
                    )
                    val guide = VerifiedMedicineGuideResolver.findForMedicine(
                        context = appContext,
                        brandName = result.detail.brandName,
                        genericName = result.detail.genericName
                    )
                    val resolvedDetail = if (guide != null) {
                        guide.toFallbackDrugDetail(isHindi).let { guideDetail ->
                            if (isHindi) guideDetail else result.detail.copy(
                                brandName = guide.localizedDisplayName(false),
                                genericName = guide.localizedGenericName(false),
                                dosageForm = guide.localizedDosageForm(false)
                            )
                        }
                    } else {
                        result.detail.copy(
                            dosageForm = LegacyDataLocalizer.localizeDosageForm(result.detail.dosageForm, isHindi),
                            manufacturer = if (isHindi && result.detail.manufacturer == DrugInfoRepository.DEFAULT_MANUFACTURER) {
                                "अज्ञात निर्माता"
                            } else {
                                result.detail.manufacturer
                            }
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            detail = resolvedDetail,
                            verifiedGuide = guide,
                            localBitmap = bitmap,
                            videos = videos,
                            notFound = false,
                            errorType = null
                        )
                    }
                }
                is DrugDetailResult.NotFound -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            detail = null,
                            verifiedGuide = null,
                            localBitmap = null,
                            videos = emptyList(),
                            notFound = true,
                            errorType = null
                        )
                    }
                }
                is DrugDetailResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            detail = null,
                            verifiedGuide = null,
                            localBitmap = null,
                            videos = emptyList(),
                            notFound = false,
                            errorType = result.type
                        )
                    }
                }
            }
        }
    }
}
