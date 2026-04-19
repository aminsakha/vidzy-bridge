package ir.vidzy.app.view.activity.api_log.ui.model

import ir.vidzy.domain.model.ApiRequest

data class ApiLogRowModel(
    val id: String,
    val isSuccessful: Boolean,
    val statusCode: Int,
    val method: String,
    val url: String,
    val time: String,
)

fun ApiRequest.toApiLogRowModel(): ApiLogRowModel {
    return ApiLogRowModel(
        id = id,
        isSuccessful = response.isSuccessful,
        statusCode = response.statusCode,
        method = method,
        url = url,
        time = timeString,
    )
}
