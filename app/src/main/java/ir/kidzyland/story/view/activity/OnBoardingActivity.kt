package ir.kidzyland.story.view.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.github.appintro.AppIntro
import com.github.appintro.AppIntroPageTransformerType
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.view.fragment.AppIntroFragment
import ir.kidzyland.story.view.utils.extension.gone

@AndroidEntryPoint
class OnBoardingActivity : AppIntro() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        addSlide(
            AppIntroFragment().setInitialValues(
                R.mipmap.obboarding_one_min,
                R.string.slide_one_title,
                actionButtonText = R.string.app_intro_next_button,
                showActionButton = true
            ) {
                findViewById<View>(R.id.next).performClick()
            }
        )

        addSlide(
            AppIntroFragment().setInitialValues(
                R.mipmap.onboarding_two_min,
                R.string.slide_two_title,
//                R.string.slide_two_description,
                actionButtonText = R.string.app_intro_next_button,
                showActionButton = true
            ) {
                findViewById<View>(R.id.next).performClick()
            }
        )

        addSlide(
            AppIntroFragment().setInitialValues(
                R.mipmap.onboarding_three_min,
                R.string.slide_three_title,
//                description = R.string.slide_three_description,
                showActionButton = true
            ) {
                showNextActivity()
            }
        )

        setTransformer(
            AppIntroPageTransformerType.Parallax(
                titleParallaxFactor = -2.0,
                imageParallaxFactor = 2.0,
                descriptionParallaxFactor = -2.0
            )
        )

        // Toggle Indicator Visibility
        isIndicatorEnabled = true

        // Change Indicator Color
        setIndicatorColor(
            selectedIndicatorColor = ContextCompat.getColor(this, R.color.color_accent),
            unselectedIndicatorColor = ContextCompat.getColor(this, R.color.gray300)
        )

        setNextArrowColor(ContextCompat.getColor(this, R.color.white))
        setBackArrowColor(ContextCompat.getColor(this, R.color.white))

//        setDoneText("@string/app_intro_done_button")
//        setColorDoneText(R.color.color_accent)
        setDoneText("")

        val doneText = findViewById<TextView>(R.id.done)
        doneText.gone()
        val line = findViewById<View>(R.id.bottom_separator)
        line.gone()

        // user can navigate
        isWizardMode = true
//        isSkipButtonEnabled = true

        // fullscreen
        setImmersiveMode()
    }


    override fun onSkipPressed(currentFragment: Fragment?) {
        super.onSkipPressed(currentFragment)
        showNextActivity()
    }

    override fun onDonePressed(currentFragment: Fragment?) {
        super.onDonePressed(currentFragment)
        showNextActivity()
    }

    private fun showNextActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}