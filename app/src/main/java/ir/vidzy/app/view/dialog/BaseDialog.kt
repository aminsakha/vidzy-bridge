package ir.vidzy.app.view.dialog

import android.content.Context
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import ir.kidzy.logger.Logger
import ir.vidzy.app.view.widget.blurdialogfragment.BlurDialogEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
            setUseRenderScript(true)
        }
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
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onResume() {
        super.onResume()
        mBlurEngine?.onResume(getRetainInstance());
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

    fun closeDialog(parent: View) {
        lifecycleScope.launch {
            try {
                YoYo.with(Techniques.FadeOutDown).duration(300).playOn(parent)
                delay(300)
                dismiss()
            } catch (e: Exception) {
                ir.kidzy.logger.Logger.e(e)
            }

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
        mBlurEngine?.onDetach();
        super.onDestroy()
    }


    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)

        mBlurEngine?.onDismiss()
    }

    fun showDialog(parent: View, duration: Long = 500) {
        lifecycleScope.launch {
            try {
                delay(300)
                YoYo.with(Techniques.BounceInUp).duration(duration).playOn(parent)
            } catch (e: Exception) {
                Logger.e(e)
            }
        }
    }
}
