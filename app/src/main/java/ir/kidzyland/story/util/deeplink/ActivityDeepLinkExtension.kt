package ir.kidzyland.story.util.deeplink

import android.app.Activity
import android.net.Uri
import ir.kidzyland.story.model.CategoryUiModel
import ir.kidzyland.story.playback.ui.activity.StoryPlaybackActivity
import ir.kidzyland.story.view.activity.*
import ir.kidzyland.story.view.utils.extension.openUrlInBrowser

fun Activity.handleDeepLink(
    link: String,
    dataUri: Uri,
    onEditProfile: () -> Unit = {},
    onOpenCategory: (CategoryUiModel) -> Unit = {},
    onShowChallengeList: () -> Unit = { ChallengeActivity.showChallenge(this) },
    onOpenBrowser: (String) -> Unit = { openUrlInBrowser(it) },
    isAppAccessEnabled: Boolean = true,
    isLoginEnabled: Boolean = true,
    isChallengeEnabled: Boolean = true,
    onBlockedAppAccess: () -> Unit = {},
    onBlockedLogin: () -> Unit = {},
    onBlockedChallenge: () -> Unit = {},
) {
    if (!isAppAccessEnabled) {
        onBlockedAppAccess()
        return
    }

    when (val destination = DeepLinkParser.parse(link, dataUri)) {
        is DeepLinkDestination.PlayStory ->
            StoryPlaybackActivity.playStory(this, destination.productId)
        is DeepLinkDestination.StoryDetails ->
            StoryDetailsActivity.showStory(this, destination.productId)
        is DeepLinkDestination.OpenCategory -> onOpenCategory(destination.toCategoryUiModel())
        DeepLinkDestination.EditProfile -> if (isLoginEnabled) onEditProfile() else onBlockedLogin()
        DeepLinkDestination.Favourites ->
            if (isLoginEnabled) FavouritesActivity.showFaves(this) else onBlockedLogin()
        DeepLinkDestination.Challenges ->
            if (isChallengeEnabled) onShowChallengeList() else onBlockedChallenge()
        is DeepLinkDestination.OpenBrowser -> onOpenBrowser(destination.link)
        is DeepLinkDestination.MalformedInternalLink -> Unit
    }
}

private fun DeepLinkDestination.OpenCategory.toCategoryUiModel(): CategoryUiModel =
    CategoryUiModel(id = categoryId, categoryTitle = title, imageHash = imageHash)
