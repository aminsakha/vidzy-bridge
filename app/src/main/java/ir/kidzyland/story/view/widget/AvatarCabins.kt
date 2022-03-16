package ir.kidzyland.story.view.widget

import android.annotation.SuppressLint
import android.content.Context
import android.view.View
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.AppCompatImageView
import ir.kidzyland.story.R
import ir.kidzyland.story.view.utils.extension.loadAvatar

@SuppressLint("ViewConstructor")
class AvatarCabins(
    context: Context,
    avatarHash: String?
) : FrameLayout(context) {

    private var avatarImage: AppCompatImageView


    init {
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
        val parent = View.inflate(context, R.layout.row_avatar_cabins, this)
        avatarImage = parent.findViewById(R.id.avatarImage)
        initialView(avatarHash)

    }


    private fun initialView(
        imageHash: String?
    ) {
        imageHash?.let { hash ->
            avatarImage.loadAvatar(hash)
        }
    }
}