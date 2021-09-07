package ir.vidzy.app.view.activity

import android.animation.Animator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.activity.viewModels
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.HomeVideosAdapter
import ir.vidzy.app.view.adapter.MainMenuAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.dialog.EditProfileDialog
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.MainViewModel
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@AndroidEntryPoint
class MainActivity : BaseActivity() {

    private val viewModel: MainViewModel by viewModels()
    private var backedOnce = false

    private var mainMenuVisible = false

    private var editProfileDialog: DialogFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initView()
        initObservers()
    }

    private fun initView() {
        // main menu
        initMainMenu()
        btnMainMenu.setVidzyClickListener {
            animateMainMenu()
        }

        btnShowMore.setVidzyClickListener {
            homeLists.smoothScrollToPosition(2)
        }

        // searchBox
        btnShowSearchBox.setVidzyClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        userFavouritesParent.setVidzyClickListener {
            if (viewModel.isLoggedIn()) {
                startActivity(Intent(this, FavouritesActivity::class.java))
            } else {
                showLoginActivity(true)
            }
        }

        //home lists
        initHomeList()

    }

    private fun initHomeList() {
        val layoutManager = LinearLayoutManager(this)
        homeLists.layoutManager = layoutManager
        homeLists.itemAnimator = DefaultItemAnimator()
        homeLists.setHasFixedSize(true)
        homeLists.adapter = HomeVideosAdapter(arrayListOf(), onClick = { video ->
            SingleVideoActivity.showVideo(this, video)
        })

        homeLists.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                try {
                    if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                        changeShowMoreButtonState(!recyclerView.canScrollVertically(-1))
                    }
                } catch (e: Exception) {
                }
            }
        })
    }

    private fun initMainMenu() {
        val layoutManager = RtlGridLayoutManager(this, 4)
        mainMenuGrid.layoutManager = layoutManager
        mainMenuGrid.itemAnimator = DefaultItemAnimator()
        mainMenuGrid.setHasFixedSize(true)
        mainMenuGrid.adapter = MainMenuAdapter(arrayListOf(), onClick = { serial ->
            SeasonActivity.showSeason(this, serialId = serial.id, serial.name)
        })
        mainMenuGrid.addOnScrollListener(object : EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                viewModel.getAllSerials()
            }
        })
        viewModel.getAllSerials()
    }

    private fun changeShowMoreButtonState(show: Boolean) {
        if (show) {
            btnShowMore.show()
        } else {
            btnShowMore.hide()
        }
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
                    showEditProfileDialog()
                }
            }
        }

        // main menu (serials)
        viewModel.serialsLoading.observe(this) { isLoading ->
            mainMenuLoading.changeState(isLoading)
        }

        viewModel.serialsUpdated.observe(this) { serials ->
            mainMenuGrid.adapter?.let { (it as MainMenuAdapter).addAll(serials) }
        }

        // lists
        viewModel.newQueryVideos.observe(this) { videoGroups ->
            homeLists.adapter?.let { (it as HomeVideosAdapter).addAllToPosition(0, videoGroups) }
        }

        viewModel.newTagsVideos.observe(this) { videoGroups ->
            homeLists.adapter?.let { (it as HomeVideosAdapter).addAll(videoGroups) }
        }

        viewModel.videosLoading.observe(this) {
            homeLoading.changeState(it)
            btnShowMore.changeFadeState(!it)
            if (!it)
                homeLists.unFade()


        }

        // show update app dialog
        viewModel.updateReady.observe(this) { updateModel ->
            if (updateModel.isUpdateReady)
                DialogManager.showUpdateAppDialog(
                    this,
                    updateModel.title,
                    updateModel.description,
                    updateModel.newFeatures,
                    onPositive = {
                        openAppPageInMarket()
                    },
                    onDismiss = {
                        if (updateModel.isForceUpdate)
                            finish()
                    }
                )

        }

        // edit profile
        viewModel.dismissEditProfilePopup.observe(this) { dismiss ->
            if (dismiss) {
                editProfileDialog?.dismiss()
            }
        }

        viewModel.avatars.observe(this) { avatars ->
            editProfileDialog?.let {
                (it as EditProfileDialog).setAvatars(avatars)
            }
        }

        viewModel.userLoggedOut.observe(this) { loggedOut ->
            if (loggedOut) {
                resetApp()
            }
        }

    }

    private fun showEditProfileDialog() {
        editProfileDialog = DialogManager.showEditProfileDialog(
            this,
            viewModel.getUserName(this),
            viewModel.getUserAge(),
            viewModel.getUserAvatar(),
            onNewData = { name, age, avatar ->
                viewModel.updateProfile(name, age, avatar)
            }, viewModel.subscriptionSecondsLeft, onBuySubscription = {
                lifecycleScope.launch {
                    editProfileDialog?.dismiss()
                    delay(1000)
                    DialogManager.showBuySubscriptionDialog(
                        this@MainActivity,
                        BuildConfig.PAYMENT_REDIRECT_URL
                    , goForPayment = { paymentUrl ->
                        openUrlInChromeTab(paymentUrl)
                    } , subscriptionActivated = {
                        viewModel.updateActiveSubscriptionStatus()
                    })
                }
            }, onLogout = {
                showConfirmLogoutDialog()
            })
        viewModel.getAvatars()
    }

    private fun showConfirmLogoutDialog() {
        DialogManager.showConfirmationDialog(this,
            getString(R.string.dialog_logout_message),
            onPositive = {
                viewModel.logout()
            }, onNegative = {
                // just dismiss dialog, do nothing
            })
    }


    /**
     *  MainMenu animations
     */
    private fun closeMainMenuInstantly() {
        mainMenuParent.translationX = resources.getDimensionPixelSize(R.dimen.home_main_menu_grid_translate_x).toFloat()
        mainMenuVisible = false
    }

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
        viewModel.loadHomeVideos()
        viewModel.checkForUpdate()
        viewModel.updateActiveSubscriptionStatus()
    }

    override fun onStart() {
        super.onStart()
        try {
            homeLists.scrollTo(0, 0)
        } catch (e: Exception) {
        }
        closeMainMenuInstantly()
    }

    override fun onBackPressed() {
        if (mainMenuVisible) {
            animateMainMenu()
        } else if (!backedOnce) {
            Toaster.exitMessage(this@MainActivity)
            backedOnce = true
            Handler().postDelayed({
                backedOnce = false
            }, 3000)
        } else {
            finish()
        }
    }

}