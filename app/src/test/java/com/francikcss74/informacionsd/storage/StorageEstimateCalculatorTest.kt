package com.francikcss74.informacionsd.storage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StorageEstimateCalculatorTest {
    @Test
    fun returnsNoHistoryWithoutEnoughSamples() {
        assertUnavailable(
            StorageEstimateCalculator.calculate(emptyList()),
            UnavailableReason.NO_HISTORY
        )
        assertUnavailable(
            StorageEstimateCalculator.calculate(listOf(StorageSample(1_000L, 1_000L))),
            UnavailableReason.NO_HISTORY
        )
    }

    @Test
    fun returnsInsufficientTimeWhenSamplesAreTooClose() {
        val result = StorageEstimateCalculator.calculate(
            listOf(
                StorageSample(10_000L, 1_000L),
                StorageSample(5_000L, 1_000L + StorageEstimateCalculator.MIN_SAMPLE_INTERVAL_MILLIS - 1L)
            )
        )

        assertUnavailable(result, UnavailableReason.INSUFFICIENT_TIME)
    }

    @Test
    fun returnsNoConsumptionWhenFreeSpaceDoesNotDecrease() {
        val result = StorageEstimateCalculator.calculate(
            listOf(
                StorageSample(5_000L, 1_000L),
                StorageSample(6_000L, 1_000L + DAY_MILLIS)
            )
        )

        assertUnavailable(result, UnavailableReason.NO_CONSUMPTION)
    }

    @Test
    fun calculatesRemainingDaysFromTwoSamples() {
        val result = StorageEstimateCalculator.calculate(
            listOf(
                StorageSample(10_000L, 1_000L),
                StorageSample(5_000L, 1_000L + DAY_MILLIS)
            )
        )

        assertTrue(result is EstimateResult.Available)
        val estimate = (result as EstimateResult.Available).estimate
        assertEquals(1.0, estimate.remainingDays, 0.001)
        assertEquals(5_000.0, estimate.consumptionBytesPerDay, 0.001)
        assertEquals(2, estimate.sampleCount)
    }

    private fun assertUnavailable(result: EstimateResult, reason: UnavailableReason) {
        assertTrue(result is EstimateResult.Unavailable)
        assertEquals(reason, (result as EstimateResult.Unavailable).reason)
    }

    private companion object {
        const val DAY_MILLIS: Long = 24L * 60L * 60L * 1000L
    }
}
