package ir.kidzyland.domain.usecases.challenge

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IChallengeRepository
import javax.inject.Inject

class RemindNextChallengeUseCase @Inject constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(): Result<String> {
        return repository.remindNextChallenge()
    }
}
