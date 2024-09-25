package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.text.TextUtils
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
import com.jackandphantom.carouselrecyclerview.CarouselLayoutManager
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.FragmentLoginEnterDataBinding
import ir.kidzyland.story.view.adapter.AgeRangeAdapter
import ir.kidzyland.story.view.adapter.HorizontalAvatarsAdapter
import ir.kidzyland.story.view.dialog.DialogManager
import ir.kidzyland.story.view.utils.extension.setStoryClickListener
import ir.kidzyland.story.viewmodel.LoginViewModel

class LoginEnterDataFragment : BaseFragment() {

    private lateinit var viewModel: LoginViewModel
    private lateinit var binding: FragmentLoginEnterDataBinding

    override fun fragmentTag(): String = "EnterDataFragment"
    private var ageAdapter: AgeRangeAdapter? = null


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

    override fun onResume() {
        super.onResume()

        viewModel.userAge.let { age ->
            if (age != 0) {
                binding.ageList.adapter.let {
                    (it as AgeRangeAdapter).setCurrentAge(age)
                }
            }
        }

        viewModel.userAvatar.let { avatar ->
            if (!TextUtils.isEmpty(avatar)) {
                viewModel.avatars.value?.indexOf(avatar)?.let {
                    binding.avatarList.getCarouselLayoutManager().smoothScrollToPosition(
                        binding.avatarList,
                        RecyclerView.State(),
                        it
                    )
                }
            }
        }
    }

    private fun initView() {

        binding.leftArrow.setStoryClickListener {
            viewModel.userAge.let {
                if (viewModel.userAge > 2) {
                    viewModel.userAge = viewModel.userAge.minus(1)
                    updateAgeList(viewModel.userAge)
                } else if (viewModel.userAge > 11) {
                    viewModel.userAge = viewModel.userAge.minus(1)
                }
            }
        }

        binding.rightArrow.setStoryClickListener {
            viewModel.userAge++
            if (viewModel.userAge <= 11) {
                updateAgeList(viewModel.userAge)
            }
        }
    }

    private fun initObservers() {
        viewModel.avatars.observe(viewLifecycleOwner) { avatars ->

            if (avatars.size > 0) {
                binding.avatarList.adapter?.let {
                    viewModel.userAvatar = avatars[0]
                    if (it.itemCount == 0) {
                        (it as HorizontalAvatarsAdapter).addAll(avatars)
                    }
                    binding.avatarList.setItemSelectListener(object :
                        CarouselLayoutManager.OnSelected {
                        override fun onItemSelected(position: Int) {
                            viewModel.userAvatar = avatars[position]
                        }
                    })
                }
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
        binding.avatarList.adapter = HorizontalAvatarsAdapter(viewModel.getAvatars())
        binding.avatarList.apply {
            set3DItem(true)
            setAlpha(true)
            setInfinite(true)
            setIntervalRatio(0.97f)
            setFlat(false)
        }
    }

    private fun initAgeRangeList() {
        binding.ageList.layoutManager =
            LinearLayoutManager(activity, RecyclerView.HORIZONTAL, false)
        binding.ageList.itemAnimator = DefaultItemAnimator()
        binding.ageList.setHasFixedSize(true)
        ageAdapter =
            AgeRangeAdapter(
                requireContext(),
                false,
                resources.getIntArray(R.array.ages).toMutableList()
            ) { selectedAge ->
                if (selectedAge == 11) {
                    DialogManager.showEnterAgeDialog(
                        activity,
                        "سن",
                        getString(R.string.login_enter_age_hint),
                        onPositive = { age ->
                            setSelectedAge(age)
                        },
                        onDismiss = {

                        },
                        true,
                        viewModel.isNightMode()
                    )
                } else {
                    setSelectedAge(selectedAge)
                }
            }
        binding.ageList.adapter = ageAdapter
        updateAgeList(viewModel.userAge)
    }

    private fun updateAgeList(age: Int) {
        ageAdapter?.let { ageAdapter ->
            val position = ageAdapter.setCurrentAge(age)
            binding.ageList.scrollToPosition(position)
        }
    }

    private fun setSelectedAge(selectedAge: Int) {
        viewModel.userAge = selectedAge
        updateAgeList(selectedAge)
    }
}