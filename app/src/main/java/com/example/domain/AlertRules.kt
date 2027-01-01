package com.example.domain

import com.example.data.model.GpuMetric

data class GpuAlert(
    val id: String,
    val title: String,
    val description: String,
    val severity: AlertSeverity,
    val timestamp: Long
)

enum class AlertSeverity { INFO, WARNING, CRITICAL }

/** Makes an alert for each GPU that [GpuHealthCalculator] does not call healthy, the worst ones first. */
object AlertRules {
    fun alertsFor(metrics: List<GpuMetric>): List<GpuAlert> = metrics.mapNotNull { m ->
        val severity = when (GpuHealthCalculator.calculate(m)) {
            GpuHealth.CRITICAL -> AlertSeverity.CRITICAL
            GpuHealth.WARNING  -> AlertSeverity.WARNING
            else               -> return@mapNotNull null
        }
        val vramPercent = if (m.vramTotalMb > 0) m.vramUsedMb * 100 / m.vramTotalMb else 0
        GpuAlert(
            id          = "gpu-${m.gpuId}",
            title       = m.gpuName,
            description = "${m.temperatureCelsius.toInt()}°C, ${m.utilizationPercent.toInt()}% busy, $vramPercent% of the memory used",
            severity    = severity,
            timestamp   = m.timestamp
        )
    }.sortedByDescending { it.severity }
}
