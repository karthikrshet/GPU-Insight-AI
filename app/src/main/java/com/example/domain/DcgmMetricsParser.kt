package com.example.domain

/**
 * Parser for NVIDIA Data Center GPU Manager (DCGM) metrics.
 * DCGM is the industry standard for enterprise GPU monitoring in HPC/AI data centers.
 */
data class DcgmMetric(
    val fieldId: Int,
    val fieldName: String,
    val value: Double,
    val timestamp: Long,
    val gpuId: Int
)

object DcgmMetricsParser {
    // The numbers are from dcgm_fields.h: https://github.com/NVIDIA/DCGM/blob/master/dcgmlib/dcgm_fields.h
    private val FIELD_NAMES = mapOf(
        150 to "DCGM_FI_DEV_GPU_TEMP",
        155 to "DCGM_FI_DEV_POWER_USAGE",
        203 to "DCGM_FI_DEV_GPU_UTIL",
        251 to "DCGM_FI_DEV_FB_FREE",
        252 to "DCGM_FI_DEV_FB_USED",
        310 to "DCGM_FI_DEV_ECC_SBE_VOL_TOTAL",
        311 to "DCGM_FI_DEV_ECC_DBE_VOL_TOTAL"
    )

    fun parseCsvLine(csv: String): DcgmMetric? = runCatching {
        val parts = csv.split(",")
        DcgmMetric(
            fieldId   = parts[0].trim().toInt(),
            fieldName = FIELD_NAMES[parts[0].trim().toInt()] ?: "UNKNOWN_FIELD",
            value     = parts[1].trim().toDouble(),
            timestamp = parts[2].trim().toLong(),
            gpuId     = parts[3].trim().toInt()
        )
    }.getOrNull()

    fun getEccErrors(metrics: List<DcgmMetric>): Map<String, Double> =
        metrics.filter { it.fieldId in listOf(310, 311) }
            .associate { it.fieldName to it.value }
}
