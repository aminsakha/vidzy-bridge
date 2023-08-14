package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import ir.kidzyland.story.databinding.FragmentIntroBinding
import ir.kidzyland.story.view.utils.extension.gone
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.view.utils.extension.show

class AppIntroFragment : Fragment() {

    @DrawableRes
    private var imageRes: Int = 0

    @StringRes
    private var titleRes: Int? = null

    @StringRes
    private var descriptionRes: Int? = null

    @StringRes
    private var actionButtonText: Int? = null

    private var showActionButton: Boolean = false
    private var onAction: (() -> Unit)? = null

    private lateinit var binding: FragmentIntroBinding

    fun setInitialValues(
        @DrawableRes image: Int,
        @StringRes title: Int? = null,
        @StringRes description: Int? = null,
        @StringRes actionButtonText: Int? = null,
        showActionButton: Boolean = false,
        onAction: (() -> Unit)? = null
    ): AppIntroFragment {
        imageRes = image
        titleRes = title
        descriptionRes = description
        this.actionButtonText = actionButtonText
        this.showActionButton = showActionButton
        this.onAction = onAction
        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentIntroBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.apply {
            image.setImageResource(imageRes)

            if (titleRes != null)
                title.show()
            else
                title.gone()

            titleRes?.let {
                title.setText(it)
            }
            descriptionRes?.let {
                description.setText(it)
            }

            actionButtonText?.let {
                btnStart.text = getString(it)
            }

            if (showActionButton) {
                btnStartParent.apply {
                    show()
                    setStoryClickListener {
                        onAction?.let { it1 -> it1() }
                    }
                }
            }
        }

    }

}