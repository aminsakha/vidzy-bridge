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
package ir.kidzyland.story.playback.ui.service

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Rating
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService.LibraryParams
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.ListenableFuture


class MediaLibrarySessionCallback(val service: MediaPlaybackService) :
    MediaLibrarySession.Callback {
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

    @Deprecated("Deprecated in Java")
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
        private const val TAG = "StoryMediaLibSession"
        private const val CUSTOM_COMMAND_TOGGLE_SHUFFLE_MODE_ON =
            "android.media3.session.demo.SHUFFLE_ON"
        private const val CUSTOM_COMMAND_TOGGLE_SHUFFLE_MODE_OFF =
            "android.media3.session.demo.SHUFFLE_OFF"
    }

}
