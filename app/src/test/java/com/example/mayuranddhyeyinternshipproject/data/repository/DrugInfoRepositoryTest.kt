package com.example.mayuranddhyeyinternshipproject.data.repository

import com.example.mayuranddhyeyinternshipproject.data.remote.OpenFdaLabelItem
import com.example.mayuranddhyeyinternshipproject.data.remote.OpenFdaLabelResponse
import com.example.mayuranddhyeyinternshipproject.data.remote.OpenFdaMetadata
import com.example.mayuranddhyeyinternshipproject.data.remote.OpenFdaService
import com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo.MediInfoTextFormatter
import com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo.MedicineImageResolver
import com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo.MedicineVideoResolver
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.UnknownHostException

class DrugInfoRepositoryTest {

    private fun httpException(code: Int): HttpException {
        val body = "{}".toResponseBody("application/json".toMediaType())
        return HttpException(Response.error<Any>(code, body))
    }

    @Test
    fun blankQueryDoesNotCallApiAndReturnsEmptyList() = runTest {
        var called = false
        val fakeService = object : OpenFdaService {
            override suspend fun searchDrugLabels(search: String, limit: Int, apiKey: String?): OpenFdaLabelResponse {
                called = true
                return OpenFdaLabelResponse()
            }
        }
        val repo = DrugInfoRepository(fakeService, apiKey = "", ioDispatcher = StandardTestDispatcher(testScheduler))
        val result = repo.searchDrugs("   ")
        assertTrue(result is DrugInfoSearchResult.Success && result.items.isEmpty())
        assertEquals(false, called)
    }

    @Test
    fun brandOrGenericSearchMapsFieldsAndOmitsEmptyApiKey() = runTest {
        var capturedApiKey: String? = "initial"
        val fakeService = object : OpenFdaService {
            override suspend fun searchDrugLabels(search: String, limit: Int, apiKey: String?): OpenFdaLabelResponse {
                capturedApiKey = apiKey
                return OpenFdaLabelResponse(
                    results = listOf(
                        OpenFdaLabelItem(
                            id = "id-1",
                            openfda = OpenFdaMetadata(
                                brandName = listOf("Advil"),
                                genericName = listOf("IBUPROFEN"),
                                manufacturerName = listOf("Haleon"),
                                dosageForm = listOf("TABLET")
                            )
                        )
                    )
                )
            }
        }

        val repo = DrugInfoRepository(fakeService, apiKey = "   ", ioDispatcher = StandardTestDispatcher(testScheduler))
        val result = repo.searchDrugs("ibuprofen")

        assertNull(capturedApiKey)
        assertTrue(result is DrugInfoSearchResult.Success)
        val item = (result as DrugInfoSearchResult.Success).items.single()
        assertEquals("id-1", item.id)
        assertEquals("Advil", item.brandName)
        assertEquals("IBUPROFEN", item.genericName)
        assertEquals("Haleon", item.manufacturer)
        assertEquals("TABLET", item.dosageForm)
    }

    @Test
    fun optionalApiKeyIsPassedWhenPresentAndFallbackHandles404Synonym() = runTest {
        var calls = 0
        var lastKey: String? = null
        val fakeService = object : OpenFdaService {
            override suspend fun searchDrugLabels(search: String, limit: Int, apiKey: String?): OpenFdaLabelResponse {
                calls++
                lastKey = apiKey
                if (calls == 1) throw httpException(404)
                return OpenFdaLabelResponse(
                    results = listOf(
                        OpenFdaLabelItem(
                            setId = "set-para-1",
                            openfda = OpenFdaMetadata(
                                brandName = listOf("Regular Strength Pain Relief"),
                                genericName = listOf("ACETAMINOPHEN"),
                                manufacturerName = listOf("Belmora LLC"),
                                route = listOf("ORAL")
                            )
                        )
                    )
                )
            }
        }

        val repo = DrugInfoRepository(fakeService, apiKey = "my_secret_key", ioDispatcher = StandardTestDispatcher(testScheduler))
        val result = repo.searchDrugs("paracetamol")

        assertEquals(2, calls)
        assertEquals("my_secret_key", lastKey)
        assertTrue(result is DrugInfoSearchResult.Success)
        val item = (result as DrugInfoSearchResult.Success).items.single()
        assertEquals("set-para-1", item.id)
        assertEquals("ORAL", item.dosageForm)
    }

