package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.FormOption


data class FormOptionDTO(
    val id: Long,
    val title: String,
    val type: String,
    val order: Int,
    val config: ConfigDTO? = null
)


internal fun FormOptionDTO.toDomain(): FormOption = FormOption(
    id = id,
    title = title,
    type = type,
    order = order,
    config = config?.toDomain(),
    questionId = id,
)