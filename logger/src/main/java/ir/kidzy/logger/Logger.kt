package ir.kidzy.logger

import android.util.Log
import com.orhanobut.logger.*
import com.orhanobut.logger.Logger
import java.lang.Exception

object Logger {

    private val isDebugMode: Boolean
        get() = BuildConfig.DEBUG

    init {
        val formatStrategy: FormatStrategy = PrettyFormatStrategy.newBuilder()
            .showThreadInfo(false)
            .methodOffset(7)
            .tag("Vidzy")
            .build()

        Logger.addLogAdapter(AndroidLogAdapter(formatStrategy))
    }


    fun e(message: String) {
        if (isDebugMode) {
            Logger.e(message)
        }
    }

    fun e(exception: Exception) {
        e(Log.getStackTraceString(exception))
    }

    fun w(message: String) {
        if (isDebugMode) {
            Logger.w(message)
        }
    }

    fun i(message: String) {
        Logger.i(message)
    }

    fun d(message: String) {
        if (isDebugMode) {
            Logger.d(message)
        }
    }

    fun d(tag: String, message: String) {
        if (isDebugMode) {
            Logger.d("$tag =>> $message")
        }
    }

    fun v(message: String) {
        if (isDebugMode) {
            Logger.v(message)
        }
    }

}