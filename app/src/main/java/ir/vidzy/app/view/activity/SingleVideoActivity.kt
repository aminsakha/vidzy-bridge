package ir.vidzy.app.view.activity

import android.os.Bundle
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.app.R
import ir.vidzy.app.viewmodel.SingleVideoViewModel

@AndroidEntryPoint
class SingleVideoActivity : BaseActivity() {

    private val viewMode: SingleVideoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_single_video)

    }

    private fun initViews() {

    }

    private fun initObservers() {

    }
}