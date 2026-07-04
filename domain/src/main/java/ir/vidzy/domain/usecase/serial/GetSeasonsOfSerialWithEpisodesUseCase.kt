package ir.vidzy.domain.usecase.serial

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.repository.ISerialRepository
import javax.inject.Inject

class GetSeasonsOfSerialWithEpisodesUseCase
@Inject
constructor(private val repository: ISerialRepository) {
    suspend operator fun invoke(serialId: Long): Result<List<Season>> {
        return repository.getSeasonsOfSerialWithEpisodes(serialId)
    }
}
