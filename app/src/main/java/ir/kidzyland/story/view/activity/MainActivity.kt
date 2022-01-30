package ir.kidzyland.story.view.activity

import android.os.Bundle
import android.view.ViewTreeObserver
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.kidzyland.story.databinding.ActivityMainBinding
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.viewmodel.MainViewModel


@AndroidEntryPoint
class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        binding.bgImage.viewTreeObserver.addOnGlobalLayoutListener(object :
            OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                binding.bgImage.viewTreeObserver.removeOnGlobalLayoutListener(this)
                Logger.d("MainActivity", "width = ${binding.bgImage.width}")
                Logger.d("MainActivity", "height = ${binding.bgImage.height}")
                initView()
                positioningStories()
            }
        })

        binding.profileButton.setStoryClickListener {
            showLoginActivity(true)
        }

    }

    private fun positioningStories() {
        val xRatio = binding.bgImage.width / 3600
        val yRatio = binding.bgImage.height / 360
        //val xRatio = 2.6f


        binding.story1.translationX = 178f * xRatio
        binding.story1.translationY = 97f * yRatio

        binding.story2.translationX = 286f * xRatio
        binding.story2.translationY = 36f * yRatio

        binding.story3.translationX = 277f * xRatio
        binding.story3.translationY = 214f * yRatio

        binding.story4.translationX = 443f * xRatio
        binding.story4.translationY = 264f * yRatio

        binding.story5.translationX = 457f * xRatio
        binding.story5.translationY = 161f * yRatio

        binding.story6.translationX = 636f * xRatio
        binding.story6.translationY = 29f * yRatio

        binding.story7.translationX = 712f * xRatio
        binding.story7.translationY = 120f * yRatio

        binding.story8.translationX = 867f * xRatio
        binding.story8.translationY = 140f * yRatio

        binding.story9.translationX = 986f * xRatio
        binding.story9.translationY = 221f * yRatio

        binding.story10.translationX = 1133f * xRatio
        binding.story10.translationY = 245f * yRatio

        binding.story11.translationX = 1215f * xRatio
        binding.story11.translationY = 63f * yRatio

        binding.story12.translationX = 1384f * xRatio
        binding.story12.translationY = 44f * yRatio

        binding.story13.translationX = 1496f * xRatio
        binding.story13.translationY = 67f * yRatio

        binding.story14.translationX = 1526f * xRatio
        binding.story14.translationY = 180f * yRatio

        binding.story15.translationX = 1631f * xRatio
        binding.story15.translationY = 78f * yRatio

        binding.story16.translationX = 1730f * xRatio
        binding.story16.translationY = 256f * yRatio

        binding.story17.translationX = 1864f * xRatio
        binding.story17.translationY = 258f * yRatio

        binding.story18.translationX = 1925f * xRatio
        binding.story18.translationY = 84f * yRatio

        binding.story19.translationX = 1965f * xRatio
        binding.story19.translationY = 194f * yRatio

        binding.story20.translationX = 2073f * xRatio
        binding.story20.translationY = 98f * yRatio

        binding.story21.translationX = 2157f * xRatio
        binding.story21.translationY = 267f * yRatio

        binding.story22.translationX = 2228f * xRatio
        binding.story22.translationY = 171f * yRatio

        binding.story23.translationX = 2333f * xRatio
        binding.story23.translationY = 82f * yRatio

        binding.story24.translationX = 2539f * xRatio
        binding.story24.translationY = 144f * yRatio

        binding.story25.translationX = 2599f * xRatio
        binding.story25.translationY = 231f * yRatio

        binding.story26.translationX = 2712f * xRatio
        binding.story26.translationY = 156f * yRatio

        binding.story27.translationX = 2826f * xRatio
        binding.story27.translationY = 181f * yRatio

        binding.story28.translationX = 2958f * xRatio
        binding.story28.translationY = 162f * yRatio

        binding.story29.translationX = 2984f * xRatio
        binding.story29.translationY = 54f * yRatio

        binding.story30.translationX = 3065f * xRatio
        binding.story30.translationY = 204f * yRatio

        binding.story31.translationX = 3305f * xRatio
        binding.story31.translationY = 42f * yRatio

        binding.story32.translationX = 3314f * xRatio
        binding.story32.translationY = 262f * yRatio

        binding.story33.translationX = 3336f * xRatio
        binding.story33.translationY = 166f * yRatio

        binding.story34.translationX = 3425f * xRatio
        binding.story34.translationY = 90f * yRatio

        binding.story35.translationX = 3592f * xRatio
        binding.story35.translationY = 96f * yRatio

    }


    private fun initView() {

    }


}