package ir.vidzy.app.view.dialog

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.*
import androidx.fragment.app.DialogFragment
import ir.vidzy.app.util.removeSystemUi

open class BaseDialog : DialogFragment() {

    var myWindow: Window? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        try {
            dialog?.let {
                it.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
                it.window?.requestFeature(Window.FEATURE_NO_TITLE)
                it.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                it.window?.addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
                it.window?.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
                it.window?.addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                    it.window?.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
                    it.window?.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        myWindow = activity?.window
    }

    override fun onActivityCreated(arg0: Bundle?) {
        super.onActivityCreated(arg0)

        try {
            dialog?.let {
                it.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
//                it.window?.getAttributes().windowAnimations = R.style.DialogAnimation
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onStart() {
        super.onStart()
        try {
            dialog?.let {
                it.window?.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                it.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
                it.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                it.setCanceledOnTouchOutside(false)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        try {
            dialog?.let {
                it.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                it.window?.clearFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
                it.window?.clearFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
                it.window?.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        myWindow?.let {
            removeSystemUi(it)
        }
        super.onDestroy()
    }
}