package ir.kidzyland.story.view.activity.api_log.ui.model

enum class ApiSearchType(val value: String) {
    Url("Url"),
    Method("Method"),
    StatusCode("Status Code"),
    RequestBody("Request Body"),
    RequestHeader("Request Header"),
    ResponseBody("Response Body"),
    ResponseHeader("Response Header"),
}
