package ir.vidzy.app.view.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import ir.vidzy.app.view.fragment.SettingReportFragment
import ir.vidzy.app.view.fragment.SettingChangePasswordFragment

class SettingViewStateAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
    FragmentStateAdapter(fragmentManager, lifecycle) {


    override fun getItemCount(): Int {
        return 2
    }

    override fun createFragment(position: Int): Fragment {
        return if (position === 0) {
            SettingReportFragment()
        } else SettingChangePasswordFragment()
    }
}