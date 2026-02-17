package ir.vidzy.data.model.body

data class ChildLoginBody(
    val mobile: String,
    val parentIdToken: String,
    val keyId: String,
    val childSSOId: Long,
    val deviceId: String?,
)
