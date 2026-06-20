package ir.kidzyland.domain.usecases.challenge

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.domain.repositories.IChallengeRepository
import javax.inject.Inject

class GetChallengeDetailUseCase @Inject constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(challengeId: Long): Result<Challenge> {
        return repository.getChallengeDetail(challengeId)
    }
}
