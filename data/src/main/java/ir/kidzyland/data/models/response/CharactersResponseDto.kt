package ir.kidzyland.data.models.response

data class CharactersResponseDto(
    val hasError: Boolean,
    val message: String?,
    val result: List<CharacterDto>?,
)
