package com.example

import com.example.data.TelemetryPoller
import com.example.domain.AnalyzeGpuErrorUseCase
import com.example.domain.GetGpuMetricsUseCase
import com.example.ui.viewmodel.GpuInsightViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {
    private val getMetrics = mock<GetGpuMetricsUseCase>()
    private val analyzeError = mock<AnalyzeGpuErrorUseCase>()
    private val poller = mock<TelemetryPoller>()

    @Before fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        whenever(getMetrics.invoke()).thenReturn(flowOf(listOf(metric(0), metric(1))))
    }

    @After fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = GpuInsightViewModel(getMetrics, analyzeError, poller)

    @Test fun `initial state has empty metrics and no loading`() {
        val state = viewModel().uiState.value
        assertTrue(state.metrics.isEmpty())
        assertFalse(state.isLoadingAi)
        assertNull(state.errorMessage)
        verify(poller).startPolling(any(), any(), any())
    }

    @Test fun `metrics arrive in the state`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        assertEquals(listOf(0, 1), vm.uiState.value.metrics.map { it.gpuId })
    }
}
