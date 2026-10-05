package ir.vidzy.downloader

import org.json.JSONObject

private const val KEY_ENTITY_ID = "entityId"
private const val KEY_VIDEO_HASH = "videoHash"
private const val KEY_TITLE = "title"
private const val KEY_THUMBNAIL = "thumbnail"
private const val KEY_CONTENT_TYPE = "contentType"

data class DownloadMetadata(
    val entityId: Long,
    val videoHash: String,
    val title: String?,
    val thumbnail: String?,
    val contentType: String? = null,
) {

    fun toByteArray(): ByteArray {
        val json =
            JSONObject()
                .put(KEY_ENTITY_ID, entityId)
                .put(KEY_VIDEO_HASH, videoHash)
                .put(KEY_TITLE, title)
                .put(KEY_THUMBNAIL, thumbnail)
                .put(KEY_CONTENT_TYPE, contentType)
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
                    videoHash = json.optString(KEY_VIDEO_HASH, ""),
                    title = titleValue,
                    thumbnail = thumbnailValue,
                    contentType = json.optString(KEY_CONTENT_TYPE, "").takeIf { it.isNotBlank() },
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}
