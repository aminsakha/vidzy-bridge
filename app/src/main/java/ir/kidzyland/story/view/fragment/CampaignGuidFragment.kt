package ir.kidzyland.story.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.MutableLiveData
import ir.kidzyland.story.databinding.FragmentCampaignGuidBinding
import ir.kidzyland.story.view.utils.extension.htmlToString
import ir.kidzyland.story.view.utils.extension.setStoryClickListener

class CampaignGuidFragment : BaseFragment() {

    private lateinit var binding: FragmentCampaignGuidBinding

    override fun fragmentTag(): String = " CampaignGuidFragment"

    private var campaignGuidDescription: MutableLiveData<String?> = MutableLiveData()
    private var campaignButtonText: MutableLiveData<String?> = MutableLiveData()
    private var onConfirm: (() -> Unit)? = null

    fun setInitialData(
        campaignGuidDescription: MutableLiveData<String?>,
        campaignButtonText: MutableLiveData<String?>,
        onConfirm: () -> Unit,

        ): BaseFragment {
        this.campaignGuidDescription = campaignGuidDescription
        this.campaignButtonText = campaignButtonText
        this.onConfirm = onConfirm

        return this
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentCampaignGuidBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()

        initObserver()
    }

    private fun initView() {
        binding.apply {
            btnStartCampaign.setStoryClickListener {
                onConfirm?.invoke()
            }
        }
    }

    private fun initObserver() {
        campaignGuidDescription.observe(viewLifecycleOwner) {
            binding.description.text = it?.htmlToString()
        }

        campaignButtonText.observe(viewLifecycleOwner) {
            binding.btnConfirm.text = it
        }
    }
}