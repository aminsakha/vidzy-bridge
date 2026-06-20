package ir.kidzyland.domain.usecases.challenge

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.domain.repositories.IChallengeRepository
import javax.inject.Inject

class GetActiveChallengeUseCase @Inject constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(): Result<Challenge> {
        return repository.getActiveChallenge()
    }
}
