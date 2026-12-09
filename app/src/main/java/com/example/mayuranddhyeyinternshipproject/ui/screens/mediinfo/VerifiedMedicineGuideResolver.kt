package com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo

import android.content.Context
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugDetail
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugSummary
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@JsonClass(generateAdapter = true)
data class VerifiedMedicineGuide(
    val id: String,
    val keys: List<String> = emptyList(),
    val displayName: String,
    val displayNameHi: String = "",
    val genericName: String,
    val dosageFormEn: String,
    val dosageFormHi: String = "",
    val categoryEn: String,
    val categoryHi: String = "",
    val commonBrands: String = "",
    val properUseEn: String,
    val properUseHi: String = "",
    val overdoseDamageEn: String,
    val overdoseDamageHi: String = "",
    val sideEffectsEn: String,
    val sideEffectsHi: String = "",
    val sources: String = "NHS • MedlinePlus • Mayo Clinic • FDA"
) {
    fun localizedDisplayName(isHindi: Boolean): String =
        if (isHindi && displayNameHi.isNotBlank()) displayNameHi else displayName

    fun localizedCategory(isHindi: Boolean): String =
        if (isHindi && categoryHi.isNotBlank()) categoryHi else categoryEn

    fun localizedDosageForm(isHindi: Boolean): String =
        if (isHindi && dosageFormHi.isNotBlank()) dosageFormHi else dosageFormEn

    fun localizedProperUse(isHindi: Boolean): String =
        if (isHindi && properUseHi.isNotBlank()) properUseHi else properUseEn

    fun localizedOverdoseDamage(isHindi: Boolean): String =
        if (isHindi && overdoseDamageHi.isNotBlank()) overdoseDamageHi else overdoseDamageEn

    fun localizedSideEffects(isHindi: Boolean): String =
        if (isHindi && sideEffectsHi.isNotBlank()) sideEffectsHi else sideEffectsEn

    fun toDrugSummary(isHindi: Boolean): DrugSummary = DrugSummary(
        id = id,
        brandName = localizedDisplayName(isHindi),
        genericName = genericName,
        manufacturer = localizedCategory(isHindi),
        dosageForm = localizedDosageForm(isHindi)
    )

    fun toFallbackDrugDetail(isHindi: Boolean): DrugDetail = DrugDetail(
        id = id,
        brandName = localizedDisplayName(isHindi),
        genericName = genericName,
        manufacturer = sources,
        dosageForm = localizedDosageForm(isHindi),
        indicationsText = localizedCategory(isHindi),
        dosageText = localizedProperUse(isHindi),
        adverseReactionsText = localizedSideEffects(isHindi),
        warningsText = "",
        whenToSeeDoctorText = "",
        overdosageText = localizedOverdoseDamage(isHindi)
    )
}

/**
 * Loads curated, verified medicine usage, overdose-risk, and side-effect guides
 * compiled from NHS, MedlinePlus, Mayo Clinic, and FDA references in assets/medicine_verified_guides.json.
 */
object VerifiedMedicineGuideResolver {

    private const val ASSET_FILE = "medicine_verified_guides.json"
    const val GUIDE_ID_PREFIX = "guide_"

    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private val listType = Types.newParameterizedType(List::class.java, VerifiedMedicineGuide::class.java)
    private val listAdapter by lazy { moshi.adapter<List<VerifiedMedicineGuide>>(listType) }

    @Volatile
    private var cachedGuides: List<VerifiedMedicineGuide>? = null

    internal fun parseGuidesJson(jsonText: String): List<VerifiedMedicineGuide> {
        val trimmed = jsonText.trim()
        if (trimmed.isEmpty()) return emptyList()
        return try {
            listAdapter.fromJson(trimmed).orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun loadAllGuides(context: Context): List<VerifiedMedicineGuide> {
        cachedGuides?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedGuides?.let { return@withContext it }
            val json = try {
                context.applicationContext.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
            } catch (_: Exception) {
                ""
            }
            parseGuidesJson(json).also { loaded ->
                if (loaded.isNotEmpty()) {
                    cachedGuides = loaded
                }
            }
        }
    }

    internal fun matchGuidesInList(guides: List<VerifiedMedicineGuide>, query: String): List<VerifiedMedicineGuide> {
        val clean = MedicineImageResolver.normalizeMedicineKey(query)
        if (clean.isEmpty()) return guides
        return guides.filter { guide ->
            val nameKey = MedicineImageResolver.normalizeMedicineKey(guide.displayName)
            val genericKey = MedicineImageResolver.normalizeMedicineKey(guide.genericName)
            val brandsKey = MedicineImageResolver.normalizeMedicineKey(guide.commonBrands)
            val catKey = MedicineImageResolver.normalizeMedicineKey(guide.categoryEn)
            guide.keys.any { k ->
                val normK = MedicineImageResolver.normalizeMedicineKey(k)
                normK.contains(clean) || (clean.length >= 4 && clean.contains(normK))
            } ||
                nameKey.contains(clean) ||
                genericKey.contains(clean) ||
                brandsKey.contains(clean) ||
                catKey.contains(clean)
        }
    }

    internal fun findBestMatchInList(
        guides: List<VerifiedMedicineGuide>,
        brandName: String,
        genericName: String
    ): VerifiedMedicineGuide? {
        val candidates = listOf(
            MedicineImageResolver.normalizeMedicineKey(brandName),
            MedicineImageResolver.normalizeMedicineKey(genericName)
        ).filter { it.isNotEmpty() }

        var bestGuide: VerifiedMedicineGuide? = null
        var bestKeyLen = 0
        for (guide in guides) {
            for (rawKey in guide.keys) {
                val key = MedicineImageResolver.normalizeMedicineKey(rawKey)
                if (key.length < 4) continue
                for (candidate in candidates) {
                    if (candidate == key) return guide
                    if (candidate.contains(key) && key.length > bestKeyLen) {
                        bestGuide = guide
                        bestKeyLen = key.length
                    }
                }
            }
        }
        return bestGuide
    }

    suspend fun searchGuides(context: Context, query: String): List<VerifiedMedicineGuide> {
        val guides = loadAllGuides(context)
        return matchGuidesInList(guides, query)
    }

    suspend fun findById(context: Context, id: String): VerifiedMedicineGuide? {
        val guides = loadAllGuides(context)
        return guides.firstOrNull { it.id == id }
    }

    suspend fun findForMedicine(
        context: Context,
        brandName: String,
        genericName: String
    ): VerifiedMedicineGuide? {
        val guides = loadAllGuides(context)
        return findBestMatchInList(guides, brandName, genericName)
    }
}
