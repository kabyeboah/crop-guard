package com.cropguard.ai.data.util

import com.cropguard.ai.domain.model.Prediction
import org.json.JSONArray
import org.json.JSONObject

/**
 * Serializes auxiliary scan data (e.g. top-k model outputs) into [ScanEntity.metadataJson].
 */
object ScanMetadataCodec {

    fun encode(predictions: List<Prediction>): String {
        val arr = JSONArray()
        predictions.take(10).forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("label", p.label)
                    put("probability", p.probability.toDouble())
                }
            )
        }
        return JSONObject().put("predictions", arr).toString()
    }

    fun decodePredictions(json: String): List<Prediction> {
        if (json.isBlank() || json == "{}") return emptyList()
        return try {
            val root = JSONObject(json)
            val arr = root.optJSONArray("predictions") ?: return emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        Prediction(
                            label = o.getString("label"),
                            probability = o.getDouble("probability").toFloat()
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
