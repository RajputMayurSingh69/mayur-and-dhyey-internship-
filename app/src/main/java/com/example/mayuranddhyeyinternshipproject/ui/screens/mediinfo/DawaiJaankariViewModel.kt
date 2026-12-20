package com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugInfoErrorType
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugInfoRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugInfoRepositoryProvider
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugInfoSearchResult
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugSummary
import com.example.mayuranddhyeyinternshipproject.data.repository.LegacyDataLocalizer
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DawaiJaankariUiState(
    val searchQuery: String = "",
    val results: List<DrugSummary> = emptyList(),
    val verifiedGuideIds: Set<String> = emptySet(),
    val thumbnails: Map<String, Bitmap> = emptyMap(),
    val isLoading: Boolean = false,
    val isEmpty: Boolean = false,
    val errorType: DrugInfoErrorType? = null
)

@OptIn(FlowPreview::class)
class DawaiJaankariViewModel(
    private val repository: DrugInfoRepository = DrugInfoRepositoryProvider.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(DawaiJaankariUiState(isLoading = true))
    val uiState: StateFlow<DawaiJaankariUiState> = _uiState.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private var appContext: Context? = null
    private var lastLoadedIsHindi: Boolean? = null
    private var activeLoadJob: Job? = null

    init {
        viewModelScope.launch {
            queryFlow
                .drop(1)
                .debounce(SEARCH_DEBOUNCE_MS)
                .distinctUntilChanged()
                .collectLatest { query ->
                    activeLoadJob?.cancel()
                    activeLoadJob = viewModelScope.launch {
                        if (query.isEmpty()) {
                            loadFeatured()
                        } else {
                            executeSearch(query)
                        }
                    }
                }
        }
    }

    fun attachContext(context: Context) {
        val hadContext = appContext != null
        val isHindi = AppLanguageManager.isHindi()
        appContext = context.applicationContext
        if (!hadContext || lastLoadedIsHindi != isHindi) {
            val current = _uiState.value.searchQuery.trim()
            activeLoadJob?.cancel()
            activeLoadJob = viewModelScope.launch {
                if (current.isEmpty()) {
                    loadFeatured()
                } else {
                    executeSearch(current)
                }
            }
        }
    }

    fun onSearchQueryChanged(newQuery: String) {
        val trimmed = newQuery.trim()
        _uiState.update {
            it.copy(
                searchQuery = newQuery,
                isLoading = true,
                isEmpty = false,
                errorType = null
            )
        }
        queryFlow.value = trimmed
    }

    fun retrySearch() {
        val current = _uiState.value.searchQuery.trim()
        activeLoadJob?.cancel()
        activeLoadJob = viewModelScope.launch {
            if (current.isEmpty()) {
                loadFeatured()
            } else {
                executeSearch(current)
            }
        }
    }

    private suspend fun loadFeatured() {
        val ctx = appContext
        val isHindi = AppLanguageManager.isHindi()
        lastLoadedIsHindi = isHindi
        val curatedGuides = if (ctx != null) {
            VerifiedMedicineGuideResolver.loadAllGuides(ctx)
        } else {
            emptyList()
        }
        val curatedItems = curatedGuides.map { it.toDrugSummary(isHindi) }
        val curatedIds = curatedItems.mapTo(HashSet()) { it.id }
        val guidesById = curatedGuides.associateBy { it.id }

        if (curatedItems.isNotEmpty()) {
            // Emit cached/text items immediately so Medi info feels instant during screen transition
            _uiState.update {
                it.copy(
                    results = curatedItems,
                    verifiedGuideIds = curatedIds,
                    isLoading = false,
                    isEmpty = false,
                    errorType = null
                )
            }
            val initialThumbs = loadThumbnailsFor(ctx, curatedItems, guidesById)
            if (initialThumbs.isNotEmpty()) {
                _uiState.update { current ->
                    current.copy(thumbnails = current.thumbnails + initialThumbs)
                }
            }
            return
        }

        val apiResult = repository.loadFeaturedDrugs()
        val latestCtx = appContext
        val latestCuratedGuides = if (latestCtx != null) {
            VerifiedMedicineGuideResolver.loadAllGuides(latestCtx)
        } else {
            emptyList()
        }
        if (latestCuratedGuides.isNotEmpty()) {
            val refreshedItems = latestCuratedGuides.map { it.toDrugSummary(isHindi) }
            val refreshedIds = refreshedItems.mapTo(HashSet()) { it.id }
            _uiState.update {
                it.copy(
                    results = refreshedItems,
                    verifiedGuideIds = refreshedIds,
                    isLoading = false,
                    isEmpty = false,
                    errorType = null
                )
            }
            val refreshedThumbs = loadThumbnailsFor(latestCtx, refreshedItems, latestCuratedGuides.associateBy { it.id })
            if (refreshedThumbs.isNotEmpty()) {
                _uiState.update { current ->
                    current.copy(thumbnails = current.thumbnails + refreshedThumbs)
                }
            }
            return
        }
        when (apiResult) {
            is DrugInfoSearchResult.Success -> {
                val localizedItems = apiResult.items.map { localizeApiSummary(it, isHindi) }
                _uiState.update {
                    it.copy(
                        results = localizedItems,
                        verifiedGuideIds = emptySet(),
                        isLoading = false,
                        isEmpty = localizedItems.isEmpty(),
                        errorType = null
                    )
                }
                val thumbs = loadThumbnailsFor(latestCtx, localizedItems)
                if (thumbs.isNotEmpty()) {
                    _uiState.update { current ->
                        current.copy(thumbnails = current.thumbnails + thumbs)
                    }
                }
            }
            is DrugInfoSearchResult.Empty -> {
                _uiState.update {
                    it.copy(results = emptyList(), isLoading = false, isEmpty = true, errorType = null)
                }
            }
            is DrugInfoSearchResult.Error -> {
                _uiState.update {
                    it.copy(
                        results = emptyList(),
                        isLoading = false,
                        isEmpty = false,
                        errorType = apiResult.type
                    )
                }
            }
        }
    }

    private suspend fun executeSearch(trimmedQuery: String) {
        val ctx = appContext
        val isHindi = AppLanguageManager.isHindi()
        lastLoadedIsHindi = isHindi
        val allGuides = if (ctx != null) {
            VerifiedMedicineGuideResolver.loadAllGuides(ctx)
        } else {
            emptyList()
        }
        val guidesById = allGuides.associateBy { it.id }
        val matchedGuides = VerifiedMedicineGuideResolver.matchGuidesInList(allGuides, trimmedQuery)
        val guideItems = matchedGuides.map { it.toDrugSummary(isHindi) }
        val guideIds = guideItems.mapTo(HashSet()) { it.id }

        _uiState.update {
            it.copy(
                isLoading = true,
                isEmpty = false,
                errorType = null
            )
        }

        val apiResult = repository.searchDrugs(trimmedQuery)
        when (apiResult) {
            is DrugInfoSearchResult.Success -> {
                val extraGuides = mutableListOf<DrugSummary>()
                val extraGuideIds = mutableSetOf<String>()
                val unguidedApiItems = apiResult.items.mapNotNull { item ->
                    val matched = VerifiedMedicineGuideResolver.findBestMatchInList(
                        guides = allGuides,
                        brandName = item.brandName,
                        genericName = item.genericName
                    )
                    if (matched != null) {
                        if (matched.id !in guideIds && extraGuideIds.add(matched.id)) {
                            extraGuides.add(matched.toDrugSummary(isHindi))
                        }
                        null
                    } else {
                        localizeApiSummary(item, isHindi)
                    }
                }
                val combined = (guideItems + extraGuides + unguidedApiItems).distinctBy { it.id }
                val combinedGuideIds = guideIds + extraGuideIds
                _uiState.update {
                    it.copy(
                        results = combined,
                        verifiedGuideIds = combinedGuideIds,
                        isLoading = false,
                        isEmpty = combined.isEmpty(),
                        errorType = null
                    )
                }
                val thumbs = loadThumbnailsFor(ctx, combined, guidesById)
                if (thumbs.isNotEmpty()) {
                    _uiState.update { current ->
                        current.copy(thumbnails = current.thumbnails + thumbs)
                    }
                }
            }
            is DrugInfoSearchResult.Empty -> {
                if (guideItems.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            results = guideItems,
                            verifiedGuideIds = guideIds,
                            isLoading = false,
                            isEmpty = false,
                            errorType = null
                        )
                    }
                    val thumbs = loadThumbnailsFor(ctx, guideItems, guidesById)
                    if (thumbs.isNotEmpty()) {
                        _uiState.update { current ->
                            current.copy(thumbnails = current.thumbnails + thumbs)
                        }
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            results = emptyList(),
                            verifiedGuideIds = emptySet(),
                            thumbnails = emptyMap(),
                            isLoading = false,
                            isEmpty = true,
                            errorType = null
                        )
                    }
                }
            }
            is DrugInfoSearchResult.Error -> {
                if (guideItems.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            results = guideItems,
                            verifiedGuideIds = guideIds,
                            isLoading = false,
                            isEmpty = false,
                            errorType = null
                        )
                    }
                    val thumbs = loadThumbnailsFor(ctx, guideItems, guidesById)
                    if (thumbs.isNotEmpty()) {
                        _uiState.update { current ->
                            current.copy(thumbnails = current.thumbnails + thumbs)
                        }
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            results = emptyList(),
                            verifiedGuideIds = emptySet(),
                            thumbnails = emptyMap(),
                            isLoading = false,
                            isEmpty = false,
                            errorType = apiResult.type
                        )
                    }
                }
            }
        }
    }

    private fun localizeApiSummary(item: DrugSummary, isHindi: Boolean): DrugSummary {
        val localizedForm = LegacyDataLocalizer.localizeDosageForm(item.dosageForm, isHindi)
        val localizedMfg = if (isHindi && item.manufacturer == DrugInfoRepository.DEFAULT_MANUFACTURER) {
            "अज्ञात निर्माता"
        } else {
            item.manufacturer
        }
        return item.copy(
            dosageForm = localizedForm,
            manufacturer = localizedMfg
        )
    }

    private suspend fun loadThumbnailsFor(
        ctx: Context?,
        items: List<DrugSummary>,
        guidesById: Map<String, VerifiedMedicineGuide> = emptyMap()
    ): Map<String, Bitmap> {
        if (ctx == null || items.isEmpty()) return emptyMap()
        val result = LinkedHashMap<String, Bitmap>(items.size)
        for (item in items) {
            val guide = guidesById[item.id]
            val bmp = MedicineImageResolver.loadBitmapForMedicine(
                context = ctx,
                brandName = guide?.displayName ?: item.brandName,
                genericName = guide?.genericName ?: item.genericName,
                maxSizePx = MedicineImageResolver.THUMBNAIL_MAX_PX
            )
            if (bmp != null) {
                result[item.id] = bmp
            }
        }
        return result
    }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
