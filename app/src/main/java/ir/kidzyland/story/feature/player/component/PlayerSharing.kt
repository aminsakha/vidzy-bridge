package ir.kidzyland.story.feature.player.component

import android.content.Context
import android.content.Intent
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.R
import java.net.URLEncoder

internal fun shareStory(context: Context, storyId: Long, message: UiText) {
    val market = URLEncoder.encode("https://kidzy.land/parandeh", "utf-8")
    val link = "https://kidzy.land/deeplink?schema=parandeh&forceOpenApp=true&market=$market&redirectUrl=/details?productId=$storyId"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message.asString(context) + "\r\n" + link)
    }
    context.startActivity(Intent.createChooser(intent, UiText.StringResource(R.string.share_menu_title).asString(context)))
}
