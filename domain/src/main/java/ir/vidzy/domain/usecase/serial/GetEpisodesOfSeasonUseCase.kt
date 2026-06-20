package ir.vidzy.domain.usecase.serial

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISerialRepository
import javax.inject.Inject

class GetEpisodesOfSeasonUseCase @Inject constructor(private val repository: ISerialRepository) {
    suspend operator fun invoke(seasonId: Long): Result<List<Video>> {
        return repository.getEpisodesOfSeason(seasonId)
    }
}
