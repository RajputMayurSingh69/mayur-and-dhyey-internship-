package com.example.mayuranddhyeyinternshipproject.data.repository

import com.example.mayuranddhyeyinternshipproject.BuildConfig
import com.example.mayuranddhyeyinternshipproject.data.remote.OpenFdaApiClient
import com.example.mayuranddhyeyinternshipproject.data.remote.OpenFdaLabelItem
import com.example.mayuranddhyeyinternshipproject.data.remote.OpenFdaService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.util.Locale

data class DrugSummary(
    val id: String,
    val brandName: String,
    val genericName: String,
    val manufacturer: String,
    val dosageForm: String
)

data class DrugDetail(
    val id: String,
    val brandName: String,
    val genericName: String,
    val manufacturer: String,
    val dosageForm: String,
    val indicationsText: String,
    val dosageText: String,
    val adverseReactionsText: String = "",
    val warningsText: String = "",
    val whenToSeeDoctorText: String = "",
    val overdosageText: String = "",
    val doNotUseText: String = ""
)

sealed interface DrugDetailResult {
    data class Success(val detail: DrugDetail) : DrugDetailResult
    data object NotFound : DrugDetailResult
    data class Error(val type: DrugInfoErrorType, val message: String) : DrugDetailResult
}

enum class DrugInfoErrorType {
    NO_INTERNET,
    RATE_LIMIT,
    SERVER_ERROR
}

sealed interface DrugInfoSearchResult {
    data class Success(val items: List<DrugSummary>) : DrugInfoSearchResult
    data object Empty : DrugInfoSearchResult
    data class Error(val type: DrugInfoErrorType, val message: String) : DrugInfoSearchResult
}

/**
 * Anonymous repository fetching prescription drug labels from openFDA on Dispatchers.IO,
 * caching the last 20 search results in memory.
 */
