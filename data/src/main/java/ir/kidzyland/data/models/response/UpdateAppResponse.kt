package ir.kidzyland.data.models.response

import com.squareup.moshi.Json


data class UpdateResponse(val entity: UpdateFieldsItem?)

data class UpdateFieldsItem(
    val fields: UpdateItem?
)

data class UpdateItem(
    @field:Json(name = "last-version") val lastVersion: FieldValue,
    @field:Json(name = "least-version") val leastVersion: FieldValue,
    val title: FieldValue,
    val description: FieldValue,
    val link: FieldValue,
    val newFeaturs: FieldValue?,
    val podBoxLink: FieldValue?,
    val startDay: FieldValue?,
    val endDay: FieldValue?,
    val adminMobileNumber: FieldValue,
    val freeDownloadLimitCount : FieldValue,
    val storyLimitCountForGuestUser : FieldValue,
    val userChangedSliderTimerCount : FieldValue
)