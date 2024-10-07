package ir.vidzy.app.view.activity

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityCollectionBinding
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.SerialModel
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.GlideApp
import ir.vidzy.app.util.extension.RQ_SPEECH_REC
import ir.vidzy.app.util.extension.askSpeechInput
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.closeSoftKey
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.giveMarketRate
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.util.extension.hideKeyboard
import ir.vidzy.app.util.extension.initializeUsageTimerLocker
import ir.vidzy.app.util.extension.isTablet
import ir.vidzy.app.util.extension.orientationInitialization
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.util.extension.unFade
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.util.showSoftKey
import ir.vidzy.app.view.adapter.CollectionListAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.CollectionViewModel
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

    private lateinit var binding: ActivityCollectionBinding

    private var collectionAdapter: CollectionListAdapter? = null
    private var searchedAdapter: CollectionListAdapter? = null

    private var selectedAgeRange: AgeRange = AgeRange.NONE
    private val collectionItems: ArrayList<SerialModel> = arrayListOf()

    /*    private val isBannerTypeUI: Boolean =
            BuildConfig.FLAVOR == "bazaar" || BuildConfig.FLAVOR == "direct" || BuildConfig.FLAVOR == "podbox"*/

    private val isBannerTypeUI: Boolean = true
    private var isAgeRangeInitialized = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = orientationInitialization()
        binding = ActivityCollectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        initObservers()

    }

    override fun onResume() {
        super.onResume()
        closeSoftKey()
        removeSystemUi(window)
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

        if (selectedAgeRange != AgeRange.NONE) {
            selectedAgeRange = AgeRange.NONE
            collectionAdapter?.clear()
            collectionAdapter?.addAll(collectionItems)
            binding.bannerAgeRangeHolder25.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder25.setTextColor(resources.getColor(R.color.white))
            binding.bannerAgeRangeHolder69.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder69.setTextColor(resources.getColor(R.color.white))
            binding.bannerAgeRangeHolder10Plus.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder10Plus.setTextColor(resources.getColor(R.color.white))
            return
        }

        super.onBackPressed()

    }

    private fun initViews() {

        binding.searchBox.searchVideoEditText.hint = getString(R.string.collection_page_edit_text_hint)

        initializeUsageTimerLocker(
            binding.usageTimerLockView.renewalButton,
            binding.usageTimerLockView.exitButton,
            onRenewalClick = {
                usageTimerViewModel.clickOnRenewalTimerDialog()
            }, onExitClick = {
                usageTimerViewModel.clickOnExitTimerDialog()
            })

        viewModel.enterCollectionActivity()
        val rowCount = if (isTablet(this)) 4 else 2
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        binding.collectionList.layoutManager = layoutManager
        binding.collectionList.itemAnimator = DefaultItemAnimator()
        binding.collectionList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_xNormal)) / rowCount

        collectionAdapter =
            CollectionListAdapter(itemWidth, arrayListOf(), onClick = { serial ->
                viewModel.clickOnSerialSerialsPageEvent(serial.name)
                SerialActivity.showSerial(this, serialId = serial.id, serial.name)
            }, this)

        searchedAdapter = CollectionListAdapter(itemWidth, arrayListOf(), onClick = { serial ->
            viewModel.clickOnSerialSearchedSerialsEvent(serial.name)
            SerialActivity.showSerial(this, serialId = serial.id, serial.name)
        }, this)

        binding.collectionList.adapter = collectionAdapter

        binding.collectionList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                if (viewModel.pageState.value == CollectionViewModel.PageState.SERIALS)
                    viewModel.getAllSerials()
            }
        })

        binding.btnBack.setTvFocusableChange()
        binding.btnBack.setVidzyClickListener {
            onBackPressed()
        }

        binding.searchBox.voiceSearchIcon.setVidzyClickListener {
            hideKeyboard(binding.searchBox.searchVideoEditText)
            askSpeechInput()

        }

        binding.searchBox.searchVideoIcon.setVidzyClickListener {
            viewModel.searchButtonMode.value?.let {
                when (it) {
                    CollectionViewModel.SearchButtonMode.SEARCH_READY -> {
                        searchForTheWord()
                    }

                    CollectionViewModel.SearchButtonMode.CLEAR_READY -> {
                        binding.searchBox.searchVideoEditText.hint = getString(R.string.collection_page_edit_text_hint)
                        binding.searchBox.searchVideoEditText.text?.clear()
                        binding.collectionList.adapter = collectionAdapter
                        binding.collectionList.show()
                        viewModel.changeSearchButtonState(CollectionViewModel.SearchButtonMode.SEARCH_READY)
                        viewModel.changePageState(CollectionViewModel.PageState.SERIALS)

                    }
                }
            }
        }

        binding.searchBox.searchVideoEditText.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus)
                binding.searchBox.searchVideoEditText.showSoftKey(this)
        }

        binding.searchBox.searchVideoEditText.setOnEditorActionListener(object :
            TextView.OnEditorActionListener {
            override fun onEditorAction(p0: TextView, actionId: Int, event: KeyEvent?): Boolean {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    hideKeyboard(binding.searchBox?.searchVideoEditText)
                    searchForTheWord()
                    return true
                }
                return false
            }
        })

        binding.searchBox.searchVideoEditText.setOnKeyListener({ view, keyCode, keyEvent ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && keyEvent.action == KeyEvent.ACTION_UP) {
                //do something.
                searchForTheWord()
                true
            } else false
        })


        binding.searchBox.clearTextIcon.setVidzyClickListener {
            binding.searchBox.searchVideoEditText.hint = getString(R.string.collection_page_edit_text_hint)
            binding.searchBox.searchVideoEditText.text?.clear()
            binding.collectionList.adapter = collectionAdapter
            binding.collectionList.layoutManager = RtlGridLayoutManager(this, rowCount)
            binding.collectionList.show()
            viewModel.changeSearchButtonState(CollectionViewModel.SearchButtonMode.SEARCH_READY)
            viewModel.changePageState(CollectionViewModel.PageState.SERIALS)
        }

        binding.searchBox.searchVideoEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }

            override fun afterTextChanged(s: Editable?) {
                if (!s.isNullOrEmpty()) {
                    if (viewModel.pageState.value == CollectionViewModel.PageState.SEARCHED) {
                        viewModel.changeSearchButtonState(CollectionViewModel.SearchButtonMode.SEARCH_READY)
                        viewModel.changePageState(CollectionViewModel.PageState.SERIALS)
                    }
                }
            }

        })


        viewModel.searchButtonMode.observe(this) {
            when (it) {
                CollectionViewModel.SearchButtonMode.CLEAR_READY -> {
                    binding.searchBox.searchVideoIcon.setImageResource(R.drawable.ic_search_disable)
                    binding.searchBox.clearTextIcon.show()
                }

                CollectionViewModel.SearchButtonMode.SEARCH_READY -> {
                    binding.searchBox.searchVideoIcon.setImageResource(R.drawable.ic_search)
                    if (binding.searchBox.searchVideoEditText.text.isNullOrEmpty())
                        binding.searchBox.clearTextIcon.gone()
                    else
                        binding.searchBox.clearTextIcon.show()
                }
            }
        }


        // age ranges
        binding.bannerAgeRangeHolder25.setTvFocusableChange()
        binding.bannerAgeRangeHolder25.setVidzyClickListener {
            if (selectedAgeRange != AgeRange.AGE_2_5) {
                viewModel.clickCollectionAgeRangeBannerEvent("AGE_2_5")
                var list: ArrayList<SerialModel>? = arrayListOf()

                for (item in collectionItems)
                    if (item.ageRange in 2..5)
                        list!!.add(item)

                collectionAdapter?.clear()
                collectionAdapter?.addAll(list)
                selectedAgeRange = AgeRange.AGE_2_5
                binding.bannerAgeRangeHolder25.setBackgroundResource(R.drawable.bg_text_view_yellow)
                binding.bannerAgeRangeHolder25.setTextColor(resources.getColor(R.color.primary_color_purple_500))
            } else {
                selectedAgeRange = AgeRange.NONE
                collectionAdapter?.clear()
                collectionAdapter?.addAll(collectionItems)
                binding.bannerAgeRangeHolder25.setBackgroundResource(R.drawable.bg_text_view_purple)
                binding.bannerAgeRangeHolder25.setTextColor(resources.getColor(R.color.white))
            }
            binding.bannerAgeRangeHolder69.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder69.setTextColor(resources.getColor(R.color.white))
            binding.bannerAgeRangeHolder10Plus.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder10Plus.setTextColor(resources.getColor(R.color.white))
        }

        binding.bannerAgeRangeHolder69.setTvFocusableChange()
        binding.bannerAgeRangeHolder69.setVidzyClickListener {
            if (selectedAgeRange != AgeRange.AGE_6_9) {
                viewModel.clickCollectionAgeRangeBannerEvent("AGE_6_9")
                var list: ArrayList<SerialModel>? = arrayListOf()

                for (item in collectionItems)
                    if (item.ageRange in 6..9)
                        list!!.add(item)

                collectionAdapter?.clear()
                collectionAdapter?.addAll(list)
                selectedAgeRange = AgeRange.AGE_6_9
                binding.bannerAgeRangeHolder69.setBackgroundResource(R.drawable.bg_text_view_yellow)
                binding.bannerAgeRangeHolder69.setTextColor(resources.getColor(R.color.primary_color_purple_500))
            } else {
                selectedAgeRange = AgeRange.NONE
                collectionAdapter?.clear()
                collectionAdapter?.addAll(collectionItems)
                binding.bannerAgeRangeHolder69.setBackgroundResource(R.drawable.bg_text_view_purple)
                binding.bannerAgeRangeHolder69.setTextColor(resources.getColor(R.color.white))
            }
            binding.bannerAgeRangeHolder10Plus.setBackgroundResource(R.drawable.bg_text_view_purple)
            (binding.bannerAgeRangeHolder10Plus as TextView).setTextColor(resources.getColor(R.color.white))
            binding.bannerAgeRangeHolder25.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder25.setTextColor(resources.getColor(R.color.white))
        }

        binding.bannerAgeRangeHolder10Plus.setTvFocusableChange()
        binding.bannerAgeRangeHolder10Plus.setVidzyClickListener {
            if (selectedAgeRange != AgeRange.AGE_10_PLUS) {
                viewModel.clickCollectionAgeRangeBannerEvent("AGE_10_PLUS")
                var list: ArrayList<SerialModel>? = arrayListOf()

                for (item in collectionItems)
                    if (item.ageRange >= 10)
                        list!!.add(item)

                collectionAdapter?.clear()
                collectionAdapter?.addAll(list)
                selectedAgeRange = AgeRange.AGE_10_PLUS
                binding.bannerAgeRangeHolder10Plus.setBackgroundResource(R.drawable.bg_text_view_yellow)
                (binding.bannerAgeRangeHolder10Plus as TextView).setTextColor(resources.getColor(R.color.primary_color_purple_500))
            } else {
                selectedAgeRange = AgeRange.NONE
                collectionAdapter?.clear()
                collectionAdapter?.addAll(collectionItems)
                binding.bannerAgeRangeHolder10Plus.setBackgroundResource(R.drawable.bg_text_view_purple)
                (binding.bannerAgeRangeHolder10Plus as TextView).setTextColor(resources.getColor(R.color.white))
            }

            binding.bannerAgeRangeHolder25.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder25.setTextColor(resources.getColor(R.color.white))
            binding.bannerAgeRangeHolder69.setBackgroundResource(R.drawable.bg_text_view_purple)
            binding.bannerAgeRangeHolder69.setTextColor(resources.getColor(R.color.white))
        }


        binding.collectionList.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                if (!recyclerView.canScrollVertically(1) && dy > 0) {
                    //send event to firebase
                    viewModel.sendCollectionScreenEndListEvent()
                }
            }
        })
    }

    private fun initObservers() {

        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            if (isFinished) {
                binding.usageTimerLockView.root.show()
            } else {
                binding.usageTimerLockView.root.gone()
            }
        }

        viewModel.errorEvent.observe(this) { error ->
            error.showToast(this)
        }

        viewModel.updatedSearchedSerials.observe(this) { serials ->
            if (serials.isNotEmpty()) {
                binding.collectionList.adapter = searchedAdapter
                binding.collectionLoading.show()
                binding.searchNotFoundLayout?.root?.gone()
                binding.collectionList.adapter.let {
                    (it as CollectionListAdapter).addAll(serials)
                }
            } else {
                binding.collectionList.gone()
                binding.searchNotFoundLayout?.root?.show()
                Toaster.error(this, "نتیجه ای یافت نشد. ")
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
                        MainActivity.showDownloadPage(this)
                    },
                    onTryAgainAction = {
                        viewModel.getAllSerials()
                    })
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.collectionLoading.changeState(isLoading)
        }

        viewModel.serialsUpdated.observe(this) { videos ->
            collectionItems.addAll(videos)
            binding.searchNotFoundLayout?.root?.gone()
            if (videos.isNotEmpty() && !isAgeRangeInitialized) {
                initializeBannerUi()
                isAgeRangeInitialized = true
            }
            if (selectedAgeRange == AgeRange.NONE)
                binding.collectionList.adapter?.let { (it as CollectionListAdapter).addAll(videos) }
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

                    else -> {
                        for (item in videos)
                            if (item.ageRange >= 10)
                                list!!.add(item)
                    }
                }

                collectionAdapter?.addAll(list)
            }

        }

        viewModel.serialEmptyState.observe(this) { state ->
            if (EmptyStateCause.None == state) {
                hideEmptyState()
            } else showServerEmptyState()
        }

        viewModel.noVideosFound.observe(this) {
            if (it) {
                binding.collectionNoData?.unFade()
            } else {
                binding.collectionNoData?.fade()
            }
        }
    }

    private fun searchForTheWord(searchType: String = "keyboard") {
        binding.searchBox.searchVideoEditText.text.toString().let { word ->
            searchedAdapter?.clear()
            removeSystemUi(window)
            closeSoftKey()
            viewModel.searchTheWord(word, searchType)
        }
    }

    private fun showNoInternetEmptyState() {
        binding.collectionNoData?.setData(
            R.drawable.bg_connection_error_fullscreen,
            R.string.error_no_network,
            R.string.retry, backClickListener = {
                finish()
            }, buttonClickListener = {
                hideEmptyState()
                viewModel.getAllSerials()
            }
        )
        binding.collectionNoData?.show()
    }

    private fun hideEmptyState() {
        binding.collectionNoData?.hide()
    }

    private fun showServerEmptyState() {
        binding.collectionNoData?.setData(
            R.drawable.bg_server_error_fullscreen,
            R.string.error_server_timeout,
            R.string.retry, backClickListener = {
                finish()
            }, buttonClickListener = {
                hideEmptyState()
                viewModel.getAllSerials()
            })

        binding.collectionNoData?.show()
    }

    private fun initializeBannerUi() {
        // scroll smoothly
        lifecycleScope.launch(Dispatchers.Main) {
            try {
                delay(300)
                binding.appBarLayout.setExpanded(false)
                delay(700)
                binding.appBarLayout.setExpanded(true)

            } catch (e: Exception) {
                e.message?.let {
                    Logger.d(it)
                }
            }
        }

        if (!isBannerTypeUI) {
            viewModel.enterCollectionActivityNotBanner()
            binding.bannerAgeRangeHolder25.gone()
            binding.bannerAgeRangeHolder69.gone()
            binding.bannerAgeRangeHolder10Plus.gone()
        } else {
            viewModel.enterCollectionActivityBanner()
            binding.bannerAgeRangeHolder25.show()
            binding.bannerAgeRangeHolder69.show()
            binding.bannerAgeRangeHolder10Plus.show()
        }
    }

    private enum class AgeRange {
        AGE_2_5, AGE_6_9, AGE_10_PLUS, NONE
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)


        if (requestCode == RQ_SPEECH_REC && resultCode == Activity.RESULT_OK) {
            val res = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            res?.get(0).toString()
            res?.get(0)?.let {
                binding.searchBox.searchVideoEditText.setText(it)
                viewModel.searchTheWord(it, "voice")
            }
        }
    }
}