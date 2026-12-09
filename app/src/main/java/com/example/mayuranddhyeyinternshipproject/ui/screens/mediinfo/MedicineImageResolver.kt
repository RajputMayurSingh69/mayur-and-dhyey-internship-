package com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Resolves owner-provided local medicine photos mapped inside assets/medicine_images.json
 * and stored under assets/medicine_images/. Returns null when no image is mapped or present.
 */
object MedicineImageResolver {

    private const val MAPPING_ASSET_FILE = "medicine_images.json"
    private const val IMAGES_ASSET_FOLDER = "medicine_images"

    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private val mapType = Types.newParameterizedType(
        Map::class.java,
        String::class.java,
        String::class.java
    )
    private val mapAdapter by lazy { moshi.adapter<Map<String, String>>(mapType) }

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

    suspend fun loadBitmapForMedicine(
        context: Context,
        brandName: String,
        genericName: String
    ): Bitmap? = withContext(Dispatchers.IO) {
        val assetManager = context.assets
        val jsonText = try {
            assetManager.open(MAPPING_ASSET_FILE).bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            return@withContext null
        }

        val fileName = findMappedFileName(jsonText, brandName, genericName) ?: return@withContext null
        val sanitizedFileName = fileName.removePrefix("$IMAGES_ASSET_FOLDER/").trimStart('/')
        if (sanitizedFileName.isEmpty() || sanitizedFileName.contains("..")) {
            return@withContext null
        }

        return@withContext try {
            assetManager.open("$IMAGES_ASSET_FOLDER/$sanitizedFileName").use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } catch (_: Exception) {
            null
        }
    }
}
