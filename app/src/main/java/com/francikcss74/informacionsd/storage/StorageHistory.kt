package com.francikcss74.informacionsd.storage

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject

class StorageHistory(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun recordSample(volumeId: String, freeBytes: Long, timestampMillis: Long) {
        val samples = readSamples(volumeId).toMutableList()
        samples.removeAll { it.timestampMillis == timestampMillis }
        samples.add(StorageSample(freeBytes, timestampMillis))
        val trimmed = samples.sortedBy { it.timestampMillis }.takeLast(MAX_SAMPLES)
        preferences.edit().putString(key(volumeId), serialize(trimmed)).apply()
    }

    fun samples(volumeId: String): List<StorageSample> = readSamples(volumeId)

    private fun readSamples(volumeId: String): List<StorageSample> {
        val json = preferences.getString(key(volumeId), null) ?: return emptyList()
        return try {
            val array = JSONArray(json)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        StorageSample(
                            freeBytes = item.getLong("freeBytes"),
                            timestampMillis = item.getLong("timestampMillis")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serialize(samples: List<StorageSample>): String {
        val array = JSONArray()
        samples.forEach { sample ->
            array.put(
                JSONObject()
                    .put("freeBytes", sample.freeBytes)
                    .put("timestampMillis", sample.timestampMillis)
            )
        }
        return array.toString()
    }

    private fun key(volumeId: String): String {
        val encoded = Base64.encodeToString(
            volumeId.toByteArray(),
            Base64.URL_SAFE or Base64.NO_WRAP
        )
        return "samples_$encoded"
    }

    private companion object {
        const val PREFERENCES_NAME = "storage_history"
        const val MAX_SAMPLES = 100
    }
}
