package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.FilmBannerAdapter
import ir.vidzy.app.view.adapter.FilmsAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.FilmsViewModel
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.exitButton
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.renewalButton
import kotlinx.android.synthetic.main.activity_collection.usageTimerLockView
import kotlinx.android.synthetic.main.activity_films.*

@AndroidEntryPoint
class FilmsActivity : BaseActivity() {


    companion object {

        private const val ACTION_BUY_SUBSCRIPTION = "subscription"
        private const val ACTION_OPEN_FILM = "films"
        private const val ACTION_OPEN_SEASON = "episodes"
        private const val ACTION_OPEN_SERIAL = "seasons"
        private const val ACTION_EDIT_PROFILE = "profile"
        private const val ACTION_OPEN_SUBSCRIPTION = "users/subscription"

        private const val REDIRECT_URL_KEY = "redirectUrl"

        private const val TOAST_DELAY_TIME: Long = 1000
        private const val DEEPLINK_DOMAIN = "kidzy.land"


        fun showMoviesActivity(context: Context) {
            context.startActivity(Intent(context, FilmsActivity::class.java))
        }

    }

    private val viewModel: FilmsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_films)

        initViews()
        initObservers()
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level == android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE) {
            GlideApp.get(this).clearMemory()
        } else if (level == android.content.ComponentCallbacks2.TRIM_MEMORY_MODERATE) {
            GlideApp.with(this).onTrimMemory(TRIM_MEMORY_MODERATE)
        }
    }

    private fun initViews() {

        initializeUsageTimerLocker(usageTimerLockView.renewalButton, usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            },
            onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })


        val bannerLayoutManager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, true)
        bannersList.apply {
            layoutManager = bannerLayoutManager
            itemAnimator = DefaultItemAnimator()
//            setHasFixedSize(true)
            adapter = FilmBannerAdapter(mutableListOf(), onClick = { banner ->
                viewModel.sendClickOnFilmBanner()
                if (!banner.link.isNullOrEmpty()) {
                    if (banner.link.contains(DEEPLINK_DOMAIN)) {
                        handleDeepLink(banner.link, Uri.parse(banner.link))
                    } else {
                        openUrlInBrowser(banner.link)
                    }
                }

            })
        }

        val rowCount = 4
        val filmLayoutManager = RtlGridLayoutManager(this, rowCount)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * (2 * resources.getDimensionPixelSize(R.dimen.margin_padding_small)) - resources.getDimensionPixelSize(
                R.dimen.margin_padding_xxNormal
            )) / rowCount



        filmsList.apply {
            layoutManager = filmLayoutManager
            itemAnimator = DefaultItemAnimator()
            adapter = FilmsAdapter(itemWidth, mutableListOf(), onClick = { film ->
                SingleVideoActivity.showVideo(this@FilmsActivity, film)
            }, this@FilmsActivity)
        }

        filmsList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(filmLayoutManager) {
            override fun onLoadMore() {
                viewModel.getAllFilms("")
            }
        })

        btnBack.setVidzyClickListener {
            onBackPressed()
        }

    }

    private fun initObservers() {


        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                usageTimerLockView.show()
            } else {
                usageTimerLockView.gone()
            }
        }

        viewModel.showRateDialog.observe(this) { isAllowed ->
            if (isAllowed) {
                DialogManager.showRateDialog(this,
                    onGoAction = {
                        this.giveMarketRate()
                        viewModel.setDontShowDate()
                    }, onRememberMe = {
                        viewModel.setRememberMeDate()
                    }, onDontShowAction = {
                        viewModel.setDontShowDate()
                    })
            }
        }

        viewModel.getInternetConnection().observe(this) {
            DialogManager.showOfflineDialog(
                this,
                onDownloadsAction = {
                    DownloadVideoActivity.showDownloadActivity(
                        this,
                        DownloadVideoActivity.State.OFFLINE_MODE
                    )
                },
                onTryAgainAction = {
                    viewModel.getAllFilms("")
                })
        }

        viewModel.filmBanners.observe(this) { banners ->
            bannersList.adapter?.let { (it as FilmBannerAdapter).addAll(banners) }
        }

        viewModel.films.observe(this) { films ->
            if (films.size > 0)
                filmsList.adapter?.let { (it as FilmsAdapter).addAll(films) }
        }

        viewModel.filmEmptyState.observe(this) { state ->
            when (state) {
                EmptyStateCause.Internet -> showNoInternetEmptyState()
                EmptyStateCause.None -> hideEmptyState()
                else -> showServerEmptyState()
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            filmsLoading.changeState(isLoading)
        }

        viewModel.noVideosFound.observe(this) {
            if (it) {
                filmsNoData.unFade()
                bannersList.unFade()

            } else {
                filmsNoData.fade()
                bannersList.fade()
            }
        }

    }

    private fun handleIntentData(intent: Intent?) {
        // check for payment or deep link data
        intent?.data?.apply {
            handleDeepLink(this.toString(), this)
        }
    }

    private fun handleDeepLink(link: String, dataUri: Uri? = null) {
        when {
            link.contains(ACTION_OPEN_SUBSCRIPTION, ignoreCase = true) -> {
                var subscriptionId: Long? = null
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        subscriptionId = it.toLong()
                    } catch (e: NumberFormatException) {
                        Logger.e(e)
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        subscriptionId = it.toLong()
                    } catch (e: NumberFormatException) {
                        Logger.e(e)
                    }
                }

                SubscriptionActivity.showSubscription(
                    this,
                    redirectUrl = BuildConfig.PAYMENT_REDIRECT_URL,
                    selectedSubscriptionId = subscriptionId
                )
            }

            link.contains(MainActivity.ACTION_BUY_SUBSCRIPTION, ignoreCase = true) -> {
//                dataUri?.let { viewModel.extractionDataFromPaymentUri(it) }
            }

            link.contains(ACTION_OPEN_FILM, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        SingleVideoActivity.showVideo(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        SingleVideoActivity.showVideo(this, it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_OPEN_SEASON, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        SeasonActivity.showSeason(this, seasonId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        SeasonActivity.showSeason(this, seasonId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_OPEN_SERIAL, ignoreCase = true) -> {
                dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')?.let {
                    try {
                        SeasonActivity.showSerial(this, serialId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                } ?: dataUri?.lastPathSegment?.let {
                    try {
                        SeasonActivity.showSerial(this, serialId = it.toLong())
                    } catch (e: NumberFormatException) {
                        finish()
                    }
                }
            }

            link.contains(ACTION_EDIT_PROFILE, ignoreCase = true) -> {
                ProfileActivity.showProfile(this)
            }
        }
    }


    private fun showNoInternetEmptyState() {
        filmsNoData.setData(
            R.drawable.bg_connection_error_fullscreen,
            R.string.error_no_network,
            R.string.retry, backClickListener = {
                finish()
            }, buttonClickListener = {
                hideEmptyState()
                viewModel.getAllFilms("")
            }
        )
        filmsNoData.show()
    }

    private fun hideEmptyState() {
        filmsNoData.hide()
    }

    private fun showServerEmptyState() {
        filmsNoData.setData(
            R.drawable.bg_server_error_fullscreen,
            R.string.error_server_timeout,
            R.string.retry, backClickListener = {
                finish()
            }, buttonClickListener = {
                hideEmptyState()
                viewModel.getAllFilms("")
            })

        filmsNoData.show()
    }
}