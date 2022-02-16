package ir.kidzyland.story.view.fragment

import android.graphics.Color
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
import com.google.common.collect.DiscreteDomain.integers
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.FragmentLoginEnterDataBinding
import ir.kidzyland.story.view.adapter.AgeRangeAdapter
import ir.kidzyland.story.view.adapter.HorizontalAvatarsAdapter
import ir.kidzyland.story.view.utils.extension.*
import ir.kidzyland.story.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.fragment_login_enter_data.*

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
        initView()
        initAvatarsList()
        initAgeRangeList()
        initObservers()
    }

    private fun initView() {
        binding.txtViewAgeLogin.setStoryClickListener {
            animateAgeList()
        }
    }

    private fun animateAgeList() {
        if (!binding.ageList.isVisible()) {
            binding.ageList.show()
            YoYo.with(Techniques.FadeOut).duration(500).playOn(binding.txtViewAgeLogin)
            YoYo.with(Techniques.FadeOut).duration(500).playOn(binding.edtUsernameLogin)
            YoYo.with(Techniques.FadeIn).duration(500).playOn(binding.ageList)
            binding.txtViewAgeLogin.gone()
            binding.edtUsernameLogin.visibility = View.INVISIBLE
        }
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
     /*   viewModel.userAvatar.let {
            val position = adapter.setCurrentAvatar(it)
            binding.avatarList.scrollToPosition(position)
        }*/
        startAvatarLoading()

    }

    private fun initAgeRangeList() {
        binding.ageList.layoutManager =
            LinearLayoutManager(activity, RecyclerView.HORIZONTAL, false)
        binding.ageList.itemAnimator = DefaultItemAnimator()
        binding.ageList.setHasFixedSize(true)
        val adapter =
            AgeRangeAdapter(resources.getIntArray(R.array.ages).toMutableList()) { selectedAge ->
                viewModel.userAge = selectedAge
                binding.txtViewAgeLogin.text = selectedAge.toString()
                binding.txtViewAgeLogin.setTextColor(Color.WHITE)
                binding.txtViewAgeLogin.show()
                binding.edtUsernameLogin.show()
                YoYo.with(Techniques.FadeIn).duration(500).playOn(binding.txtViewAgeLogin)
                YoYo.with(Techniques.FadeIn).duration(500).playOn(binding.edtUsernameLogin)
                YoYo.with(Techniques.FadeOut).duration(500).playOn(binding.ageList)
                binding.ageList.gone()
            }
        binding.ageList.adapter = adapter
        viewModel.userAge.let {
            val position = adapter.setCurrentAge(it)
            binding.avatarList.scrollToPosition(position)
        }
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