package com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Resolves owner-provided local medicine photos mapped inside assets/medicine_images.json
 * and stored under assets/medicine_images/. Uses bounded LruCache + two-pass inSampleSize
 * downsampling on Dispatchers.IO so lists scroll smoothly without memory bloat.
 */
object MedicineImageResolver {

    private const val MAPPING_ASSET_FILE = "medicine_images.json"
    private const val IMAGES_ASSET_FOLDER = "medicine_images"
    const val THUMBNAIL_MAX_PX = 160
    const val HERO_MAX_PX = 480

    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private val mapType = Types.newParameterizedType(
        Map::class.java,
        String::class.java,
        String::class.java
    )
    private val mapAdapter by lazy { moshi.adapter<Map<String, String>>(mapType) }

    // Bounded in-memory LRU cache (1/8th heap clamped between 4 MB and 16 MB).
    private val bitmapCache: LruCache<String, Bitmap> by lazy {
        val maxKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        val cacheSizeKb = (maxKb / 8).coerceIn(4 * 1024, 16 * 1024)
        object : LruCache<String, Bitmap>(cacheSizeKb) {
            override fun sizeOf(key: String, value: Bitmap): Int {
                return (value.byteCount / 1024).coerceAtLeast(1)
            }
        }
    }

    @Volatile
    private var cachedMappingJson: String? = null

    fun normalizeMedicineKey(name: String): String {
        return name.trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("\\s+"), "")
    }

    internal fun findMappedFileName(
        mappingJson: String,
        brandName: String,
        genericName: String
    ): String? {
        val rawMap = parseMappingJson(mappingJson)
        if (rawMap.isEmpty()) return null

        val normalizedMap = rawMap.entries.associate { (k, v) ->
            normalizeMedicineKey(k) to v.trim()
        }

        val candidates = listOf(
            normalizeMedicineKey(brandName),
            normalizeMedicineKey(genericName)
        ).filter { it.isNotEmpty() }

        for (candidate in candidates) {
            val file = normalizedMap[candidate]
            if (!file.isNullOrEmpty()) return file
        }

        val sortedKeys = normalizedMap.keys
            .filter { it.length >= 4 }
            .sortedByDescending { it.length }
        for (candidate in candidates) {
            val matchedKey = sortedKeys.firstOrNull { key -> candidate.contains(key) }
            if (matchedKey != null) {
                return normalizedMap[matchedKey]
            }
        }
        return null
    }

    internal fun parseMappingJson(mappingJson: String): Map<String, String> {
        val trimmed = mappingJson.trim()
        if (trimmed.isEmpty()) return emptyMap()
        return try {
            val parsed = mapAdapter.fromJson(trimmed).orEmpty()
            parsed.entries
                .mapNotNull { (key, value) ->
                    val cleanKey = key.trim()
                    val cleanValue = value.trim()
                    if (cleanKey.isNotEmpty() && cleanValue.isNotEmpty()) {
                        cleanKey to cleanValue
                    } else {
                        null
                    }
                }
                .toMap()
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun computeInSampleSize(rawWidth: Int, rawHeight: Int, maxSizePx: Int): Int {
        var inSampleSize = 1
        if (rawHeight > maxSizePx || rawWidth > maxSizePx) {
            val halfHeight = rawHeight / 2
            val halfWidth = rawWidth / 2
            while ((halfHeight / inSampleSize) >= maxSizePx && (halfWidth / inSampleSize) >= maxSizePx) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    suspend fun loadBitmapForMedicine(
        context: Context,
        brandName: String,
        genericName: String,
        maxSizePx: Int = HERO_MAX_PX
    ): Bitmap? = withContext(Dispatchers.IO) {
        val assetManager = context.assets
        val jsonText = cachedMappingJson ?: try {
            assetManager.open(MAPPING_ASSET_FILE).bufferedReader().use { it.readText() }
                .also { if (it.isNotBlank()) cachedMappingJson = it }
        } catch (_: Exception) {
            return@withContext null
        }

        val fileName = findMappedFileName(jsonText, brandName, genericName) ?: return@withContext null
        val sanitizedFileName = fileName.removePrefix("$IMAGES_ASSET_FOLDER/").trimStart('/')
        if (sanitizedFileName.isEmpty() || sanitizedFileName.contains("..")) {
            return@withContext null
        }

        val safeMaxPx = maxSizePx.coerceIn(64, 1024)
        val cacheKey = "$sanitizedFileName@$safeMaxPx"
        bitmapCache.get(cacheKey)?.let { if (!it.isRecycled) return@withContext it }

        val assetPath = "$IMAGES_ASSET_FOLDER/$sanitizedFileName"
        return@withContext try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            assetManager.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = computeInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, safeMaxPx)
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            assetManager.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)?.also { decoded ->
                    bitmapCache.put(cacheKey, decoded)
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}
