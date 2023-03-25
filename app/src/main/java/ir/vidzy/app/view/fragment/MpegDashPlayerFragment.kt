package ir.vidzy.app.view.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.hide
import ir.vidzy.app.viewmodel.SingleVideoViewModel
import kotlinx.android.synthetic.main.fragment_mpeg_dash_player.*


class MpegDashPlayerFragment : BaseFragment() {

    private lateinit var viewModel: SingleVideoViewModel

    override fun fragmentTag(): String {
        return "MpegDashPlayerFragment"
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity()).get(SingleVideoViewModel::class.java)
        return inflater.inflate(R.layout.fragment_mpeg_dash_player, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initObservers()
    }

    private fun initView() {
        viewModel.initialPlayer(videoWebView = playerWebView)
    }

    private fun initObservers() {

    }


    override fun onDestroy() {
        super.onDestroy()
        try {
            playerWebView.destroy()
        } catch (e: Exception) {

        }
    }


}