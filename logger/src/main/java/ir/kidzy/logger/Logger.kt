package ir.kidzy.logger

import android.util.Log
import com.orhanobut.logger.BuildConfig

object Logger {

  private const val DEFAULT_TAG = "VidzyTest"

  private val isDebugMode: Boolean
    get() = BuildConfig.DEBUG

  fun e(message: String) {
    if (isDebugMode) {
      Log.e(DEFAULT_TAG, message)
    }
  }

  fun e(exception: Exception) {
    e(Log.getStackTraceString(exception))
  }

  fun w(message: String) {
    if (isDebugMode) {
      Log.w(DEFAULT_TAG, message)
    }
  }

  fun i(message: String) {
    Log.i(DEFAULT_TAG, message)
  }

  fun d(message: String) {
    if (isDebugMode) {
      Log.d(DEFAULT_TAG, message)
    }
  }

  fun d(tag: String, message: String) {
    if (isDebugMode) {
      Log.d(DEFAULT_TAG, "$tag =>> $message")
    }
  }

  fun v(message: String) {
    if (isDebugMode) {
      Log.v(DEFAULT_TAG, message)
    }
  }
}
