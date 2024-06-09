package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.SerialModel
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.view.adapter.CharactersAdapter
import ir.vidzy.app.view.adapter.CollectionListAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.CollectionViewModel
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.exitButton
import kotlinx.android.synthetic.main.activity_base_timer_is_finished.view.renewalButton
import kotlinx.android.synthetic.main.activity_collection.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@AndroidEntryPoint
class CollectionActivity : BaseActivity() {


    companion object {

        fun showCollectionActivity(context: Context) {
            context.startActivity(Intent(context, CollectionActivity::class.java))
        }

    }

    private val viewModel: CollectionViewModel by viewModels()

    private lateinit var collectionAdapter: CollectionListAdapter

    private var selectedAgeRange: AgeRange = AgeRange.NONE
    private val collectionItems: ArrayList<SerialModel> = arrayListOf()

    /*    private val isBannerTypeUI: Boolean =
            BuildConfig.FLAVOR == "bazaar" || BuildConfig.FLAVOR == "direct" || BuildConfig.FLAVOR == "podbox"*/

    private val isBannerTypeUI: Boolean = true
    private var isAgeRangeInitialized = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_collection)

        initViews()
        initObservers()

    }

    override fun onResume() {
        super.onResume()
        Logger.d("tst", "onResume collection")
    }

    override fun onPause() {
        super.onPause()

        Logger.d("tst", "onPause collection")

    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level == android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE) {
            GlideApp.get(this).clearMemory()
        } else if (level == android.content.ComponentCallbacks2.TRIM_MEMORY_MODERATE) {
            GlideApp.with(this).onTrimMemory(TRIM_MEMORY_MODERATE)
        }
    }

    override fun onBackPressed() {

        if (selectedAgeRange!=AgeRange.NONE){
            selectedAgeRange = AgeRange.NONE
            collectionAdapter.clear()
            collectionAdapter.addAll(collectionItems)
            imageAgaRange_2_5.background = getDrawable(R.color.transparent)
            imageAgaRange_6_9.background = getDrawable(R.color.transparent)
            imageAgaRange_10_plus.background = getDrawable(R.color.transparent)
            changeCollectionListTopMargin(false)
            triangle_10.gone()
            triangle_2.gone()
            triangle_6.gone()
            return
        }

        super.onBackPressed()

    }

    private fun initViews() {

        initializeUsageTimerLocker(
            usageTimerLockView.renewalButton,
            usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            }, onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        viewModel.enterCollectionActivity()
        val rowCount = 5
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        collectionList.layoutManager = layoutManager
        collectionList.itemAnimator = DefaultItemAnimator()
        collectionList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_xNormal)) / rowCount

        collectionAdapter =
            CollectionListAdapter(itemWidth, arrayListOf(), onClick = { serial ->
                SeasonActivity.showSerial(this, serialId = serial.id, serial.name)
            }, this)

        val bannerWidth =
            (windowManager.defaultDisplay.width - 3 * (2 * resources.getDimensionPixelSize(R.dimen.margin_padding_tiny)) - 2 * resources.getDimensionPixelSize(
                R.dimen.margin_padding_xNormal
            ) - 2 * resources.getDimensionPixelSize(R.dimen.margin_padding_normal)) / 2.8
        val bannerHeight = bannerWidth / 3

        bannerPic_6_9.layoutParams.height = bannerHeight.toInt()
        bannerPic_2_5.layoutParams.height = bannerHeight.toInt()
        bannerPic_10_plus.layoutParams.height = bannerHeight.toInt()

        collectionList.adapter = collectionAdapter

        collectionList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                viewModel.getAllSerials()
            }
        })

        btnBack.setTvFocusableChange()
        btnBack.setVidzyClickListener {
            onBackPressed()
        }

        // buttons
        ageRangeHolder_2_5.setTvFocusableChange()
        ageRangeHolder_2_5.setVidzyClickListener {
            if (selectedAgeRange != AgeRange.AGE_2_5) {
                viewModel.clickCollectionAgeRangeNotBannerEvent("AGE_2_5")
                var list: ArrayList<SerialModel>? = arrayListOf()

                for (item in collectionItems)
                    if (item.ageRange in 2..5)
                        list!!.add(item)

                collectionAdapter.clear()
                collectionAdapter.addAll(list)
                selectedAgeRange = AgeRange.AGE_2_5
                ageRangeHolder_2_5.background = getDrawable(R.drawable.bg_age_range_2_5)
                ageRangeHolder_10_plus.background =
                    getDrawable(R.drawable.bg_age_range_icon_white)
                ageRangeHolder_6_9.background = getDrawable(R.drawable.bg_age_range_icon_white)
            } else {
                selectedAgeRange = AgeRange.NONE
                collectionAdapter.clear()
                collectionAdapter.addAll(collectionItems)
                ageRangeHolder_2_5.background = getDrawable(R.drawable.bg_age_range_icon_white)
            }
        }

        ageRangeHolder_10_plus.setTvFocusableChange()
        ageRangeHolder_10_plus.setVidzyClickListener {
            if (selectedAgeRange != AgeRange.AGE_10_PLUS) {
                viewModel.clickCollectionAgeRangeNotBannerEvent("AGE_10_PLUS")
                var list: ArrayList<SerialModel>? = arrayListOf()

                for (item in collectionItems)
                    if (item.ageRange >= 10)
                        list!!.add(item)

                collectionAdapter.clear()
                collectionAdapter.addAll(list)
                selectedAgeRange = AgeRange.AGE_10_PLUS
                ageRangeHolder_10_plus.background = getDrawable(R.drawable.bg_age_range_10_plus)
                ageRangeHolder_6_9.background = getDrawable(R.drawable.bg_age_range_icon_white)
                ageRangeHolder_2_5.background = getDrawable(R.drawable.bg_age_range_icon_white)
            } else {
                selectedAgeRange = AgeRange.NONE
                collectionAdapter.clear()
                collectionAdapter.addAll(collectionItems)
                ageRangeHolder_10_plus.background =
                    getDrawable(R.drawable.bg_age_range_icon_white)
            }
        }

        ageRangeHolder_6_9.setTvFocusableChange()
        ageRangeHolder_6_9.setVidzyClickListener {
            if (selectedAgeRange != AgeRange.AGE_6_9) {
                viewModel.clickCollectionAgeRangeNotBannerEvent("AGE_6_9")
                var list: ArrayList<SerialModel>? = arrayListOf()

                for (item in collectionItems)
                    if (item.ageRange in 6..9)
                        list!!.add(item)

                collectionAdapter.clear()
                collectionAdapter.addAll(list)
                selectedAgeRange = AgeRange.AGE_6_9
                ageRangeHolder_6_9.background = getDrawable(R.drawable.bg_age_range_6_9)
                ageRangeHolder_10_plus.background =
                    getDrawable(R.drawable.bg_age_range_icon_white)
                ageRangeHolder_2_5.background = getDrawable(R.drawable.bg_age_range_icon_white)
            } else {
                selectedAgeRange = AgeRange.NONE
                collectionAdapter.clear()
                collectionAdapter.addAll(collectionItems)
                ageRangeHolder_6_9.background = getDrawable(R.drawable.bg_age_range_icon_white)
            }
        }


        // banners
        bannerAgeRangeHolder_2_5.setTvFocusableChange()
        bannerAgeRangeHolder_2_5.setVidzyClickListener {
            if (selectedAgeRange != AgeRange.AGE_2_5) {
                viewModel.clickCollectionAgeRangeBannerEvent("AGE_2_5")
                var list: ArrayList<SerialModel>? = arrayListOf()

                for (item in collectionItems)
                    if (item.ageRange in 2..5)
                        list!!.add(item)

                collectionAdapter.clear()
                collectionAdapter.addAll(list)
                selectedAgeRange = AgeRange.AGE_2_5
                changeCollectionListTopMargin(true)
                imageAgaRange_2_5.background = getDrawable(R.drawable.bg_banner_age_range)
                imageAgaRange_10_plus.background = getDrawable(R.color.transparent)
                imageAgaRange_6_9.background = getDrawable(R.color.transparent)
                triangle_10.gone()
                triangle_2.show()
                triangle_6.gone()
            } else {
                changeCollectionListTopMargin(false)
                selectedAgeRange = AgeRange.NONE
                collectionAdapter.clear()
                collectionAdapter.addAll(collectionItems)
                imageAgaRange_2_5.background = getDrawable(R.color.transparent)
                triangle_2.gone()
            }
        }

        bannerAgeRangeHolder_6_9.setTvFocusableChange()
        bannerAgeRangeHolder_6_9.setVidzyClickListener {
            if (selectedAgeRange != AgeRange.AGE_6_9) {
                viewModel.clickCollectionAgeRangeBannerEvent("AGE_6_9")
                var list: ArrayList<SerialModel>? = arrayListOf()

                for (item in collectionItems)
                    if (item.ageRange in 6..9)
                        list!!.add(item)

                collectionAdapter.clear()
                collectionAdapter.addAll(list)
                selectedAgeRange = AgeRange.AGE_6_9
                changeCollectionListTopMargin(true)
                imageAgaRange_6_9.background = getDrawable(R.drawable.bg_banner_age_range)
                imageAgaRange_10_plus.background = getDrawable(R.color.transparent)
                imageAgaRange_2_5.background = getDrawable(R.color.transparent)
                triangle_10.gone()
                triangle_6.show()
                triangle_2.gone()
            } else {
                selectedAgeRange = AgeRange.NONE
                collectionAdapter.clear()
                collectionAdapter.addAll(collectionItems)
                imageAgaRange_6_9.background = getDrawable(R.color.transparent)
                changeCollectionListTopMargin(false)
                triangle_6.gone()
            }
        }

        bannerAgeRangeHolder_10_plus.setTvFocusableChange()
        bannerAgeRangeHolder_10_plus.setVidzyClickListener {
            if (selectedAgeRange != AgeRange.AGE_10_PLUS) {
                viewModel.clickCollectionAgeRangeBannerEvent("AGE_10_PLUS")
                var list: ArrayList<SerialModel>? = arrayListOf()

                for (item in collectionItems)
                    if (item.ageRange >= 10)
                        list!!.add(item)

                collectionAdapter.clear()
                collectionAdapter.addAll(list)
                selectedAgeRange = AgeRange.AGE_10_PLUS
                changeCollectionListTopMargin(true)
                imageAgaRange_10_plus.background = getDrawable(R.drawable.bg_banner_age_range)
                imageAgaRange_2_5.background = getDrawable(R.color.transparent)
                imageAgaRange_6_9.background = getDrawable(R.color.transparent)
                triangle_6.gone()
                triangle_10.show()
                triangle_2.gone()
            } else {
                changeCollectionListTopMargin(false)
                selectedAgeRange = AgeRange.NONE
                collectionAdapter.clear()
                collectionAdapter.addAll(collectionItems)
                imageAgaRange_10_plus.background = getDrawable(R.color.transparent)
                triangle_10.gone()
            }
        }


        collectionList.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                if (!recyclerView.canScrollVertically(1) && dy > 0) {
                    //send event to firebase
                    viewModel.sendCollectionScreenEndListEvent()
                }
            }
        })

        val characterLayoutManager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, true)
        charactersList.layoutManager = characterLayoutManager
        charactersList.itemAnimator = DefaultItemAnimator()
        charactersList.setHasFixedSize(true)
        charactersList.adapter = CharactersAdapter(mutableListOf(), onClick = { character ->
            // got to character page
            GridVideoListActivity.showCharacterVideosActivity(this, character.title)
        })

        charactersList.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                if (!recyclerView.canScrollVertically(1) && dy > 0) {
                    //send event to firebase
                    viewModel.sendCharactersScreenEndListEvent()
                }
            }
        })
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
            if (it)
                DialogManager.showOfflineDialog(
                    this,
                    onDownloadsAction = {
                        DownloadVideoActivity.showDownloadActivity(
                            this,
                            DownloadVideoActivity.State.OFFLINE_MODE
                        )
                    },
                    onTryAgainAction = {
                        viewModel.getAllSerials()
                    })
        }

        viewModel.loading.observe(this) { isLoading ->
            collectionLoading.changeState(isLoading)
        }

        viewModel.serialsUpdated.observe(this) { videos ->
            collectionItems.addAll(videos)
            if (videos.isNotEmpty() && !isAgeRangeInitialized) {
                initializeBannerUi()
                isAgeRangeInitialized = true
            }
            if (selectedAgeRange == AgeRange.NONE)
                collectionList.adapter?.let { (it as CollectionListAdapter).addAll(videos) }
            else {
                var list: ArrayList<SerialModel>? = arrayListOf()
                when (selectedAgeRange) {
                    AgeRange.AGE_2_5 -> {
                        for (item in videos)
                            if (item.ageRange in 2..5)
                                list!!.add(item)
                    }

                    AgeRange.AGE_6_9 -> {
                        for (item in videos)
                            if (item.ageRange in 6..9)
                                list!!.add(item)
                    }

                    AgeRange.AGE_10_PLUS -> {
                        for (item in videos)
                            if (item.ageRange >= 10)
                                list!!.add(item)
                    }
                }

                collectionAdapter.addAll(list)
            }

        }

        viewModel.charactersUpdated.observe(this) { characters ->
            charactersList.adapter?.let { (it as CharactersAdapter).addAll(characters) }
        }

        viewModel.hasAnyCharacter.observe(this) {
            if (!it) {
                charactersList.visibility = View.GONE
            } else {
                charactersList.visibility = View.VISIBLE
            }

        }

        viewModel.serialEmptyState.observe(this) { state ->
            if (EmptyStateCause.None == state) {
                hideEmptyState()
            } else showServerEmptyState()
        }

        viewModel.noVideosFound.observe(this) {
            if (it) {
                collectionNoData.unFade()
            } else {
                collectionNoData.fade()
            }
        }
    }

    private fun changeCollectionListTopMargin(remove: Boolean) {
        if (remove) {
            collectionList.setMargins(topMarginPx = 0)
        } else {
            collectionList.setMargins(
                topMarginPx = resources.getDimension(R.dimen.margin_padding_normal).toInt()
            )
        }
    }

    private fun showNoInternetEmptyState() {
        collectionNoData.setData(
            R.drawable.bg_connection_error_fullscreen,
            R.string.error_no_network,
            R.string.retry, backClickListener = {
                finish()
            }, buttonClickListener = {
                hideEmptyState()
                viewModel.getAllSerials()
            }
        )
        collectionNoData.show()
    }

    private fun hideEmptyState() {
        collectionNoData.hide()
    }

    private fun showServerEmptyState() {
        collectionNoData.setData(
            R.drawable.bg_server_error_fullscreen,
            R.string.error_server_timeout,
            R.string.retry, backClickListener = {
                finish()
            }, buttonClickListener = {
                hideEmptyState()
                viewModel.getAllSerials()
            })

        collectionNoData.show()
    }

    private fun initializeBannerUi() {
        // scroll smoothly
        lifecycleScope.launch(Dispatchers.Main) {
            try {
                delay(300)
                appBarLayout.setExpanded(false)
                delay(700)
                appBarLayout.setExpanded(true)

            } catch (e: Exception) {
                e.message?.let {
                    Logger.d(it)
                }
            }
        }

        if (!isBannerTypeUI) {
            viewModel.enterCollectionActivityNotBanner()
            bannerAgeRangeHolder_2_5.gone()
            bannerAgeRangeHolder_6_9.gone()
            bannerAgeRangeHolder_10_plus.gone()
            ageRangeHolder_2_5.show()
            ageRangeHolder_6_9.show()
            ageRangeHolder_10_plus.show()
        } else {
            viewModel.enterCollectionActivityBanner()
            ageRangeHolder_2_5.gone()
            ageRangeHolder_6_9.gone()
            ageRangeHolder_10_plus.gone()
            bannerAgeRangeHolder_2_5.show()
            bannerAgeRangeHolder_6_9.show()
            bannerAgeRangeHolder_10_plus.show()
        }
    }

    private enum class AgeRange {
        AGE_2_5, AGE_6_9, AGE_10_PLUS, NONE
    }
}