    @Test
    fun notFoundReturnsEmptyState() = runTest {
        val fakeService = object : OpenFdaService {
            override suspend fun searchDrugLabels(search: String, limit: Int, apiKey: String?): OpenFdaLabelResponse {
                throw httpException(404)
            }
        }
        val repo = DrugInfoRepository(fakeService, apiKey = "", ioDispatcher = StandardTestDispatcher(testScheduler))
        val result = repo.searchDrugs("xyzabc123")
        assertEquals(DrugInfoSearchResult.Empty, result)
    }

    @Test
    fun noInternetAndRateLimitReturnFriendlyErrorsWithoutRawExceptionText() = runTest {
        val offlineService = object : OpenFdaService {
            override suspend fun searchDrugLabels(search: String, limit: Int, apiKey: String?): OpenFdaLabelResponse {
                throw UnknownHostException("Unable to resolve host api.fda.gov")
            }
        }
        val offlineRepo = DrugInfoRepository(offlineService, apiKey = "", ioDispatcher = StandardTestDispatcher(testScheduler))
        val offlineResult = offlineRepo.searchDrugs("ibuprofen")
        assertTrue(offlineResult is DrugInfoSearchResult.Error)
        assertEquals(DrugInfoErrorType.NO_INTERNET, (offlineResult as DrugInfoSearchResult.Error).type)
        assertEquals(false, offlineResult.message.contains("UnknownHostException"))

        val rateLimitedService = object : OpenFdaService {
            override suspend fun searchDrugLabels(search: String, limit: Int, apiKey: String?): OpenFdaLabelResponse {
                throw httpException(429)
            }
        }
        val rateRepo = DrugInfoRepository(rateLimitedService, apiKey = "", ioDispatcher = StandardTestDispatcher(testScheduler))
        val rateResult = rateRepo.searchDrugs("ibuprofen")
        assertTrue(rateResult is DrugInfoSearchResult.Error)
        assertEquals(DrugInfoErrorType.RATE_LIMIT, (rateResult as DrugInfoSearchResult.Error).type)
    }

    @Test
    fun memoryCacheStoresUpToTwentyRecentQueries() = runTest {
        var networkCalls = 0
        val fakeService = object : OpenFdaService {
            override suspend fun searchDrugLabels(search: String, limit: Int, apiKey: String?): OpenFdaLabelResponse {
                networkCalls++
                return OpenFdaLabelResponse(
                    results = listOf(
                        OpenFdaLabelItem(
                            id = "id-$networkCalls",
                            openfda = OpenFdaMetadata(brandName = listOf("Drug$networkCalls"))
                        )
                    )
                )
            }
        }

        val repo = DrugInfoRepository(fakeService, apiKey = "", ioDispatcher = StandardTestDispatcher(testScheduler))

        // Cache 20 distinct queries
        for (i in 1..20) {
            repo.searchDrugs("med$i")
        }
        assertEquals(20, networkCalls)

        // Repeating med2 hits cache (no extra network call) and refreshes med2's recency
        repo.searchDrugs("med2")
        assertEquals(20, networkCalls)

        // Adding 21st query evicts oldest (med1)
        repo.searchDrugs("med21")
        assertEquals(21, networkCalls)

        // med2 should still be cached
        repo.searchDrugs("med2")
        assertEquals(21, networkCalls)

        // med1 was evicted so it triggers a new network call
        repo.searchDrugs("med1")
        assertEquals(22, networkCalls)
    }

