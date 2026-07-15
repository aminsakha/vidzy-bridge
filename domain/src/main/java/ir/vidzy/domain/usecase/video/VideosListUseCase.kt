package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.character.GetCharacterDataListUseCase
import ir.vidzy.domain.usecase.serial.GetEpisodesOfSeasonUseCase
import javax.inject.Inject

class VideosListUseCase @Inject constructor(
    private val getCharacterDataListUseCase: GetCharacterDataListUseCase,
    private val getEpisodesOfSeasonUseCase: GetEpisodesOfSeasonUseCase,
    private val getVideoListByTagUseCase: GetVideoListByTagUseCase,
) {
    suspend operator fun invoke(
        name: String,
        id: Long,
        tags: List<String>,
        type: String,
        page: Int
    ): Result<List<Video>> {
        return when (type) {
            "character" -> getCharacterDataListUseCase(name, page)
            "season" -> getEpisodesOfSeasonUseCase(id)
            "tag" -> getVideoListByTagUseCase(tags, page)
            else -> getEpisodesOfSeasonUseCase(id)
        }
    }
}