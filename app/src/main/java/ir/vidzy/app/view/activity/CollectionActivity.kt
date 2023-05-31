package ir.vidzy.app.view.activity

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.util.EndlessRecyclerViewScrollListener
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.util.extension.changeState
import ir.vidzy.app.util.extension.fade
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.unFade
import ir.vidzy.app.view.adapter.CharactersAdapter
import ir.vidzy.app.view.adapter.CollectionListAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.CollectionViewModel
import kotlinx.android.synthetic.main.activity_collection.*

@AndroidEntryPoint
class CollectionActivity : BaseActivity() {

    private val viewModel: CollectionViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_collection)

        initViews()
        initObservers()

    }

    private fun initViews() {

        viewModel.enterCollectionActivity()
        val rowCount = 5
        val layoutManager = RtlGridLayoutManager(this, rowCount)
        collectionList.layoutManager = layoutManager
        collectionList.itemAnimator = DefaultItemAnimator()
        collectionList.setHasFixedSize(true)
        val itemWidth =
            (windowManager.defaultDisplay.width - rowCount * resources.getDimensionPixelSize(R.dimen.margin_padding_xNormal)) / rowCount
        collectionList.adapter =
            CollectionListAdapter(itemWidth, arrayListOf(), onClick = { serial ->
                SeasonActivity.showSerial(this, serialId = serial.id, serial.name)
            })
        collectionList.addOnScrollListener(object :
            EndlessRecyclerViewScrollListener(layoutManager) {
            override fun onLoadMore() {
                viewModel.getAllSerials()
            }
        })

        btnBack.setTvFocusableChange()
        btnBack.setVidzyClickListener {
            finish()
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

        viewModel.getInternetConnection().observe(this) {
            if (it)
                DialogManager.showDownloadPageDialog(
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
            collectionList.adapter?.let { (it as CollectionListAdapter).addAll(videos) }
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
}