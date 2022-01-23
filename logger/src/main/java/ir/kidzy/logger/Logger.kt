package ir.kidzy.logger

import com.orhanobut.logger.*
import com.orhanobut.logger.Logger

object Logger {

    private val isDebugMode: Boolean
        get() = BuildConfig.DEBUG

    init {
        val formatStrategy: FormatStrategy = PrettyFormatStrategy.newBuilder()
            .showThreadInfo(false)
            .methodOffset(7)
            .tag("Parent App")
            .build()

        Logger.addLogAdapter(AndroidLogAdapter(formatStrategy))
    }

    fun e(message: String) {
        if (isDebugMode) {
            Logger.e(message)
        }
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