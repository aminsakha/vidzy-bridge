package ir.vidzy.domain.usecase.challenge

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.repository.IChallengeRepository
import javax.inject.Inject

class GetChallengeDetailUseCase @Inject constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(challengeId: Long): Result<Challenge> {
        return repository.getChallengeDetail(challengeId)
    }
}
