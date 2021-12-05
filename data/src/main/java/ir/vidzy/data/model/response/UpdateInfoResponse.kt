package ir.vidzy.data.model.response

data class UpdateInfoResponse(
    val lastVersion: String,
    val leastVersion: String,
    val title: String,
    val description: String,
    val link: String,
    val podBoxLink: String,
    val newFeatures: MutableList<String>
)