package ir.kidzyland.data.models.response.auth.body

data class ChildLoginBodyDTO(
    val mobile: String,
    val keyId: String,
    val childSSOId: Long,
    val deviceId: String,
    val parentIdToken: String,
    )
