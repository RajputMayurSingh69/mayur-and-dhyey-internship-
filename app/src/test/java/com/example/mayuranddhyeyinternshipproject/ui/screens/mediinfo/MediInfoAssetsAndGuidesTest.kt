package com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MediInfoAssetsAndGuidesTest {

    private fun resolveAssetsDir(): File {
        val candidates = listOf(
            File("src/main/assets"),
            File("app/src/main/assets")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate src/main/assets from ${File(".").absolutePath}")
    }

    @Test
    fun allMappedMedicineImagesExistAndMatchBrandAndGenericNames() {
        val assetsDir = resolveAssetsDir()
        val imagesJson = File(assetsDir, "medicine_images.json").readText()
        val mapping = MedicineImageResolver.parseMappingJson(imagesJson)

        assertTrue("medicine_images.json should contain mappings", mapping.size >= 40)

        val imagesFolder = File(assetsDir, "medicine_images")
        mapping.values.distinct().forEach { fileName ->
            val file = File(imagesFolder, fileName)
            assertTrue("Missing image file: ${file.path}", file.exists() && file.length() > 5_000L)
        }

        // Exact & partial matching for openFDA and Indian brands
        assertEquals("paracetamol.jpg", MedicineImageResolver.findMappedFileName(imagesJson, "Dolo 650", "ACETAMINOPHEN"))
        assertEquals("paracetamol.jpg", MedicineImageResolver.findMappedFileName(imagesJson, "Acetaminophen 500mg Extra Strength", ""))
        assertEquals("ibuprofen.jpg", MedicineImageResolver.findMappedFileName(imagesJson, "Advil Liqui-Gels", "IBUPROFEN"))
        assertEquals("cetirizine.jpg", MedicineImageResolver.findMappedFileName(imagesJson, "Cetcip", "CETIRIZINE HYDROCHLORIDE"))
        assertEquals("pantoprazole.jpg", MedicineImageResolver.findMappedFileName(imagesJson, "Pan-40", "PANTOPRAZOLE SODIUM"))
    }

    @Test
    fun allMappedYouTubeVideosHaveValidIdsAndBilingualMetadata() {
        val assetsDir = resolveAssetsDir()
        val videosJson = File(assetsDir, "medicine_videos.json").readText()
        val parsed = MedicineVideoResolver.parseVideosMap(videosJson)

        assertTrue("medicine_videos.json should contain medicine entries", parsed.size >= 15)
        assertFalse(videosJson.contains("VIDEO_ID_HERE"))

        parsed.forEach { (key, list) ->
            assertTrue("Expected at least 1 valid video for $key", list.isNotEmpty())
            list.forEach { video ->
                assertTrue("Invalid YouTube ID ${video.youtubeId} for $key", MedicineVideoResolver.isValidYouTubeId(video.youtubeId))
                assertTrue("Missing Hindi title for ${video.title}", video.titleHi.isNotBlank())
                assertTrue("Missing channel attribution for ${video.title}", video.channel.isNotBlank())
            }
        }

        val paraVideos = MedicineVideoResolver.findVideosForMedicine(videosJson, "Tylenol Extra Strength", "ACETAMINOPHEN 500 MG")
        assertTrue(paraVideos.isNotEmpty())
        assertEquals("cBDOx85Ywck", paraVideos.first().youtubeId)
    }

    @Test
    fun verifiedMedicineGuidesCoverAllFifteenCoreMedicinesWithImagesVideosAndOverdoseWarnings() {
        val assetsDir = resolveAssetsDir()
        val guidesJson = File(assetsDir, "medicine_verified_guides.json").readText()
        val imagesJson = File(assetsDir, "medicine_images.json").readText()
        val videosJson = File(assetsDir, "medicine_videos.json").readText()

        val guides = VerifiedMedicineGuideResolver.parseGuidesJson(guidesJson)
        assertEquals(15, guides.size)

        guides.forEach { guide ->
            assertTrue(guide.id.startsWith("guide_"))
            assertTrue(guide.displayName.isNotBlank())
            assertTrue(guide.displayNameHi.isNotBlank())
            assertTrue(guide.genericNameHi.isNotBlank())
            assertTrue(guide.commonBrandsHi.isNotBlank())
            assertTrue(guide.usesEn.isNotBlank() && guide.usesHi.isNotBlank())
            assertTrue(guide.properUseEn.isNotBlank() && guide.properUseHi.isNotBlank())
            assertTrue(guide.overdoseDamageEn.isNotBlank() && guide.overdoseDamageHi.isNotBlank())
            assertTrue(guide.sideEffectsEn.isNotBlank() && guide.sideEffectsHi.isNotBlank())
            assertTrue(guide.warningsEn.isNotBlank() && guide.warningsHi.isNotBlank())
            assertTrue(guide.whenDoctorEn.isNotBlank() && guide.whenDoctorHi.isNotBlank())
            assertTrue(guide.sources.isNotBlank())

            val mappedEn = MedicineImageResolver.findMappedFileName(imagesJson, guide.displayName, guide.genericName)
            assertNotNull(
                "No image mapped for guide ${guide.id}",
                mappedEn
            )
            val mappedHi = MedicineImageResolver.findMappedFileName(
                imagesJson,
                guide.localizedDisplayName(true),
                guide.localizedGenericName(true)
            )
            assertEquals(
                "Hindi name did not resolve to same image for guide ${guide.id}",
                mappedEn,
                mappedHi
            )
            assertTrue(
                "No YouTube videos mapped for guide ${guide.id}",
                MedicineVideoResolver.findVideosForMedicine(videosJson, guide.displayName, guide.genericName).isNotEmpty()
            )
        }

        // Verify query matching by Indian brand name & overdose query
        val doloMatches = VerifiedMedicineGuideResolver.matchGuidesInList(guides, "Dolo")
        assertTrue(doloMatches.any { it.id == "guide_paracetamol" })

        val panMatches = VerifiedMedicineGuideResolver.matchGuidesInList(guides, "Pan 40")
        assertTrue(panMatches.any { it.id == "guide_pantoprazole" })

        val openFdaMatched = VerifiedMedicineGuideResolver.findBestMatchInList(
            guides,
            "Extra Strength Pain Relief",
            "ACETAMINOPHEN 500 MG"
        )
        assertEquals("guide_paracetamol", openFdaMatched?.id)
    }
}
