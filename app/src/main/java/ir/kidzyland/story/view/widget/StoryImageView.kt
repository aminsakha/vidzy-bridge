package ir.kidzyland.story.view.widget

import android.annotation.SuppressLint
import android.content.Context
import android.view.View
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.AppCompatImageView
import ir.kidzyland.story.R
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.StoryPosition
import ir.kidzyland.story.view.utils.extension.loadImageWithRoundedCorners
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

// FIXME : remove story model from constructor and setClickListener on StoryImageView
@SuppressLint("ViewConstructor")
class StoryImageView(
    context: Context,
    storyModel: StoryModel,
    storyPosition: StoryPosition,
    onStoryClicked: (StoryModel) -> Unit
) : FrameLayout(context) {

    private var storyImage: AppCompatImageView


    init {
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
        val parent = View.inflate(context, R.layout.widget_small_story, this)
        storyImage = parent.findViewById(R.id.storyImage)
        initialView(storyModel, storyPosition, onStoryClicked)

    }


    private fun initialView(
        storyModel: StoryModel,
        storyPosition: StoryPosition,
        onStoryClicked: (StoryModel) -> Unit
    ) {
        this.translationX = storyPosition.xPosition
        this.translationY = storyPosition.yPosition

        storyModel.let { story ->
            storyImage.loadImageWithRoundedCorners(
                story.coverImage,
                context.resources.getDimensionPixelOffset(R.dimen.story_main_corner_size)
            )
            this.setStoryClickListener {
                onStoryClicked(story)
            }
        }
    }
}