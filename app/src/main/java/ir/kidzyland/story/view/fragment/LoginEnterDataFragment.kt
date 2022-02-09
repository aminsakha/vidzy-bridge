package ir.kidzyland.story.view.fragment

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
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.FragmentLoginEnterDataBinding
import ir.kidzyland.story.view.adapter.HorizontalAvatarsAdapter
import ir.kidzyland.story.view.utils.extension.start
import ir.kidzyland.story.view.utils.extension.stop
import ir.kidzyland.story.viewmodel.LoginViewModel

class LoginEnterDataFragment : BaseFragment() {

    private lateinit var viewModel: LoginViewModel
    private lateinit var binding: FragmentLoginEnterDataBinding

    override fun fragmentTag(): String = "EnterDataFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)

        binding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_login_enter_data, container, false)
        binding.loginViewModel = viewModel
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
            binding.avatarList.adapter?.let {
                (it as HorizontalAvatarsAdapter).addAll(avatars)
            }
        }

        viewModel.usernameError.observe(viewLifecycleOwner) { hasError ->
            if (hasError)
                YoYo.with(Techniques.Shake).playOn(binding.edtUsernameLogin)
        }

    }

    /**
     * Avatars List
     */
    private fun initAvatarsList() {
        binding.avatarList.layoutManager =
            LinearLayoutManager(activity, RecyclerView.HORIZONTAL, false)
        binding.avatarList.itemAnimator = DefaultItemAnimator()
        binding.avatarList.setHasFixedSize(true)
        val adapter = HorizontalAvatarsAdapter(viewModel.getAvatars()) { selectedAvatar ->
            viewModel.userAvatar = selectedAvatar
        }
        binding.avatarList.adapter = adapter
        viewModel.userAvatar.let {
            val position = adapter.setCurrentAvatar(it)
            binding.avatarList.scrollToPosition(position)
        }
        startAvatarLoading()

    }

    private fun startAvatarLoading() {
        if (viewModel.getAvatars().isNullOrEmpty())
            binding.avatarsLoading.start()
    }

    private fun stopAvatarLoading() {
        try {
            binding.avatarsLoading.stop()
        } catch (e: Exception) {
        }
    }
}