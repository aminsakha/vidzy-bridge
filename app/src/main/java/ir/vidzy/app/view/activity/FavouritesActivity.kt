package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.databinding.ActivityFavouritesBinding
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.isTVDevice
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show
import ir.vidzy.app.view.adapter.FavouritesVideoAdapter
import ir.vidzy.app.view.dialog.DialogManager
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.FavouritesViewModel

@AndroidEntryPoint
class FavouritesActivity : BaseActivity() {

    companion object {

        fun openFavouritesActivity(context: Context) {
            context.startActivity(Intent(context, FavouritesActivity::class.java))
        }
    }

    lateinit var binding: ActivityFavouritesBinding

    private val viewModel: FavouritesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavouritesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge(binding.root)

        initViews()
        initObservers()
    }

    private fun initObservers() {

        viewModel.loading.observe(this) { loading ->
            if (loading) binding.favouriteLoading.show() else binding.favouriteLoading.gone()
        }

        viewModel.favouritesVideos.observe(this) { list ->
            if (list.isNotEmpty()) {
                binding.noFavouritesHolder.gone()
                binding.noFavouritesImageView.gone()
                binding.noFavouritesDataTextView.gone()
                (binding.favouritesRecyclerView.adapter as FavouritesVideoAdapter)
                    .updateFavouritesListItems(list)
            } else {
                binding.noFavouritesHolder.show()
                binding.noFavouritesImageView.show()
                binding.noFavouritesDataTextView.show()
                binding.favouritesRecyclerView.gone()
            }
        }

        viewModel.errorEvent.observe(this) { Toaster.error(this, it.text) }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getFavourites()
    }

    private fun initViews() {

        binding.toolBar.titleTextView.text = getString(R.string.activity_favourites_title)

        // init recycler view
        binding.favouritesRecyclerView.layoutManager =
            RtlGridLayoutManager(this, 1, LinearLayoutManager.VERTICAL, false)
        binding.favouritesRecyclerView.itemAnimator = DefaultItemAnimator()
        binding.favouritesRecyclerView.setHasFixedSize(true)
        val adapter =
            FavouritesVideoAdapter(
                arrayListOf(),
                onItemClick = { video, i ->
                    viewModel.sendVideoDetailViewEvent(video.name, video.type.name.lowercase())
                    SingleVideoActivity.showVideo(this, video = video.toPresentation())
                },
                onRemoveClick = { video, i ->
                    DialogManager.showUnFavDialog(
                        this,
                        video.thumbnail,
                        onRemoveClick = {
                            viewModel.removeFromFavourites(video.entityId, video.postId)
                        },
                    )
                },
                isTvDevice = isTVDevice(),
            )
        binding.favouritesRecyclerView.adapter = adapter

        binding.toolBar.backButton.setVidzyClickListener { finish() }
    }
}
