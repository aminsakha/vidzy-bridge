package ir.kidzyland.data.environment

import ir.kidzyland.data.BuildConfig

 fun getMarketUrl(): String {
        return when (BuildConfig.FLAVOR) {
            "bazaar" -> "https://cafebazaar.ir/app/ir.kidzyland.story"
            "myket" -> "https://myket.ir/app/ir.kidzyland.story"
            "podbox" -> "https://podspace.pod.ir/nzh/drive/downloadFile?hash=P8YUN9RN52PY9LRE"
            "playstore" -> "https://play.google.com/store/apps/details?id=ir.kidzyland.story"
            "direct" -> "https://podspace.pod.ir/api/files/T91DDTQJIY1CKETG"
            else -> "https://cafebazaar.ir/app/ir.kidzyland.story"
        }
    }
