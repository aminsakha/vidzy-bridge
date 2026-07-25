package ir.vidzy.app.feature.player.playercore

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.*
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import ir.vidzy.app.R
import ir.vidzy.app.feature.player.PlayVideoContract.Effect
import ir.vidzy.app.feature.player.PlayVideoContract.TrackOption

@OptIn(UnstableApi::class)
internal fun createQualityOptions(
    context: Context,
    player: Player,
    tracks: Tracks,
): List<TrackOption> {
    val hasVideoOverride =
        player.trackSelectionParameters.overrides.values.any {
            it.mediaTrackGroup.type == C.TRACK_TYPE_VIDEO
        }
    return buildList {
        add(
            TrackOption(
                id = AUTO_TRACK_ID,
                label = context.getString(R.string.player_quality_auto),
                groupId = null,
                trackIndex = null,
                isSelected = !hasVideoOverride,
            ),
        )
        tracks.groups
            .filter { it.type == C.TRACK_TYPE_VIDEO }
            .forEach { group ->
                for (trackIndex in 0 until group.length) {
                    if (!group.isTrackSupported(trackIndex)) continue
                    val format = group.getTrackFormat(trackIndex)
                    val label =
                        format.label?.takeIf { it.isNotBlank() }
                            ?: format.height.takeIf { it > 0 }?.let { "${it}p" }
                            ?: context.getString(R.string.player_quality_unknown)
                    add(
                        TrackOption(
                            id = "video:${group.mediaTrackGroup.id}:$trackIndex",
                            label = label,
                            groupId = group.mediaTrackGroup.id,
                            trackIndex = trackIndex,
                            isSelected = hasVideoOverride && group.isTrackSelected(trackIndex),
                        ),
                    )
                }
            }
    }.distinctBy { it.label }
        .sortedWith(
            compareBy<TrackOption> { it.id != AUTO_TRACK_ID }.thenByDescending {
                it.label.filter(Char::isDigit).toIntOrNull() ?: 0
            },
        )
}

@OptIn(UnstableApi::class)
internal fun applyQualitySelection(player: ExoPlayer?, effect: Effect.ApplyQualitySelection) {
    player ?: return
    val builder =
        player.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)

    if (effect.groupId != null && effect.trackIndex != null) {
        player.currentTracks.groups
            .firstOrNull {
                it.type == C.TRACK_TYPE_VIDEO && it.mediaTrackGroup.id == effect.groupId
            }
            ?.mediaTrackGroup
            ?.let { mediaTrackGroup ->
                builder.setOverrideForType(
                    TrackSelectionOverride(mediaTrackGroup, listOf(effect.trackIndex)),
                )
            }
    }

    player.trackSelectionParameters = builder.build()
}

private const val AUTO_TRACK_ID = "auto"
