package ir.kidzyland.story.view.widget

import android.annotation.SuppressLint
import android.content.Context
import android.view.View
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.AppCompatImageView
import ir.kidzyland.story.R
import ir.kidzyland.story.model.StoryPosition
import ir.kidzyland.story.view.utils.extension.loadThumbNailWithRoundedCorners

@SuppressLint("ViewConstructor")
class StoryImageView(
    context: Context,
    imageHash: String?,
    storyPosition: StoryPosition,
) : FrameLayout(context) {

    private var storyImage: AppCompatImageView


    init {
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
        val parent = View.inflate(context, R.layout.widget_small_story, this)
        storyImage = parent.findViewById(R.id.storyImage)
        initialView(imageHash, storyPosition)

    }


    private fun initialView(
        imageHash: String?,
        storyPosition: StoryPosition
    ) {
        this.translationX = storyPosition.xPosition
        this.translationY = storyPosition.yPosition

        imageHash?.let { hash ->
            storyImage.loadThumbNailWithRoundedCorners(
                hash,
                context.resources.getDimensionPixelOffset(R.dimen.story_main_corner_size)
            )
        }
    }
}