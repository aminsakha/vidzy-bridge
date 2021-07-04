package ir.vidzy.app.view.activity

import android.animation.Animator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.recyclerview.widget.DefaultItemAnimator
import ir.vidzy.app.R
import ir.vidzy.app.model.CategoryModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.MainMenuAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import kotlinx.android.synthetic.main.activity_main.*


class MainActivity : BaseActivity() {

    private var mainMenuVisible = false
    private var searchBoxVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initView()
        initObservers()
    }

    private fun initView() {
        btnMainMenu.setOnClickListener {
            animateMainMenu()
        }

        userAvatarParent.setOnClickListener {  }

        btnShowSearchBox.setOnClickListener {
            if (searchBoxVisible) {
                edtSearchFor.gone()
            } else {
                edtSearchFor.show()
            }
            searchBoxVisible = !searchBoxVisible
        }

        initMainMenu(mutableListOf())
    }

    private fun initMainMenu(categories: MutableList<CategoryModel>) {
        val layoutManager = RtlGridLayoutManager(this, 4)
        mainMenuGrid.layoutManager = layoutManager
        mainMenuGrid.itemAnimator = DefaultItemAnimator()
        mainMenuGrid.setHasFixedSize(true)
        mainMenuGrid.adapter = MainMenuAdapter(categories, onClick = { category ->

        })
    }

    /**
     * Observers
     */

    private fun initObservers() {

    }

    /**
     *  MainMenu animations
     */
    private fun animateMainMenu() {
        val mainMenuAnimator = if (mainMenuVisible) {
            ValueAnimator.ofFloat(
                0f,
                resources.getDimensionPixelSize(R.dimen.home_main_menu_grid_translate_x).toFloat()
            )
        } else {
            ValueAnimator.ofFloat(
                resources.getDimensionPixelSize(R.dimen.home_main_menu_grid_translate_x).toFloat(), 0f
            )
        }

        mainMenuAnimator?.apply {
            duration = 500L
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { animation ->
                try {
                    mainMenuParent.translationX = animation.animatedValue as Float
                } catch (e: Exception) {
                }
            }

            addListener(object : Animator.AnimatorListener {
                override fun onAnimationStart(p0: Animator?) {
                }

                override fun onAnimationEnd(p0: Animator?) {
                    mainMenuVisible = !mainMenuVisible
                }

                override fun onAnimationCancel(p0: Animator?) {

                }

                override fun onAnimationRepeat(p0: Animator?) {
                }

            })

            start()
        }
    }

}