package ir.kidzyland.story.view.widget

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatDelegate
import ir.kidzyland.story.databinding.WidgetSmallStoryBinding
import ir.kidzyland.story.model.StoryPosition
import ir.kidzyland.story.view.utils.extension.hide
import ir.kidzyland.story.view.utils.extension.loadHomePageStoryImages
import ir.kidzyland.story.view.utils.extension.show

@SuppressLint("ViewConstructor")
class StoryImageView(
    context: Context,
    imageHash: String?,
    storyPosition: StoryPosition,
) : FrameLayout(context) {

    private var binding: WidgetSmallStoryBinding =
        WidgetSmallStoryBinding.inflate(LayoutInflater.from(context), this, true)


    init {
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
        initialView(imageHash, storyPosition)
    }


    private fun initialView(
        imageHash: String?,
        storyPosition: StoryPosition
    ) {
        this.translationX = storyPosition.xPosition
        this.translationY = storyPosition.yPosition

        imageHash?.let {
            binding.storyImage.loadHomePageStoryImages(hash = it)
        }
    }

    fun showIcon() {
        binding.iconNew.show()
    }

    fun showDownloadedIcon(isStoryDownloaded: Boolean) {
        if (isStoryDownloaded) binding.iconDownloaded.show() else binding.iconDownloaded.hide()
    }
}