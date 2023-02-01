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
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.openUrlInBrowser
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.view.adapter.FilmBannerAdapter
import ir.vidzy.app.view.adapter.FilmsAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.FilmsViewModel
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

    private fun initViews() {


        val bannerLayoutManager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, true)
        bannersList.apply {
            layoutManager = bannerLayoutManager
            itemAnimator = DefaultItemAnimator()
//            setHasFixedSize(true)
            adapter = FilmBannerAdapter(mutableListOf(), onClick = { banner ->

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
            })
        }

        closeBtn.setVidzyClickListener {
            onBackPressed()
        }

        viewModel.loading.observe(this) { isLoading ->
            filmsLoading.changeState(isLoading)
        }

    }

    private fun initObservers() {

        viewModel.filmBanners.observe(this) { banners ->
            bannersList.adapter?.let { (it as FilmBannerAdapter).addAll(banners) }
        }

        viewModel.films.observe(this) { films ->
            filmsList.adapter?.let { (it as FilmsAdapter).addAll(films) }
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
}