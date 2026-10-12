package ir.vidzy.app.feature.player.playercore

import androidx.media3.common.PlaybackException
import java.util.UUID

internal class PlaybackTelemetrySessionRegistry(
    private val createSessionId: () -> String = { UUID.randomUUID().toString() },
) {
    private val sessionsBySourceKey = mutableMapOf<Long, Session>()

    fun sessionFor(identity: PlaybackIdentity): Session? {
        if (!identity.isPlaylistItem) return null
        val existing = sessionsBySourceKey[identity.sourceKey]
        if (existing == null || existing.statsReported) {
            val newSession = Session(id = createSessionId())
            sessionsBySourceKey[identity.sourceKey] = newSession
            return newSession
        }
        return existing
    }

    fun finalizeStats(identity: PlaybackIdentity): Session? {
        if (!identity.isPlaylistItem) return null
        val session = sessionsBySourceKey[identity.sourceKey] ?: sessionFor(identity) ?: return null
        if (session.statsReported) return null
        session.statsReported = true
        return session
    }

    fun registerError(identity: PlaybackIdentity, error: PlaybackException): Session? {
        val session = sessionFor(identity) ?: return null
        val errorKey =
            "${error.errorCode}:${error.errorCodeName}:${error.cause?.javaClass?.name}:${error.cause?.message}"
        return if (session.reportedErrorKeys.add(errorKey)) session else null
    }

    fun clear() {
        sessionsBySourceKey.clear()
    }

    internal data class Session(
        val id: String,
        var statsReported: Boolean = false,
        val reportedErrorKeys: MutableSet<String> = mutableSetOf(),
    )
}
