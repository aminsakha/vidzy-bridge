package ir.kidzyland.story.view.dialog

import android.content.Context
import android.content.DialogInterface
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import ir.kidzyland.story.view.dialog.blur_dialog.BlurDialogEngine
import ir.kidzyland.story.R
import ir.kidzyland.story.util.removeSystemUi

open class BaseDialog : DialogFragment() {

    var myWindow: Window? = null

    private var mBlurEngine: BlurDialogEngine? = null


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

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mBlurEngine = BlurDialogEngine(activity)
        mBlurEngine?.apply {
            setBlurRadius(3)
            setDownScaleFactor(3f)
            debug(false)
            setBlurActionBar(true)
            setHiddenStatusBar(true)
            setUseRenderScript(true)
        }
    }

    override fun onResume() {
        super.onResume()

        mBlurEngine?.onResume(getRetainInstance());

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
                it.window?.setBackgroundDrawableResource(R.color.white_transparent_30)
                it.setCanceledOnTouchOutside(true)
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

        mBlurEngine?.onDetach();

        super.onDestroy()
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)

        mBlurEngine?.onDismiss()

    }

    fun cancelDialog() {
        dialog?.dismiss()
    }
}
