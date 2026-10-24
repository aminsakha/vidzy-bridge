package ir.kidzyland.domain.usecases.challenge

import androidx.paging.PagingData
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.domain.repositories.IChallengeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllChallengesUseCase @Inject constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(pageSize: Int = 15): Flow<PagingData<Challenge>> =
        repository.getAllChallenges(pageSize)
}
