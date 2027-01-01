package com.example

import com.example.data.GpuInsightRepository
import com.example.data.dao.GpuInsightDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.mockito.kotlin.*

class RepositoryTest {
    private val dao = mock<GpuInsightDao>()
    private val repository = GpuInsightRepository(dao)

    @Test fun `getLatestMetrics returns flow from dao`() = runTest {
        val metrics = listOf(metric(0), metric(1))
        whenever(dao.getLatestMetrics()).thenReturn(flowOf(metrics))
        assertEquals(metrics, repository.getLatestMetrics().first())
    }

    @Test fun `pruneMetrics passes correct cutoff`() = runTest {
        val before = System.currentTimeMillis()
        repository.pruneMetricsOlderThan(7)
        val cutoff = argumentCaptor<Long>()
        verify(dao).pruneOldMetrics(cutoff.capture())
        assertTrue(cutoff.firstValue - (before - 7 * 86_400_000L) in 0..5_000)
    }
}
