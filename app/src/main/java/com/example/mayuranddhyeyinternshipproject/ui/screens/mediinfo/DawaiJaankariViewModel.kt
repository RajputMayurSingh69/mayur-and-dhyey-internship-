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
import kotlinx.coroutines.FlowPreview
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

    init {
        viewModelScope.launch {
            loadFeatured()
        }
        viewModelScope.launch {
            queryFlow
                .drop(1)
                .debounce(SEARCH_DEBOUNCE_MS)
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.isEmpty()) {
                        loadFeatured()
                    } else {
                        executeSearch(query)
                    }
                }
        }
    }

    fun attachContext(context: Context) {
        val hadContext = appContext != null
        appContext = context.applicationContext
        if (!hadContext) {
            val current = _uiState.value.searchQuery.trim()
            viewModelScope.launch {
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
        viewModelScope.launch {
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
        val curatedGuides = if (ctx != null) {
            VerifiedMedicineGuideResolver.loadAllGuides(ctx)
        } else {
            emptyList()
        }
        val curatedItems = curatedGuides.map { it.toDrugSummary(isHindi) }
        val curatedIds = curatedItems.mapTo(HashSet()) { it.id }

        if (curatedItems.isNotEmpty()) {
            val initialThumbs = loadThumbnailsFor(ctx, curatedItems)
            _uiState.update {
                it.copy(
                    results = curatedItems,
                    verifiedGuideIds = curatedIds,
                    thumbnails = initialThumbs,
                    isLoading = false,
                    isEmpty = false,
                    errorType = null
                )
            }
        }

        val apiResult = repository.loadFeaturedDrugs()
        when (apiResult) {
            is DrugInfoSearchResult.Success -> {
                val combined = (curatedItems + apiResult.items).distinctBy { it.id }
                val thumbs = loadThumbnailsFor(ctx, combined)
                _uiState.update {
                    it.copy(
                        results = combined,
                        verifiedGuideIds = curatedIds,
                        thumbnails = thumbs,
                        isLoading = false,
                        isEmpty = combined.isEmpty(),
                        errorType = null
                    )
                }
            }
            is DrugInfoSearchResult.Empty -> {
                if (curatedItems.isEmpty()) {
                    _uiState.update {
                        it.copy(results = emptyList(), isLoading = false, isEmpty = true, errorType = null)
                    }
                }
            }
            is DrugInfoSearchResult.Error -> {
                if (curatedItems.isEmpty()) {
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
    }

    private suspend fun executeSearch(trimmedQuery: String) {
        val ctx = appContext
        val isHindi = AppLanguageManager.isHindi()
        val matchedGuides = if (ctx != null) {
            VerifiedMedicineGuideResolver.searchGuides(ctx, trimmedQuery)
        } else {
            emptyList()
        }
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
                val combined = (guideItems + apiResult.items).distinctBy { it.id }
                val thumbs = loadThumbnailsFor(ctx, combined)
                _uiState.update {
                    it.copy(
                        results = combined,
                        verifiedGuideIds = guideIds,
                        thumbnails = thumbs,
                        isLoading = false,
                        isEmpty = combined.isEmpty(),
                        errorType = null
                    )
                }
            }
            is DrugInfoSearchResult.Empty -> {
                if (guideItems.isNotEmpty()) {
                    val thumbs = loadThumbnailsFor(ctx, guideItems)
                    _uiState.update {
                        it.copy(
                            results = guideItems,
                            verifiedGuideIds = guideIds,
                            thumbnails = thumbs,
                            isLoading = false,
                            isEmpty = false,
                            errorType = null
                        )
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
                    val thumbs = loadThumbnailsFor(ctx, guideItems)
                    _uiState.update {
                        it.copy(
                            results = guideItems,
                            verifiedGuideIds = guideIds,
                            thumbnails = thumbs,
                            isLoading = false,
                            isEmpty = false,
                            errorType = null
                        )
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

    private suspend fun loadThumbnailsFor(
        ctx: Context?,
        items: List<DrugSummary>
    ): Map<String, Bitmap> {
        if (ctx == null || items.isEmpty()) return emptyMap()
        val result = LinkedHashMap<String, Bitmap>(items.size)
        for (item in items) {
            val bmp = MedicineImageResolver.loadBitmapForMedicine(
                context = ctx,
                brandName = item.brandName,
                genericName = item.genericName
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
