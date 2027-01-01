package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.model.GpuMetric
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GpuInsightDaoTest {
    private lateinit var db: AppDatabase

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java
        ).build()
    }

    @After fun tearDown() = db.close()

    @Test fun `latest metrics have the newest row of each GPU`() = runTest {
        val dao = db.gpuInsightDao()
        dao.insertMetrics(listOf(metric(1, temp = 60f), metric(0, temp = 61f)))
        dao.insertMetrics(listOf(metric(1, temp = 70f), metric(0, temp = 71f)))

        assertEquals(listOf(0 to 71f, 1 to 70f), dao.getLatestMetrics().first().map { it.gpuId to it.temperatureCelsius })
    }

    @Test fun `pruning removes only old rows`() = runTest {
        val dao = db.gpuInsightDao()
        dao.insertMetrics(listOf(metric(0, timestamp = 1_000), metric(0, timestamp = 3_000)))
        dao.pruneOldMetrics(2_000)

        assertEquals(listOf(3_000L), dao.getMetricsForGpu(0).first().map { it.timestamp })
    }
}
