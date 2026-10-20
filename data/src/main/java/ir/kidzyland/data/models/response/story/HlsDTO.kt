package ir.kidzyland.data.models.response.story

import ir.kidzyland.domain.models.story.HLSItem

data class HlsDTO(val audioHash: String?, val m3u8Link: String?)

internal fun HlsDTO.toDomain(): HLSItem? {
    val url = m3u8Link ?: return null
    return HLSItem(audioHash = audioHash, m3U8Link = url)
}
