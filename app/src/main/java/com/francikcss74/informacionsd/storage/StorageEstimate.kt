package com.francikcss74.informacionsd.storage

data class StorageSample(
    val freeBytes: Long,
    val timestampMillis: Long
)

data class StorageEstimate(
    val remainingDays: Double,
    val consumptionBytesPerDay: Double,
    val sampleCount: Int
)

sealed interface EstimateResult {
    data class Available(val estimate: StorageEstimate) : EstimateResult
    data class Unavailable(val reason: UnavailableReason) : EstimateResult
}

enum class UnavailableReason {
    NO_HISTORY,
    INSUFFICIENT_TIME,
    NO_CONSUMPTION
}

object StorageEstimateCalculator {
    const val MIN_SAMPLE_INTERVAL_MILLIS: Long = 60L * 60L * 1000L
    private const val DAY_MILLIS: Long = 24L * 60L * 60L * 1000L

    fun calculate(samples: List<StorageSample>): EstimateResult {
        if (samples.size < 2) {
            return EstimateResult.Unavailable(UnavailableReason.NO_HISTORY)
        }

        val ordered = samples.sortedBy { it.timestampMillis }
        val first = ordered.first()
        val last = ordered.last()
        val elapsedMillis = last.timestampMillis - first.timestampMillis

        if (elapsedMillis < MIN_SAMPLE_INTERVAL_MILLIS) {
            return EstimateResult.Unavailable(UnavailableReason.INSUFFICIENT_TIME)
        }

        val consumedBytes = first.freeBytes - last.freeBytes
        if (consumedBytes <= 0L) {
            return EstimateResult.Unavailable(UnavailableReason.NO_CONSUMPTION)
        }

        val consumptionBytesPerDay = consumedBytes.toDouble() * DAY_MILLIS.toDouble() / elapsedMillis.toDouble()
        val remainingDays = last.freeBytes.coerceAtLeast(0L).toDouble() / consumptionBytesPerDay

        return EstimateResult.Available(
            StorageEstimate(
                remainingDays = remainingDays,
                consumptionBytesPerDay = consumptionBytesPerDay,
                sampleCount = ordered.size
            )
        )
    }
}
