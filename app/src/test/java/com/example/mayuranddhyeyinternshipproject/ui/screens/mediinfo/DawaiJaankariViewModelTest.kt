package com.example.mayuranddhyeyinternshipproject.ui.screens.mediinfo

import com.example.mayuranddhyeyinternshipproject.data.remote.OpenFdaLabelItem
import com.example.mayuranddhyeyinternshipproject.data.remote.OpenFdaLabelResponse
import com.example.mayuranddhyeyinternshipproject.data.remote.OpenFdaMetadata
import com.example.mayuranddhyeyinternshipproject.data.remote.OpenFdaService
import com.example.mayuranddhyeyinternshipproject.data.repository.DrugInfoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DawaiJaankariViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initDoesNotTriggerUncontextualizedOpenFdaCallThatWouldOverwriteCuratedThumbnails() = runTest {
        var callCount = 0
        val fakeService = object : OpenFdaService {
            override suspend fun searchDrugLabels(search: String, limit: Int, apiKey: String?): OpenFdaLabelResponse {
                callCount++
                return OpenFdaLabelResponse(
                    results = listOf(
                        OpenFdaLabelItem(
                            id = "fda_1",
                            openfda = OpenFdaMetadata(
                                brandName = listOf("Acetaminophen 500"),
                                genericName = listOf("ACETAMINOPHEN")
                            )
                        )
                    )
                )
            }
        }

        val repo = DrugInfoRepository(fakeService, apiKey = "", ioDispatcher = testDispatcher)
        val viewModel = DawaiJaankariViewModel(repository = repo)
        advanceUntilIdle()

        assertEquals(0, callCount)

        // Explicit search triggers openFDA after 400 ms debounce
        viewModel.onSearchQueryChanged("aspirin")
        advanceTimeBy(450)
        advanceUntilIdle()

        assertEquals(1, callCount)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(1, viewModel.uiState.value.results.size)
        assertEquals("fda_1", viewModel.uiState.value.results.first().id)
    }
}
