package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentLoginEnterDataBinding
import ir.vidzy.app.util.extension.start
import ir.vidzy.app.util.extension.stop
import ir.vidzy.app.view.adapter.HorizontalAvatarsAdapter
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.dialog_edit_profile.avatarsLoading
import kotlinx.android.synthetic.main.fragment_login_enter_data.*

class LoginEnterDataFragment : BaseFragment() {

    private lateinit var viewModel: LoginViewModel

    override fun fragmentTag(): String = "EnterDataFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)

        val binding: FragmentLoginEnterDataBinding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_login_enter_data, container, false)
        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initAvatarsList()
        initObservers()
    }

    private fun initObservers() {
        viewModel.avatars.observe(viewLifecycleOwner) { avatars ->
            stopAvatarLoading()
            avatarList.adapter?.let {
                (it as HorizontalAvatarsAdapter).addAll(avatars)
            }
        }

        viewModel.usernameError.observe(viewLifecycleOwner) { hasError ->
            if (hasError)
                YoYo.with(Techniques.Shake).playOn(edtUsernameLogin)
        }

    }

    /**
     * Avatars List
     */
    private fun initAvatarsList() {
        avatarList.layoutManager = LinearLayoutManager(activity, RecyclerView.HORIZONTAL, false)
        avatarList.itemAnimator = DefaultItemAnimator()
        avatarList.setHasFixedSize(true)
        val adapter = HorizontalAvatarsAdapter(viewModel.getAvatars()) { selectedAvatar ->
            viewModel.userAvatar = selectedAvatar
        }
        avatarList.adapter = adapter
        viewModel.userAvatar.let {
            val position = adapter.setCurrentAvatar(it)
            avatarList.scrollToPosition(position)
        }
        startAvatarLoading()

        avatarsRightArrow.setOnClickListener {
            val linearLayoutManager = (avatarList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findLastCompletelyVisibleItemPosition() < adapter.itemCount - 1) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findLastCompletelyVisibleItemPosition() + 1
                )
            }
        }
        avatarsLeftArrow.setOnClickListener {
            val linearLayoutManager = (avatarList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findFirstCompletelyVisibleItemPosition() > 0) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findFirstCompletelyVisibleItemPosition() - 1
                )
            }
        }
    }

    private fun startAvatarLoading() {
        if (viewModel.getAvatars().isNullOrEmpty())
            avatarsLoading.start()
    }

    private fun stopAvatarLoading() {
        try {
            avatarsLoading.stop()
        } catch (e: Exception) {
        }
    }
}