/*
 * Copyright 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ir.kidzyland.story.playback.presentation.service

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Rating
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaLibraryService.LibraryParams
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.ListenableFuture


class MediaLibrarySessionCallback(val service: MediaPlaybackService) :
    MediaLibraryService.MediaLibrarySession.Callback {
    override fun onGetLibraryRoot(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        params: LibraryParams?
    ): ListenableFuture<LibraryResult<MediaItem>> {
        Log.d(
            TAG,
            "onGetLibraryRoot() called with: session = $session, browser = $browser, params = $params"
        )
        return super.onGetLibraryRoot(session, browser, params)
    }

    override fun onGetItem(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        mediaId: String
    ): ListenableFuture<LibraryResult<MediaItem>> {
        Log.d(
            TAG,
            "onGetItem() called with: session = $session, browser = $browser, mediaId = $mediaId"
        )
        return super.onGetItem(session, browser, mediaId)
    }

    override fun onGetChildren(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        parentId: String,
        page: Int,
        pageSize: Int,
        params: LibraryParams?
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
        Log.d(
            TAG,
            "onGetChildren() called with: session = $session, browser = $browser, parentId = $parentId, page = $page, pageSize = $pageSize, params = $params"
        )
        return super.onGetChildren(session, browser, parentId, page, pageSize, params)
    }

    override fun onSubscribe(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        parentId: String,
        params: LibraryParams?
    ): ListenableFuture<LibraryResult<Void>> {
        Log.d(
            TAG,
            "onSubscribe() called with: session = $session, browser = $browser, parentId = $parentId, params = $params"
        )
        return super.onSubscribe(session, browser, parentId, params)
    }

    override fun onUnsubscribe(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        parentId: String
    ): ListenableFuture<LibraryResult<Void>> {
        Log.d(
            TAG,
            "onUnsubscribe() called with: session = $session, browser = $browser, parentId = $parentId"
        )
        return super.onUnsubscribe(session, browser, parentId)
    }

    override fun onSearch(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        query: String,
        params: LibraryParams?
    ): ListenableFuture<LibraryResult<Void>> {
        Log.d(
            TAG,
            "onSearch() called with: session = $session, browser = $browser, query = $query, params = $params"
        )
        return super.onSearch(session, browser, query, params)
    }

    override fun onGetSearchResult(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        query: String,
        page: Int,
        pageSize: Int,
        params: LibraryParams?
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
        Log.d(
            TAG,
            "onGetSearchResult() called with: session = $session, browser = $browser, query = $query, page = $page, pageSize = $pageSize, params = $params"
        )
        return super.onGetSearchResult(session, browser, query, page, pageSize, params)
    }

    override fun onConnect(
        session: MediaSession,
        controller: MediaSession.ControllerInfo
    ): MediaSession.ConnectionResult {
        Log.d(TAG, "onConnect() called with: session = $session, controller = $controller")
        return super.onConnect(session, controller)
    }

    override fun onPostConnect(
        session: MediaSession,
        controller: MediaSession.ControllerInfo
    ) {
        Log.d(
            TAG,
            "onPostConnect() called with: session = $session, controller = $controller"
        )
        super.onPostConnect(session, controller)
    }

    override fun onDisconnected(
        session: MediaSession,
        controller: MediaSession.ControllerInfo
    ) {
        Log.d(
            TAG,
            "onDisconnected() called with: session = $session, controller = $controller"
        )
        super.onDisconnected(session, controller)
    }


    @Deprecated("Deprecated in Java")
    override fun onPlayerCommandRequest(
        session: MediaSession,
        controller: MediaSession.ControllerInfo,
        playerCommand: Int
    ): Int {
        Log.d(
            TAG,
            "onPlayerCommandRequest() called with: session = $session, controller = $controller, playerCommand = $playerCommand"
        )
        return super.onPlayerCommandRequest(session, controller, playerCommand)
    }

    override fun onSetRating(
        session: MediaSession,
        controller: MediaSession.ControllerInfo,
        mediaId: String,
        rating: Rating
    ): ListenableFuture<SessionResult> {
        Log.d(
            TAG,
            "onSetRating() called with: session = $session, controller = $controller, mediaId = $mediaId, rating = $rating"
        )
        return super.onSetRating(session, controller, mediaId, rating)
    }

    override fun onSetRating(
        session: MediaSession,
        controller: MediaSession.ControllerInfo,
        rating: Rating
    ): ListenableFuture<SessionResult> {
        Log.d(
            TAG,
            "onSetRating() called with: session = $session, controller = $controller, rating = $rating"
        )
        return super.onSetRating(session, controller, rating)
    }

    override fun onCustomCommand(
        session: MediaSession,
        controller: MediaSession.ControllerInfo,
        customCommand: SessionCommand,
        args: Bundle
    ): ListenableFuture<SessionResult> {
        Log.d(
            TAG,
            "onCustomCommand() called with: session = $session, controller = $controller, customCommand = $customCommand, args = $args"
        )
        return super.onCustomCommand(session, controller, customCommand, args)
    }

    override fun onAddMediaItems(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        mediaItems: List<MediaItem>
    ): ListenableFuture<List<MediaItem>> {
        Log.d(
            TAG,
            "onAddMediaItems() called with: mediaSession = $mediaSession, controller = $controller, mediaItems = $mediaItems"
        )
        return super.onAddMediaItems(mediaSession, controller, mediaItems)
    }

    @OptIn(UnstableApi::class)
    override fun onSetMediaItems(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        mediaItems: List<MediaItem>,
        startIndex: Int,
        startPositionMs: Long
    ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
        Log.d(
            TAG,
            "onSetMediaItems() called with: mediaSession = $mediaSession, controller = $controller, mediaItems = $mediaItems, startIndex = $startIndex, startPositionMs = $startPositionMs"
        )
        return super.onSetMediaItems(
            mediaSession,
            controller,
            mediaItems,
            startIndex,
            startPositionMs
        )
    }

    @OptIn(UnstableApi::class)
    override fun onPlaybackResumption(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo
    ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
        Log.d(
            TAG,
            "onPlaybackResumption() called with: mediaSession = $mediaSession, controller = $controller"
        )
        return super.onPlaybackResumption(mediaSession, controller)
    }

    @OptIn(UnstableApi::class)
    override fun onMediaButtonEvent(
        session: MediaSession,
        controllerInfo: MediaSession.ControllerInfo,
        intent: Intent
    ): Boolean {
        Log.d(
            TAG,
            "onMediaButtonEvent() called with: session = $session, controllerInfo = $controllerInfo, intent = $intent"
        )
        return super.onMediaButtonEvent(session, controllerInfo, intent)
    }

    @OptIn(UnstableApi::class)
    override fun onPlayerInteractionFinished(
        session: MediaSession,
        controllerInfo: MediaSession.ControllerInfo,
        playerCommands: Player.Commands
    ) {
        Log.d(
            TAG,
            "onPlayerInteractionFinished() called with: session = $session, controllerInfo = $controllerInfo, playerCommands = $playerCommands"
        )
        super.onPlayerInteractionFinished(session, controllerInfo, playerCommands)
    }

    companion object {
        private const val TAG = "StoryMediaLibrarySession"
        private const val CUSTOM_COMMAND_TOGGLE_SHUFFLE_MODE_ON =
            "android.media3.session.demo.SHUFFLE_ON"
        private const val CUSTOM_COMMAND_TOGGLE_SHUFFLE_MODE_OFF =
            "android.media3.session.demo.SHUFFLE_OFF"
    }

}
//
//  init {
//    MediaItemTree.initialize(service.assets)
//  }
//
//  private val commandButtons: List<CommandButton> =
//    listOf(
//      CommandButton.Builder(ICON_SHUFFLE_OFF)
//        .setDisplayName(service.getString(R.string.exo_controls_shuffle_on_description))
//        .setSessionCommand(SessionCommand(CUSTOM_COMMAND_TOGGLE_SHUFFLE_MODE_ON, Bundle.EMPTY))
//        .build(),
//      CommandButton.Builder(CommandButton.ICON_SHUFFLE_ON)
//        .setDisplayName(service.getString(R.string.exo_controls_shuffle_off_description))
//        .setSessionCommand(SessionCommand(CUSTOM_COMMAND_TOGGLE_SHUFFLE_MODE_OFF, Bundle.EMPTY))
//        .build(),
//    )
//
//  @OptIn(UnstableApi::class) // MediaSession.ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS
//  val mediaNotificationSessionCommands =
//    MediaSession.ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS.buildUpon()
//      .also { builder ->
//        // Put all custom session commands in the list that may be used by the notification.
//        commandButtons.forEach { commandButton ->
//          commandButton.sessionCommand?.let { builder.add(it) }
//        }
//      }
//      .build()
//
//  // ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS
//  // ConnectionResult.AcceptedResultBuilder
//  @OptIn(UnstableApi::class)
//  override fun onConnect(
//    session: MediaSession,
//    controller: MediaSession.ControllerInfo,
//  ): MediaSession.ConnectionResult {
//    if (
//      session.isMediaNotificationController(controller) ||
//        session.isAutomotiveController(controller) ||
//        session.isAutoCompanionController(controller)
//    ) {
//      // Select the button to display.
//      val customButton = commandButtons[if (session.player.shuffleModeEnabled) 1 else 0]
//      return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
//        .setAvailableSessionCommands(mediaNotificationSessionCommands)
//        .setMediaButtonPreferences(ImmutableList.of(customButton))
//        .build()
//    }
//    // Default commands without media button preferences for common controllers.
//    return MediaSession.ConnectionResult.AcceptedResultBuilder(session).build()
//  }
//
//  @OptIn(UnstableApi::class) // MediaSession.isMediaNotificationController
//  override fun onCustomCommand(
//    session: MediaSession,
//    controller: MediaSession.ControllerInfo,
//    customCommand: SessionCommand,
//    args: Bundle,
//  ): ListenableFuture<SessionResult> {
//    if (CUSTOM_COMMAND_TOGGLE_SHUFFLE_MODE_ON == customCommand.customAction) {
//      // Enable shuffling.
//      session.player.shuffleModeEnabled = true
//      // Change the media button preferences to contain the `Disable shuffling` button.
//      session.setMediaButtonPreferences(
//        session.mediaNotificationControllerInfo!!,
//        ImmutableList.of(commandButtons[1]),
//      )
//      return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
//    } else if (CUSTOM_COMMAND_TOGGLE_SHUFFLE_MODE_OFF == customCommand.customAction) {
//      // Disable shuffling.
//      session.player.shuffleModeEnabled = false
//      // Change the media button preferences to contain the `Enable shuffling` button.
//      session.setMediaButtonPreferences(
//        session.mediaNotificationControllerInfo!!,
//        ImmutableList.of(commandButtons[0]),
//      )
//      return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
//    }
//    return Futures.immediateFuture(SessionResult(RESULT_ERROR_NOT_SUPPORTED))
//  }
//
//  override fun onGetLibraryRoot(
//    session: MediaLibraryService.MediaLibrarySession,
//    browser: MediaSession.ControllerInfo,
//    params: MediaLibraryService.LibraryParams?,
//  ): ListenableFuture<LibraryResult<MediaItem>> {
//    return Futures.immediateFuture(LibraryResult.ofItem(MediaItemTree.getRootItem(), params))
//  }
//
//  @OptIn(UnstableApi::class) // SessionError.ERROR_BAD_VALUE
//  override fun onGetItem(
//    session: MediaLibraryService.MediaLibrarySession,
//    browser: MediaSession.ControllerInfo,
//    mediaId: String,
//  ): ListenableFuture<LibraryResult<MediaItem>> {
//    MediaItemTree.getItem(mediaId)?.let {
//      return Futures.immediateFuture(LibraryResult.ofItem(it, /* params= */ null))
//    }
//    return Futures.immediateFuture(LibraryResult.ofError(SessionError.ERROR_BAD_VALUE))
//  }
//
//  @OptIn(UnstableApi::class) // SessionError.ERROR_BAD_VALUE
//  override fun onGetChildren(
//    session: MediaLibraryService.MediaLibrarySession,
//    browser: MediaSession.ControllerInfo,
//    parentId: String,
//    page: Int,
//    pageSize: Int,
//    params: MediaLibraryService.LibraryParams?,
//  ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
//    val children = MediaItemTree.getChildren(parentId)
//    if (children.isNotEmpty()) {
//      return Futures.immediateFuture(LibraryResult.ofItemList(children, params))
//    }
//    return Futures.immediateFuture(LibraryResult.ofError(SessionError.ERROR_BAD_VALUE))
//  }
//
//  override fun onAddMediaItems(
//    mediaSession: MediaSession,
//    controller: MediaSession.ControllerInfo,
//    mediaItems: List<MediaItem>,
//  ): ListenableFuture<List<MediaItem>> {
//    return Futures.immediateFuture(resolveMediaItems(mediaItems))
//  }
//
//  @OptIn(UnstableApi::class) // MediaSession.MediaItemsWithStartPosition
//  override fun onSetMediaItems(
//    mediaSession: MediaSession,
//    browser: MediaSession.ControllerInfo,
//    mediaItems: List<MediaItem>,
//    startIndex: Int,
//    startPositionMs: Long,
//  ): ListenableFuture<MediaItemsWithStartPosition> {
//    if (mediaItems.size == 1) {
//      // Try to expand a single item to a playlist.
//      maybeExpandSingleItemToPlaylist(mediaItems.first(), startIndex, startPositionMs)?.also {
//        return Futures.immediateFuture(it)
//      }
//    }
//    return Futures.immediateFuture(
//      MediaItemsWithStartPosition(resolveMediaItems(mediaItems), startIndex, startPositionMs)
//    )
//  }
//
//  @OptIn(UnstableApi::class) // onPlaybackResumption callback + MediaItemsWithStartPosition
//  override fun onPlaybackResumption(
//    mediaSession: MediaSession,
//    controller: MediaSession.ControllerInfo,
//  ): ListenableFuture<MediaItemsWithStartPosition> {
//    return CoroutineScope(Dispatchers.Unconfined).future {
//      service.retrieveLastStoredMediaItem()?.let {
//        var extras: Bundle? = null
//        if (it.durationMs != C.TIME_UNSET) {
//          extras = Bundle()
//          extras.putInt(
//            MediaConstants.EXTRAS_KEY_COMPLETION_STATUS,
//            MediaConstants.EXTRAS_VALUE_COMPLETION_STATUS_PARTIALLY_PLAYED,
//          )
//          extras.putDouble(
//            MediaConstants.EXTRAS_KEY_COMPLETION_PERCENTAGE,
//            max(0.0, min(1.0, it.positionMs.toDouble() / it.durationMs)),
//          )
//        }
//        maybeExpandSingleItemToPlaylist(
//            mediaItem =
//              MediaItem.Builder()
//                .setMediaId(it.mediaId)
//                .setMediaMetadata(
//                  MediaMetadata.Builder()
//                    .setArtworkUri(it.artworkOriginalUri.toUri())
//                    .setArtworkData(it.artworkData.toByteArray(), MediaMetadata.PICTURE_TYPE_MEDIA)
//                    .setExtras(extras)
//                    .build()
//                )
//                .build(),
//            startIndex = 0,
//            startPositionMs = it.positionMs,
//          )
//          ?.let {
//            return@future it
//          }
//      }
//      throw IllegalStateException("previous media id not found")
//    }
//  }
//
//  private fun resolveMediaItems(mediaItems: List<MediaItem>): List<MediaItem> {
//    val playlist = mutableListOf<MediaItem>()
//    mediaItems.forEach { mediaItem ->
//      if (mediaItem.mediaId.isNotEmpty()) {
//        MediaItemTree.expandItem(mediaItem)?.let { playlist.add(it) }
//      } else if (mediaItem.requestMetadata.searchQuery != null) {
//        playlist.addAll(MediaItemTree.search(mediaItem.requestMetadata.searchQuery!!))
//      }
//    }
//    return playlist
//  }
//
//  @OptIn(UnstableApi::class) // MediaSession.MediaItemsWithStartPosition
//  private fun maybeExpandSingleItemToPlaylist(
//    mediaItem: MediaItem,
//    startIndex: Int,
//    startPositionMs: Long,
//  ): MediaItemsWithStartPosition? {
//    var playlist = listOf<MediaItem>()
//    var indexInPlaylist = startIndex
//    MediaItemTree.getItem(mediaItem.mediaId)?.apply {
//      if (mediaMetadata.isBrowsable == true) {
//        // Get children browsable item.
//        playlist = MediaItemTree.getChildren(mediaId)
//      } else if (requestMetadata.searchQuery == null) {
//        // Try to get the parent and its children.
//        MediaItemTree.getParentId(mediaId)?.let {
//          playlist =
//            MediaItemTree.getChildren(it).map { childItem ->
//              if (childItem.mediaId == mediaId) MediaItemTree.expandItem(mediaItem)!! else childItem
//            }
//          indexInPlaylist = MediaItemTree.getIndexInMediaItems(mediaId, playlist)
//        }
//      }
//    }
//    if (playlist.isNotEmpty()) {
//      return MediaItemsWithStartPosition(playlist, indexInPlaylist, startPositionMs)
//    }
//    return null
//  }
//
//  override fun onSearch(
//    session: MediaLibraryService.MediaLibrarySession,
//    browser: MediaSession.ControllerInfo,
//    query: String,
//    params: MediaLibraryService.LibraryParams?,
//  ): ListenableFuture<LibraryResult<Void>> {
//    session.notifySearchResultChanged(browser, query, MediaItemTree.search(query).size, params)
//    return Futures.immediateFuture(LibraryResult.ofVoid())
//  }
//
//  override fun onGetSearchResult(
//    session: MediaLibraryService.MediaLibrarySession,
//    browser: MediaSession.ControllerInfo,
//    query: String,
//    page: Int,
//    pageSize: Int,
//    params: MediaLibraryService.LibraryParams?,
//  ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
//    return Futures.immediateFuture(LibraryResult.ofItemList(MediaItemTree.search(query), params))
//  }
//

//}
