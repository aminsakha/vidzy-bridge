package ir.vidzy.tv.common.model

data class StoreConfig(
    val packageNames: List<String>,
    val scheme: String,
    val webUrl: (String) -> String,
)
