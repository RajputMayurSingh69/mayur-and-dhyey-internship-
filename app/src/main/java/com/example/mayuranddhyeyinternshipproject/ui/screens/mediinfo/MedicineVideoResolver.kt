package com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class MedicineVideoItem(
    val title: String,
    val youtubeId: String,
    val titleHi: String = "",
    val channel: String = ""
) {
    fun localizedTitle(isHindi: Boolean): String =
        if (isHindi && titleHi.isNotBlank()) titleHi else title
}

/**
 * Loads owner-reviewed YouTube video links from assets/medicine_videos.json.
 * Strictly validates 11-char YouTube IDs before returning entries and ignores invalid items.
 */
object MedicineVideoResolver {

    private const val VIDEOS_ASSET_FILE = "medicine_videos.json"
    private const val YOUTUBE_BASE_URL = "https://www.youtube.com/watch?v="
    private val YOUTUBE_ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")

    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private val rawMapType = Types.newParameterizedType(
        Map::class.java,
        String::class.java,
        Any::class.java
    )
    private val rawMapAdapter by lazy { moshi.adapter<Map<String, Any>>(rawMapType) }

    fun isValidYouTubeId(youtubeId: String): Boolean {
        return YOUTUBE_ID_REGEX.matches(youtubeId.trim())
    }

    fun buildYouTubeWatchUrl(youtubeId: String): String? {
        val cleanId = youtubeId.trim()
        if (!isValidYouTubeId(cleanId)) return null
        return "$YOUTUBE_BASE_URL$cleanId"
    }

    internal fun findVideosForMedicine(
        mappingJson: String,
        brandName: String,
        genericName: String
    ): List<MedicineVideoItem> {
        val parsedMap = parseVideosMap(mappingJson)
        if (parsedMap.isEmpty()) return emptyList()

        val candidates = listOf(
            MedicineImageResolver.normalizeMedicineKey(brandName),
            MedicineImageResolver.normalizeMedicineKey(genericName)
        ).filter { it.isNotEmpty() }.distinct()

        for (key in candidates) {
            val entries = parsedMap[key]
            if (!entries.isNullOrEmpty()) {
                return entries
            }
        }

        val sortedKeys = parsedMap.keys
            .filter { it.length >= 4 }
            .sortedByDescending { it.length }
        for (candidate in candidates) {
            val matchedKey = sortedKeys.firstOrNull { key -> candidate.contains(key) }
            if (matchedKey != null) {
                return parsedMap[matchedKey].orEmpty()
            }
        }
        return emptyList()
    }

    internal fun parseVideosMap(mappingJson: String): Map<String, List<MedicineVideoItem>> {
        val trimmed = mappingJson.trim()
        if (trimmed.isEmpty()) return emptyMap()

        return try {
            val rawMap = rawMapAdapter.fromJson(trimmed).orEmpty()
            val result = LinkedHashMap<String, List<MedicineVideoItem>>(rawMap.size)
            for ((rawKey, rawValue) in rawMap) {
                if (rawKey.startsWith("_")) continue
                val normalizedKey = MedicineImageResolver.normalizeMedicineKey(rawKey)
                if (normalizedKey.isEmpty()) continue
                val listValue = rawValue as? List<*> ?: continue

                val validItems = listValue.mapNotNull { entry ->
                    val entryMap = entry as? Map<*, *> ?: return@mapNotNull null
                    val title = (entryMap["title"] as? String)?.trim().orEmpty()
                    val titleHi = (entryMap["titleHi"] as? String)?.trim().orEmpty()
                    val channel = (entryMap["channel"] as? String)?.trim().orEmpty()
                    val youtubeId = (entryMap["youtubeId"] as? String)?.trim().orEmpty()
                    if (title.isEmpty() || !isValidYouTubeId(youtubeId)) {
                        null
                    } else {
                        MedicineVideoItem(
                            title = title,
                            youtubeId = youtubeId,
                            titleHi = titleHi,
                            channel = channel
                        )
                    }
                }
                if (validItems.isNotEmpty()) {
                    result[normalizedKey] = validItems
                }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    suspend fun loadVideosForMedicine(
        context: Context,
        brandName: String,
        genericName: String
    ): List<MedicineVideoItem> = withContext(Dispatchers.IO) {
        val jsonText = try {
            context.assets.open(VIDEOS_ASSET_FILE).bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            return@withContext emptyList()
        }
        findVideosForMedicine(
            mappingJson = jsonText,
            brandName = brandName,
            genericName = genericName
        )
    }
}