    @Test
    fun getDrugDetailUsesCacheAfterSearchAndMapsIndicationsAndDosage() = runTest {
        var calls = 0
        val fakeService = object : OpenFdaService {
            override suspend fun searchDrugLabels(search: String, limit: Int, apiKey: String?): OpenFdaLabelResponse {
                calls++
                return OpenFdaLabelResponse(
                    results = listOf(
                        OpenFdaLabelItem(
                            id = "detail-id-1",
                            indicationsAndUsage = listOf("Used for temporary relief of fever."),
                            dosageAndAdministration = listOf("Take 1 tablet every 6 hours. Do not exceed 4 doses in 24 hours."),
                            openfda = OpenFdaMetadata(
                                brandName = listOf("FeverRelief"),
                                genericName = listOf("ACETAMINOPHEN"),
                                manufacturerName = listOf("Acme Pharma"),
                                dosageForm = listOf("TABLET")
                            )
                        )
                    )
                )
            }
        }

        val repo = DrugInfoRepository(fakeService, apiKey = "", ioDispatcher = StandardTestDispatcher(testScheduler))
        repo.searchDrugs("FeverRelief")
        val detailResult = repo.getDrugDetail("detail-id-1")

        // Served directly from detailCache without extra network call
        assertEquals(1, calls)
        assertTrue(detailResult is DrugDetailResult.Success)
        val detail = (detailResult as DrugDetailResult.Success).detail
        assertEquals("Used for temporary relief of fever.", detail.indicationsText)
        assertEquals(
            "Take 1 tablet every 6 hours. Do not exceed 4 doses in 24 hours.",
            detail.dosageText
        )
    }

    @Test
    fun medicineImageMappingNormalizationAnd500CharPreviewFormatting() {
        assertEquals("paracetamol500mg", MedicineImageResolver.normalizeMedicineKey("  Paracetamol 500mg "))

        val json = """{"paracetamol500mg": "para.png", "Ibuprofen": "ibu.jpg"}"""
        assertEquals(
            "para.png",
            MedicineImageResolver.findMappedFileName(json, "Paracetamol 500mg", "ACETAMINOPHEN")
        )
        assertEquals(
            "ibu.jpg",
            MedicineImageResolver.findMappedFileName(json, "Advil", "Ibuprofen")
        )
        assertNull(
            MedicineImageResolver.findMappedFileName(json, "UnknownBrand", "UnknownGeneric")
        )

        val shortResult = MediInfoTextFormatter.preview500("Short label text.")
        assertEquals("Short label text.", shortResult.first)
        assertEquals(false, shortResult.second)

        val longText = "A".repeat(650)
        val longResult = MediInfoTextFormatter.preview500(longText)
        assertTrue(longResult.second)
        assertTrue(longResult.first.length <= 501)

        val bullets = MediInfoTextFormatter.formatDosageAsBullets("First instruction.\nSecond instruction.")
        assertTrue(bullets.contains("• First instruction."))
        assertTrue(bullets.contains("• Second instruction."))
    }

    @Test
    fun safetyFieldsExtractProperlyAnd400CharPreviewTruncates() = runTest {
        val fakeService = object : OpenFdaService {
            override suspend fun searchDrugLabels(search: String, limit: Int, apiKey: String?): OpenFdaLabelResponse {
                return OpenFdaLabelResponse(
                    results = listOf(
                        OpenFdaLabelItem(
                            id = "safe-1",
                            adverseReactions = listOf("Nausea, mild stomach upset."),
                            warnings = null,
                            whenUsing = null,
                            precautions = listOf("Talk to your doctor if fever lasts > 3 days."),
                            openfda = OpenFdaMetadata(
                                brandName = listOf("Paracetamol Plus"),
                                genericName = listOf("ACETAMINOPHEN")
                            )
                        )
                    )
                )
            }
        }

        val repo = DrugInfoRepository(fakeService, apiKey = "", ioDispatcher = StandardTestDispatcher(testScheduler))
        repo.searchDrugs("Paracetamol")
        val detail = (repo.getDrugDetail("safe-1") as DrugDetailResult.Success).detail

        assertEquals("Nausea, mild stomach upset.", detail.adverseReactionsText)
        assertEquals("", detail.warningsText)
        assertEquals("Talk to your doctor if fever lasts > 3 days.", detail.whenToSeeDoctorText)

        val longSafety = "W".repeat(520)
        val preview400 = MediInfoTextFormatter.previewChars(
            longSafety,
            MediInfoTextFormatter.EXPANDABLE_SECTION_PREVIEW_CHARS
        )
        assertTrue(preview400.second)
        assertTrue(preview400.first.length <= 401)
    }

