package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import ir.kidzyland.story.databinding.FragmentIntroBinding

class AppIntroFragment: Fragment() {

    @DrawableRes
    private var imageRes: Int = 0
    @StringRes
    private var titleRes: Int = 0
    @StringRes
    private var descriptionRes: Int = 0

    private lateinit var binding: FragmentIntroBinding

    fun setInitialValues(
        @DrawableRes image: Int,
        @StringRes title: Int,
        @StringRes description: Int,
    ) : AppIntroFragment {
        imageRes = image
        titleRes = title
        descriptionRes = description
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
            title.setText(titleRes)
            description.setText(descriptionRes)
        }

    }

}