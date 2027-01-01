package com.example.domain

data class CudaEnvironment(
    val cudaVersion: String,
    val computeCapability: String,
    val isCompatible: Boolean,
    val notes: String
)

object CudaVersionDetector {
    private val PYTORCH_CUDA_COMPAT = mapOf(
        "2.3" to "12.1", "2.2" to "12.1", "2.1" to "11.8",
        "2.0" to "11.8", "1.13" to "11.7"
    )

    fun check(pytorchVersion: String, cudaVersion: String, computeCapability: String): CudaEnvironment {
        val required = PYTORCH_CUDA_COMPAT[pytorchVersion]
        val compat = required != null && isAtLeast(cudaVersion, required)
        val notes = when {
            required == null -> "PyTorch $pytorchVersion is not in the list, so this cannot be checked"
            !compat -> "PyTorch $pytorchVersion requires CUDA $required, found $cudaVersion"
            !isAtLeast(computeCapability, "8.0") -> "CC $computeCapability may not support BF16/FP8"
            else -> "Environment compatible"
        }
        return CudaEnvironment(cudaVersion, computeCapability, compat, notes)
    }

    /** Compares the numbers and not the text, because "10.0" comes before "8.0" as text. */
    private fun isAtLeast(version: String, minimum: String): Boolean {
        val a = version.split(".").map { it.toIntOrNull() ?: 0 }
        val b = minimum.split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(a.size, b.size)) {
            val difference = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
            if (difference != 0) return difference > 0
        }
        return true
    }

    fun minComputeCapability(feature: String) = when (feature) {
        "FP8" -> "9.0"; "BF16" -> "8.0"; "TF32" -> "8.0"; "INT8" -> "7.5"; else -> "6.0"
    }
}
