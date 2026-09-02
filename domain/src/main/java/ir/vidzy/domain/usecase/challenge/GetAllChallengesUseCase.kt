package ir.vidzy.domain.usecase.challenge

import androidx.paging.PagingData
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.repository.IChallengeRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetAllChallengesUseCase @Inject constructor(private val repository: IChallengeRepository) {
    operator fun invoke(pageSize: Int = 10): Flow<PagingData<Challenge>> {
        return repository.getAllChallenges(pageSize)
    }
}
