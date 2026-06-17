package ir.vidzy.tv.common.model

data class StoreConfig(val packageName: String, val scheme: String, val webUrl: (String) -> String)
