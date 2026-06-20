package ir.vidzy.domain.usecase.challenge

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IChallengeRepository
import javax.inject.Inject

class HasUserParticipatedInChallengeUseCase
@Inject
constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(challengeId: Long): Result<Boolean> {
        return repository.hasUserParticipatedInChallenge(challengeId)
    }
}
