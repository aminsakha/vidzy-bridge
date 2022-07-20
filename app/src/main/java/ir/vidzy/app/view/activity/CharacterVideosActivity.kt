package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.unFade
import ir.vidzy.app.view.adapter.CharacterDataListAdapter
import ir.vidzy.app.view.adapter.GridVideoListAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.CharacterVideosViewModel
import kotlinx.android.synthetic.main.activity_character_videos.*
import kotlinx.android.synthetic.main.activity_collection.btnBack
import kotlinx.android.synthetic.main.activity_free_videos.*

@AndroidEntryPoint
class CharacterVideosActivity : BaseActivity() {

    private val viewModel: CharacterVideosViewModel by viewModels()

    companion object {
        private const val CHARACTER_NAME = "character_name"

        fun showItems(context: Context, characterName: String) {
            val intent = Intent(context, CharacterVideosActivity::class.java)
            intent.putExtra(CHARACTER_NAME, characterName)
            context.startActivity(intent)
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_character_videos)

        handleIntent()
        initViews()
        initObservers()

    }

    private fun initObservers() {

        viewModel.title.observe(this) {
            txtPageTitle.text = "ویدیوهای $it"
        }

        viewModel.loading.observe(this) { isLoading ->
            characterVideosLoading.changeState(isLoading)
        }

        viewModel.videosUpdated.observe(this) { videos ->
            characterVideosList.adapter?.let { (it as CharacterDataListAdapter).addAll(videos) }
        }

        viewModel.noVideosFound.observe(this) {
            if (it) {
                characterVideosNoData.unFade()
            } else {
                characterVideosNoData.fade()
            }
        }
    }


    private fun initViews() {

        val rowCount = 5
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        characterVideosList.layoutManager = layoutManager
        characterVideosList.itemAnimator = DefaultItemAnimator()
        characterVideosList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_xNormal)) / rowCount
        characterVideosList.adapter =
            CharacterDataListAdapter(itemWidth, arrayListOf(), onClick = { video ->
                when {
                    video.isVideo() -> SingleVideoActivity.showVideo(this, video)
                    video.isSeason() -> SeasonActivity.showSeason(this, video.entityId, video.title)
                    video.isSerial() -> SeasonActivity.showSerial(this, video.entityId, video.title)
                }
            })
        characterVideosList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                viewModel.getCharacterDataList()
            }
        })

        btnBack.setVidzyClickListener {
            finish()
        }

        characterVideosList.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                if (!recyclerView.canScrollVertically(1) && dy > 0) {
                    //send event to firebase
                }
            }
        })
    }

    private fun handleIntent() {
        viewModel.title.value = intent.extras?.getString(CHARACTER_NAME)
        intent.extras?.let {
            viewModel.getCharacterDataList()
        }
    }
}