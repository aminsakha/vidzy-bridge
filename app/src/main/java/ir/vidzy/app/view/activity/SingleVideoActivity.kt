package ir.vidzy.app.view.activity

import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.BaseRecyclerAdapter
import ir.vidzy.app.view.adapter.RelativeVideosAdapter
import ir.vidzy.app.viewmodel.SingleVideoViewModel
import kotlinx.android.synthetic.main.activity_single_video.*

@AndroidEntryPoint
class SingleVideoActivity : BaseActivity() {

    private val viewModel: SingleVideoViewModel by viewModels()

    private var relativeVideosAdapter: RelativeVideosAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_single_video)

        initViews()
        initObservers()
    }

    private fun initViews() {

        btnBack.setOnClickListener { finish() }

        initRelativeVideosList()
    }

    private fun initRelativeVideosList() {
        val layoutManager = LinearLayoutManager(this)
        relativeVideoList.layoutManager = layoutManager
        relativeVideoList.itemAnimator = DefaultItemAnimator()
        relativeVideoList.setHasFixedSize(true)
        relativeVideosAdapter = RelativeVideosAdapter(mutableListOf(), onClick = { video ->

        })
        relativeVideoList.adapter = relativeVideosAdapter
    }

    private fun initObservers() {
        //Relative videos
        viewModel.relativeVideosLoading.observe(this) { loading ->
            if (loading) {
                relativeVideosLoading.playAnimation()
                relativeVideosLoading.show()
            } else {
                relativeVideosLoading.pauseAnimation()
                relativeVideosLoading.gone()
            }
        }

        viewModel.relativeVideos.observe(this) { videos ->
            relativeVideosAdapter?.apply {
                addAll(videos)
            }
        }
    }
}