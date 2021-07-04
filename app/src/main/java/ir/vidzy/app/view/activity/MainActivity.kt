package ir.vidzy.app.view.activity

import android.animation.Animator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.model.CategoryModel
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.MainMenuAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.MainViewModel
import kotlinx.android.synthetic.main.activity_main.*


@AndroidEntryPoint
class MainActivity : BaseActivity() {

    private val viewModel: MainViewModel by viewModels()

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
        viewModel.profileUpdated.observe(this) { user ->

        }

        viewModel.notLoggedIn.observe(this) { notLoggedIn ->
            if (notLoggedIn) {
                userAvatarParent.setVidzyClickListener {
                    showLoginActivity(true)
                }
            } else {
                userAvatarParent.setVidzyClickListener {
                    DialogManager.showEditProfileDialog(
                        this,
                        "",
                        0,
                        "",
                        onNewData = { name, age, avatar ->

                        })
                }
            }
        }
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
                resources.getDimensionPixelSize(R.dimen.home_main_menu_grid_translate_x).toFloat(),
                0f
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

    override fun onResume() {
        super.onResume()

        viewModel.getProfile()
    }

}