class DrugInfoRepository(
    private val service: OpenFdaService = OpenFdaApiClient.service,
    private val apiKey: String = BuildConfig.OPENFDA_API_KEY,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    private val cacheLock = Any()
    private val memoryCache = object : LinkedHashMap<String, List<DrugSummary>>(MAX_CACHE_SIZE, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<DrugSummary>>?): Boolean {
            return size > MAX_CACHE_SIZE
        }
    }
    private val detailCache = object : LinkedHashMap<String, DrugDetail>(MAX_DETAIL_CACHE_SIZE, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, DrugDetail>?): Boolean {
            return size > MAX_DETAIL_CACHE_SIZE
        }
    }

    suspend fun searchDrugs(query: String): DrugInfoSearchResult = withContext(ioDispatcher) {
        val cleanQuery = query.trim().replace("\"", "")
        if (cleanQuery.isEmpty()) {
            return@withContext DrugInfoSearchResult.Success(emptyList())
        }

        val cacheKey = cleanQuery.lowercase(Locale.ROOT)
        synchronized(cacheLock) {
            memoryCache[cacheKey]
        }?.let { cached ->
            return@withContext if (cached.isEmpty()) {
                DrugInfoSearchResult.Empty
            } else {
                DrugInfoSearchResult.Success(cached)
            }
        }

        val optionalKey = apiKey.trim().takeIf { it.isNotEmpty() }
        val normalizedLower = cleanQuery.lowercase(Locale.ROOT)
        val synonym = QUERY_SYNONYMS[normalizedLower]
        val primarySearch = if (synonym != null) {
            "openfda.brand_name:\"$cleanQuery\" OR openfda.generic_name:\"$cleanQuery\" OR openfda.generic_name:\"$synonym\""
        } else {
            "openfda.brand_name:\"$cleanQuery\" OR openfda.generic_name:\"$cleanQuery\""
        }

        return@withContext executeSearchQuery(
            cacheKey = cacheKey,
            primarySearch = primarySearch,
            fallbackSearch = "\"$cleanQuery\"",
            optionalKey = optionalKey
        )
    }

    suspend fun loadFeaturedDrugs(): DrugInfoSearchResult = withContext(ioDispatcher) {
        synchronized(cacheLock) {
            memoryCache[FEATURED_CACHE_KEY]
        }?.let { cached ->
            return@withContext if (cached.isEmpty()) DrugInfoSearchResult.Empty else DrugInfoSearchResult.Success(cached)
        }

        val optionalKey = apiKey.trim().takeIf { it.isNotEmpty() }
        return@withContext executeSearchQuery(
            cacheKey = FEATURED_CACHE_KEY,
            primarySearch = FEATURED_QUERY,
            fallbackSearch = null,
            optionalKey = optionalKey
        )
    }

    private suspend fun executeSearchQuery(
        cacheKey: String,
        primarySearch: String,
        fallbackSearch: String?,
        optionalKey: String?
    ): DrugInfoSearchResult {
        return try {
            val response = try {
                service.searchDrugLabels(
                    search = primarySearch,
                    limit = DEFAULT_LIMIT,
                    apiKey = optionalKey
                )
            } catch (httpEx: HttpException) {
                if (httpEx.code() == 404 && fallbackSearch != null) {
                    service.searchDrugLabels(
                        search = fallbackSearch,
                        limit = DEFAULT_LIMIT,
                        apiKey = optionalKey
                    )
                } else {
                    throw httpEx
                }
            }

            val mapped = mapResults(response.results)
            synchronized(cacheLock) {
                memoryCache[cacheKey] = mapped
            }
            if (mapped.isEmpty()) {
                DrugInfoSearchResult.Empty
            } else {
                DrugInfoSearchResult.Success(mapped)
            }
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (httpEx: HttpException) {
            when (httpEx.code()) {
                404 -> {
                    synchronized(cacheLock) {
                        memoryCache[cacheKey] = emptyList()
                    }
                    DrugInfoSearchResult.Empty
                }
                429 -> DrugInfoSearchResult.Error(
                    type = DrugInfoErrorType.RATE_LIMIT,
                    message = FRIENDLY_RATE_LIMIT_MESSAGE
                )
                else -> DrugInfoSearchResult.Error(
                    type = DrugInfoErrorType.SERVER_ERROR,
                    message = FRIENDLY_SERVER_ERROR_MESSAGE
                )
            }
        } catch (_: IOException) {
            DrugInfoSearchResult.Error(
                type = DrugInfoErrorType.NO_INTERNET,
                message = FRIENDLY_NO_INTERNET_MESSAGE
            )
        } catch (_: Throwable) {
            DrugInfoSearchResult.Error(
                type = DrugInfoErrorType.SERVER_ERROR,
                message = FRIENDLY_SERVER_ERROR_MESSAGE
            )
        }
    }

    suspend fun getDrugDetail(medicineId: String): DrugDetailResult = withContext(ioDispatcher) {
        val cleanId = medicineId.trim().replace("\"", "")
        if (cleanId.isEmpty()) {
            return@withContext DrugDetailResult.NotFound
        }

        synchronized(cacheLock) {
            detailCache[cleanId]
        }?.let { cached ->
            return@withContext DrugDetailResult.Success(cached)
        }

        val optionalKey = apiKey.trim().takeIf { it.isNotEmpty() }
        return@withContext try {
            val response = service.searchDrugLabels(
                search = "id:\"$cleanId\" OR set_id:\"$cleanId\"",
                limit = 1,
                apiKey = optionalKey
            )
            val detail = mapResultsWithDetails(response.results).firstOrNull()
            if (detail == null) {
                DrugDetailResult.NotFound
            } else {
                synchronized(cacheLock) {
                    detailCache[cleanId] = detail
                }
                DrugDetailResult.Success(detail)
            }
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (httpEx: HttpException) {
            when (httpEx.code()) {
                404 -> DrugDetailResult.NotFound
                429 -> DrugDetailResult.Error(DrugInfoErrorType.RATE_LIMIT, FRIENDLY_RATE_LIMIT_MESSAGE)
                else -> DrugDetailResult.Error(DrugInfoErrorType.SERVER_ERROR, FRIENDLY_SERVER_ERROR_MESSAGE)
            }
        } catch (_: IOException) {
            DrugDetailResult.Error(DrugInfoErrorType.NO_INTERNET, FRIENDLY_NO_INTERNET_MESSAGE)
        } catch (_: Throwable) {
            DrugDetailResult.Error(DrugInfoErrorType.SERVER_ERROR, FRIENDLY_SERVER_ERROR_MESSAGE)
        }
    }

    private fun mapResults(items: List<OpenFdaLabelItem>): List<DrugSummary> {
        val details = mapResultsWithDetails(items)
        synchronized(cacheLock) {
            details.forEach { detail ->
                detailCache[detail.id] = detail
            }
        }
        return details.map { detail ->
            DrugSummary(
                id = detail.id,
                brandName = detail.brandName,
                genericName = detail.genericName,
                manufacturer = detail.manufacturer,
                dosageForm = detail.dosageForm
            )
        }
    }

    private fun mapResultsWithDetails(items: List<OpenFdaLabelItem>): List<DrugDetail> {
        val seenIds = HashSet<String>()
        val mapped = ArrayList<DrugDetail>(items.size)
        items.forEachIndexed { index, item ->
            val meta = item.openfda
            val rawBrand = meta?.brandName?.firstOrNull { it.isNotBlank() }?.trim()
            val rawGeneric = meta?.genericName?.firstOrNull { it.isNotBlank() }?.trim()
            if (rawBrand.isNullOrEmpty() && rawGeneric.isNullOrEmpty()) {
                return@forEachIndexed
            }

            val brandName = rawBrand ?: rawGeneric!!
            val genericName = rawGeneric ?: rawBrand!!
            val manufacturer = meta?.manufacturerName?.firstOrNull { it.isNotBlank() }?.trim()
                ?: defaultManufacturer()
            val dosageForm = meta?.dosageForm?.firstOrNull { it.isNotBlank() }?.trim()
                ?: meta?.route?.firstOrNull { it.isNotBlank() }?.trim()
                ?: defaultDosageForm()

            val baseId = item.id?.takeIf { it.isNotBlank() }
                ?: item.setId?.takeIf { it.isNotBlank() }
                ?: "${brandName.lowercase(Locale.ROOT)}_${index}"
            val uniqueId = if (seenIds.add(baseId)) baseId else "${baseId}_$index"

            val rawIndications = item.indicationsAndUsage
                ?.filter { it.isNotBlank() }
                ?.takeIf { it.isNotEmpty() }
                ?: item.purpose?.filter { it.isNotBlank() }
                ?: emptyList()
            val rawDosage = item.dosageAndAdministration
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            val rawAdverseReactions = item.adverseReactions
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            val rawWarnings = item.warnings
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            val rawDoNotUse = item.doNotUse
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            val rawOverdosage = item.overdosage
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            val rawWhenToSeeDoctor = item.whenUsing
                ?.filter { it.isNotBlank() }
                ?.takeIf { it.isNotEmpty() }
                ?: item.precautions?.filter { it.isNotBlank() }
                ?: emptyList()

            mapped.add(
                DrugDetail(
                    id = uniqueId,
                    brandName = brandName,
                    genericName = genericName,
                    manufacturer = manufacturer,
                    dosageForm = dosageForm,
                    indicationsText = cleanLabelText(rawIndications),
                    dosageText = cleanLabelText(rawDosage),
                    adverseReactionsText = cleanLabelText(rawAdverseReactions),
                    warningsText = cleanLabelText(rawWarnings),
                    whenToSeeDoctorText = cleanLabelText(rawWhenToSeeDoctor),
                    overdosageText = cleanLabelText(rawOverdosage),
                    doNotUseText = cleanLabelText(rawDoNotUse)
                )
            )
        }
        return mapped
    }

    private fun cleanLabelText(sections: List<String>): String {
        if (sections.isEmpty()) return ""
        return sections
            .joinToString("\n\n") { it.trim() }
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    companion object {
        const val MAX_CACHE_SIZE = 20
        const val MAX_DETAIL_CACHE_SIZE = 60
        const val DEFAULT_LIMIT = 10
        private const val FEATURED_CACHE_KEY = "__featured_medicines__"
        private const val FEATURED_QUERY =
            "openfda.generic_name:\"ACETAMINOPHEN\" OR openfda.generic_name:\"IBUPROFEN\" OR openfda.generic_name:\"AMOXICILLIN\" OR openfda.generic_name:\"CETIRIZINE HYDROCHLORIDE\""
        private val QUERY_SYNONYMS = mapOf(
            "paracetamol" to "ACETAMINOPHEN",
            "dolo" to "ACETAMINOPHEN",
            "crocin" to "ACETAMINOPHEN",
            "calpol" to "ACETAMINOPHEN",
            "salbutamol" to "ALBUTEROL",
            "asthalin" to "ALBUTEROL",
            "pan40" to "PANTOPRAZOLE",
            "pantocid" to "PANTOPRAZOLE",
            "ecosprin" to "ASPIRIN",
            "glycomet" to "METFORMIN",
            "cetcip" to "CETIRIZINE",
            "azithral" to "AZITHROMYCIN"
        )
        const val DEFAULT_MANUFACTURER = "Unknown manufacturer"
        const val DEFAULT_DOSAGE_FORM = "Drug label"
        fun defaultManufacturer(): String = AppLanguageManager.tr(DEFAULT_MANUFACTURER, "अज्ञात निर्माता")
        fun defaultDosageForm(): String = AppLanguageManager.tr(DEFAULT_DOSAGE_FORM, "दवा लेबल")
        const val FRIENDLY_NO_INTERNET_MESSAGE =
            "No internet connection. Please check your network and try again."
        const val FRIENDLY_RATE_LIMIT_MESSAGE =
            "Too many requests right now. Please try again shortly."
        const val FRIENDLY_SERVER_ERROR_MESSAGE =
            "Unable to load medicine information right now. Please try again later."
    }
}

object DrugInfoRepositoryProvider {
    val instance: DrugInfoRepository by lazy { DrugInfoRepository() }
}
