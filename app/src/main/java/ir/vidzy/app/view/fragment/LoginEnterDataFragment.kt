package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentLoginEnterDataBinding
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.start
import ir.vidzy.app.util.extension.stop
import ir.vidzy.app.view.adapter.AgeRangeAdapter
import ir.vidzy.app.view.adapter.HorizontalAvatarsAdapter
import ir.vidzy.app.view.widget.RtlGridLayoutManager
import ir.vidzy.app.viewmodel.LoginViewModel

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

        binding = FragmentLoginEnterDataBinding.inflate(layoutInflater)

        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initAgeRange()
        initAvatarsList()
        initObservers()
    }

    private fun initViews() {
        binding.createChildButton.setVidzyClickListener {
            viewModel.registerNewChild()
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
            RtlGridLayoutManager(activity, 4)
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
            Logger.e(e)
        }
    }

    /**
     * Age range
     */
    private fun initAgeRange() {
        binding.ageRangeList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.ageRangeList.itemAnimator = null
        val ageRangeAdapter =
            AgeRangeAdapter(resources.getIntArray(R.array.ages).toMutableList()) { newAge ->
                viewModel.userAge = newAge
            }
        binding.ageRangeList.adapter = ageRangeAdapter

        binding.rightArrow.setOnClickListener {
            val linearLayoutManager = (binding.ageRangeList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findLastCompletelyVisibleItemPosition() < ageRangeAdapter.itemCount - 1) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findLastCompletelyVisibleItemPosition() + 1
                )
            }
        }
        binding.leftArrow.setOnClickListener {
            val linearLayoutManager = (binding.ageRangeList.layoutManager as LinearLayoutManager)
            if (linearLayoutManager.findFirstCompletelyVisibleItemPosition() > 0) {
                linearLayoutManager.scrollToPosition(
                    linearLayoutManager.findFirstCompletelyVisibleItemPosition() - 1
                )
            }
        }
    }


}