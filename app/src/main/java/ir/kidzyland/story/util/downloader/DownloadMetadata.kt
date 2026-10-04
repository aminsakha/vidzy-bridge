package ir.kidzyland.story.util.downloader

import org.json.JSONObject

private const val KEY_ENTITY_ID = "entityId"
private const val KEY_AUDIO_HASH = "audioHash"
private const val KEY_TITLE = "title"
private const val KEY_THUMBNAIL = "thumbnail"
private const val KEY_SUBMITTED = "submitted"
private const val KEY_RATE = "rate"
private const val KEY_RATE_COUNT = "rateCount"
private const val KEY_CATEGORY_NAME = "categoryName"

data class DownloadMetadata(
    val entityId: Long,
    val audioHash: String,
    val title: String?,
    val thumbnail: String?,
    val submitted: Boolean?,
    val rate: Float,
    val rateCount: Int,
    val categoryName: String? = null,
) {

    fun toByteArray(): ByteArray {
        val json =
            JSONObject()
                .put(KEY_ENTITY_ID, entityId)
                .put(KEY_AUDIO_HASH, audioHash)
                .put(KEY_TITLE, title)
                .put(KEY_THUMBNAIL, thumbnail)
                .put(KEY_SUBMITTED, submitted)
                .put(KEY_RATE, rate)
                .put(KEY_RATE_COUNT, rateCount)
                .put(KEY_CATEGORY_NAME, categoryName)
        return json.toString().toByteArray(Charsets.UTF_8)
    }

    companion object {
        fun fromRequestData(data: ByteArray?): DownloadMetadata? {
            if (data == null || data.isEmpty()) return null
            return try {
                val json = JSONObject(String(data, Charsets.UTF_8))
                val titleValue = json.optString(KEY_TITLE, "").takeIf { it.isNotBlank() }
                val thumbnailValue = json.optString(KEY_THUMBNAIL, "").takeIf { it.isNotBlank() }
                DownloadMetadata(
                    entityId = json.optLong(KEY_ENTITY_ID, 0L),
                    audioHash = json.optString(KEY_AUDIO_HASH, ""),
                    title = titleValue,
                    thumbnail = thumbnailValue,
                    submitted =
                        if (json.has(KEY_SUBMITTED)) json.optBoolean(KEY_SUBMITTED) else null,
                    rate = json.optDouble(KEY_RATE, 0.0).toFloat(),
                    rateCount = json.optInt(KEY_RATE_COUNT, 0),
                    categoryName = json.optString(KEY_CATEGORY_NAME, "").takeIf { it.isNotBlank() },
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}