    @Test
    fun youtubeVideoValidationAndMappingFiltersInvalidIdsAndSupportsLists() {
        assertTrue(MedicineVideoResolver.isValidYouTubeId("dQw4w9WgXcQ"))
        assertTrue(MedicineVideoResolver.isValidYouTubeId("aB_12-cD34E"))
        assertEquals(false, MedicineVideoResolver.isValidYouTubeId("VIDEO_ID_HERE"))
        assertEquals(false, MedicineVideoResolver.isValidYouTubeId("short"))
        assertEquals(false, MedicineVideoResolver.isValidYouTubeId("too_long_1234"))
        assertEquals(false, MedicineVideoResolver.isValidYouTubeId("abc?v=12345"))

        assertEquals(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            MedicineVideoResolver.buildYouTubeWatchUrl("dQw4w9WgXcQ")
        )
        assertNull(MedicineVideoResolver.buildYouTubeWatchUrl("VIDEO_ID_HERE"))

        val json = """
            {
              "_comment": "Owner will replace the placeholder IDs with real, reviewed videos.",
              "Paracetamol 500mg": [
                { "title": "Valid Video 1", "youtubeId": "aB_12-cD34E" },
                { "title": "Bad Placeholder", "youtubeId": "VIDEO_ID_HERE" },
                { "title": "Valid Video 2", "youtubeId": "Z9y8X7w6V5u" }
              ],
              "ibuprofen": [
                { "title": "Invalid Only", "youtubeId": "bad_id" }
              ]
            }
        """.trimIndent()

        val paraVideos = MedicineVideoResolver.findVideosForMedicine(json, "Paracetamol 500mg", "ACETAMINOPHEN")
        assertEquals(2, paraVideos.size)
        assertEquals("Valid Video 1", paraVideos[0].title)
        assertEquals("Z9y8X7w6V5u", paraVideos[1].youtubeId)

        val ibuVideos = MedicineVideoResolver.findVideosForMedicine(json, "Advil", "Ibuprofen")
        assertTrue(ibuVideos.isEmpty())

        val missingVideos = MedicineVideoResolver.findVideosForMedicine(json, "Metformin", "Metformin")
        assertTrue(missingVideos.isEmpty())
    }

    @Test
    fun loadFeaturedDrugsCachesResultsAndParacetamolIncludesAcetaminophenSynonym() = runTest {
        var calls = 0
        var lastQuery = ""
        val fakeService = object : OpenFdaService {
            override suspend fun searchDrugLabels(search: String, limit: Int, apiKey: String?): OpenFdaLabelResponse {
                calls++
                lastQuery = search
                return OpenFdaLabelResponse(
                    results = listOf(
                        OpenFdaLabelItem(
                            id = "feat-1",
                            openfda = OpenFdaMetadata(
                                brandName = listOf("Acetaminophen"),
                                genericName = listOf("ACETAMINOPHEN")
                            )
                        )
                    )
                )
            }
        }

        val repo = DrugInfoRepository(fakeService, apiKey = "", ioDispatcher = StandardTestDispatcher(testScheduler))
        val featured1 = repo.loadFeaturedDrugs()
        val featured2 = repo.loadFeaturedDrugs()

        assertTrue(featured1 is DrugInfoSearchResult.Success)
        assertTrue(featured2 is DrugInfoSearchResult.Success)
        assertEquals(1, calls)

        repo.searchDrugs("paracetamol")
        assertTrue(lastQuery.contains("ACETAMINOPHEN"))
    }
}
