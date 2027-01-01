package com.example

import com.example.domain.*
import org.junit.Assert.*
import org.junit.Test

class DomainRulesTest {

    @Test fun `only GPUs that are not healthy make an alert, the worst first`() {
        val alerts = AlertRules.alertsFor(listOf(metric(0), metric(1, temp = 80f), metric(2, temp = 95f)))
        assertEquals(listOf("gpu-2" to AlertSeverity.CRITICAL, "gpu-1" to AlertSeverity.WARNING), alerts.map { it.id to it.severity })
    }

    @Test fun `DCGM fields have the numbers of dcgm_fields_h`() {
        assertEquals("DCGM_FI_DEV_GPU_TEMP", DcgmMetricsParser.parseCsvLine("150, 71, 1000, 2")!!.fieldName)
        assertEquals("DCGM_FI_DEV_POWER_USAGE", DcgmMetricsParser.parseCsvLine("155, 640.5, 1000, 2")!!.fieldName)
        assertEquals("DCGM_FI_DEV_GPU_UTIL", DcgmMetricsParser.parseCsvLine("203, 99, 1000, 2")!!.fieldName)
        assertNull(DcgmMetricsParser.parseCsvLine("not a line"))
    }

    @Test fun `versions are compared as numbers`() {
        assertEquals("Environment compatible", CudaVersionDetector.check("2.3", "12.1", "10.0").notes)
        assertTrue(CudaVersionDetector.check("2.1", "12.4", "8.6").isCompatible)
        assertFalse(CudaVersionDetector.check("2.3", "11.8", "9.0").isCompatible)
        assertTrue(CudaVersionDetector.check("2.3", "12.1", "7.5").notes.contains("may not support"))
        assertTrue(CudaVersionDetector.check("9.9", "12.1", "9.0").notes.contains("not in the list"))
    }

    @Test fun `twice the batch needs twice the attention work`() {
        assertEquals(2 * FlopsCounter.attentionFlops(128, 512, 8, 1), FlopsCounter.attentionFlops(128, 512, 8, 2))
    }

    @Test fun `a removed audit event breaks the chain`() {
        val events = mutableListOf<String>()
        val hashes = mutableListOf<String>()
        var previous = ""
        repeat(3) { i ->
            events += "$previous|LOGIN|karthik|open|$i"
            previous = AuditHashChain.computeHash(previous, "LOGIN", "karthik", "open", i.toLong())
            hashes += previous
        }
        assertTrue(AuditHashChain.verifyChain(events, hashes))
        assertFalse(AuditHashChain.verifyChain(events.filterIndexed { i, _ -> i != 1 }, hashes.filterIndexed { i, _ -> i != 1 }))
        assertFalse(AuditHashChain.verifyChain(events.map { it.replace("open", "close") }, hashes))
    }

    @Test fun `a report without GPUs has no NaN`() {
        assertFalse(ReportGenerator().generate(emptyList()).markdownContent.contains("NaN"))
    }

    @Test fun `the out-of-memory sizes are read from the text of PyTorch`() {
        val r = OomErrorParser.parse("CUDA out of memory. Tried to allocate 2.50 GiB. GPU 0 has a total capacity of 79.15 GiB of which 512.50 MiB is free.")
        assertEquals(2560L, r.requestedMb)
        assertEquals(512L, r.availableMb)
    }
}
