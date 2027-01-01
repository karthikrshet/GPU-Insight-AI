package com.example

import com.example.data.model.GpuMetric

fun metric(
    gpuId: Int = 0,
    temp: Float = 60f,
    util: Float = 50f,
    usedMb: Long = 20_000,
    timestamp: Long = 1_000
) = GpuMetric(
    timestamp = timestamp, gpuId = gpuId, gpuName = "GPU $gpuId", utilizationPercent = util,
    vramUsedMb = usedMb, vramTotalMb = 81_920, powerDrawWatts = 500f, temperatureCelsius = temp,
    clockFrequencyMhz = 1_800, fanSpeedPercent = 60f
)
