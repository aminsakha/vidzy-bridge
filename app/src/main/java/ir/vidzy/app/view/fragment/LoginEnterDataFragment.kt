package ir.vidzy.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import ir.vidzy.app.R
import ir.vidzy.app.databinding.FragmentLoginEnterDataBinding
import ir.vidzy.app.util.extension.getAvatarGridSize
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.start
import ir.vidzy.app.util.extension.stop
import ir.vidzy.app.view.adapter.AgeRangeAdapter
import ir.vidzy.app.view.adapter.AvatarsGridAdapter
import ir.vidzy.app.viewmodel.LoginViewModel
import kotlinx.android.synthetic.main.dialog_edit_profile.ageRangeList
import kotlinx.android.synthetic.main.dialog_edit_profile.avatarsLoading
import kotlinx.android.synthetic.main.dialog_edit_profile.userAvatar
import kotlinx.android.synthetic.main.fragment_login_enter_data.*

class LoginEnterDataFragment: BaseFragment() {

    private lateinit var viewModel: LoginViewModel

    override fun fragmentTag(): String = "EnterDataFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(LoginViewModel::class.java)

        val binding: FragmentLoginEnterDataBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_login_enter_data, container, false)
        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initAgeRange()
        initAvatarsList()
        initObservers()
    }

    private fun initObservers() {
        viewModel.avatars.observe(viewLifecycleOwner) { avatars ->
            stopAvatarLoading()
            avatarList.adapter?.let {
                (it as AvatarsGridAdapter).addAll(avatars)
            }
        }
    }

    /**
     * Avater Lists
     */
    private fun initAvatarsList() {
        avatarList.layoutManager = GridLayoutManager(activity, getGridNumColumns())
        avatarList.itemAnimator = DefaultItemAnimator()
        avatarList.setHasFixedSize(true)
        val adapter = AvatarsGridAdapter(1, viewModel.getAvatars()) { selectedAvatar ->
            viewModel.userAvatar = selectedAvatar
            userAvatar.loadAvatar(selectedAvatar)
        }
        avatarList.adapter = adapter
        viewModel.userAvatar.let { adapter.setCurrentAvatar(it) }
        startAvatarLoading()
    }

    private fun getGridNumColumns(): Int {
        activity?.let {
            return it.getAvatarGridSize()
        } ?: kotlin.run {
            return 4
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

    /**
     * Age range
     */
    private fun initAgeRange() {
        ageRangeList.layoutManager = LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        ageRangeList.itemAnimator = null
        val ageRangeAdapter = AgeRangeAdapter(mutableListOf(5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18)) { newAge ->
            viewModel.userAge = newAge
        }
        ageRangeList.adapter = ageRangeAdapter

        if (viewModel.userAge > 0) {
            val index = ageRangeAdapter.setCurrentAge(viewModel.userAge)
            if (index >= 0)
                ageRangeList.layoutManager?.let {
                    it.scrollToPosition(index)
                }
        }
    }
}