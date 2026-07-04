package ir.vidzy.domain.usecase.challenge

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IChallengeRepository
import javax.inject.Inject

class RemindNextChallengeUseCase @Inject constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(): Result<String> {
        return repository.remindNextChallenge()
    }
}
