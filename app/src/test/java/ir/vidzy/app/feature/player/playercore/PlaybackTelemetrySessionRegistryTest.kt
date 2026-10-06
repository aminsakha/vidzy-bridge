package ir.vidzy.app.feature.player.playercore

import androidx.media3.common.PlaybackException
import ir.vidzy.domain.model.ClientMessageType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
class PlaybackTelemetrySessionRegistryTest {

    private var sequence = 0
    private val registry = PlaybackTelemetrySessionRegistry { "session-${++sequence}" }

    @Test
    fun `stats and errors for one playback share a session id`() {
        val identity = playlistIdentity(sourceKey = 1)

        val errorSession = registry.registerError(identity, PlaybackException("error", null, 1001))
        val statsSession = registry.finalizeStats(identity)

        assertNotNull(errorSession)
        assertEquals(errorSession?.id, statsSession?.id)
    }

    @Test
    fun `overlapping completion transition and release callbacks report stats once`() {
        val identity = playlistIdentity(sourceKey = 1)

        assertNotNull(registry.finalizeStats(identity))
        assertNull(registry.finalizeStats(identity))
        assertNull(registry.finalizeStats(identity))
    }

    @Test
    fun `replaying item creates new session after previous session finalized`() {
        val identity = playlistIdentity(sourceKey = 1)

        val firstSession = registry.finalizeStats(identity)
        assertNotNull(firstSession)

        val replaySession = registry.sessionFor(identity)
        assertNotNull(replaySession)
        assertNotEquals(firstSession?.id, replaySession?.id)

        val secondFinalized = registry.finalizeStats(identity)
        assertEquals(replaySession?.id, secondFinalized?.id)
    }

    @Test
    fun `same logical error is suppressed but distinct error codes are allowed`() {
        val identity = playlistIdentity(sourceKey = 1)
        val error1 =
            PlaybackException(
                "network error",
                Exception("timeout"),
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            )
        val error2SameLogical =
            PlaybackException(
                "network error",
                Exception("timeout"),
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            )
        val error3DifferentCode =
            PlaybackException(
                "bad status",
                Exception("404"),
                PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
            )

        assertNotNull(registry.registerError(identity, error1))
        assertNull(registry.registerError(identity, error2SameLogical))
        assertNotNull(registry.registerError(identity, error3DifferentCode))
    }

    @Test
    fun `new source key creates a new video playback session`() {
        val first = registry.sessionFor(playlistIdentity(sourceKey = 1))
        val second = registry.sessionFor(playlistIdentity(sourceKey = 2))

        assertNotEquals(first?.id, second?.id)
    }

    @Test
    fun `advertisements never create telemetry sessions`() {
        val advertisement =
            PlaybackIdentity(sourceKey = 1, entityId = 2, isPlaylistItem = false)

        assertNull(registry.sessionFor(advertisement))
        assertNull(registry.finalizeStats(advertisement))
        assertNull(registry.registerError(advertisement, PlaybackException("error", null, 1000)))
    }

    @Test
    fun `production session ids are UUIDs`() {
        val session =
            requireNotNull(
                PlaybackTelemetrySessionRegistry().sessionFor(playlistIdentity(sourceKey = 1))
            )

        assertEquals(session.id, UUID.fromString(session.id).toString())
    }

    @Test
    fun `clear removes active sessions`() {
        val identity = playlistIdentity(sourceKey = 1)
        val firstSession = registry.sessionFor(identity)
        assertNotNull(firstSession)

        registry.clear()

        val newSession = registry.sessionFor(identity)
        assertNotEquals(firstSession?.id, newSession?.id)
    }

    @Test
    fun `client messages support only requested types`() {
        assertEquals(
            listOf("app_crash", "tv_crash", "playback_error", "playback_stats"),
            ClientMessageType.entries.map(ClientMessageType::value),
        )
    }

    private fun playlistIdentity(sourceKey: Long) =
        PlaybackIdentity(sourceKey = sourceKey, entityId = 2, isPlaylistItem = true)
}
