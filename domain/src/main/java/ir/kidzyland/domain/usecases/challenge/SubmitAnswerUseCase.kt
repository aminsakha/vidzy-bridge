package ir.kidzyland.domain.usecases.challenge

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.challenge.ChallengeAnswer
import ir.kidzyland.domain.repositories.IChallengeRepository
import javax.inject.Inject

class SubmitAnswerUseCase @Inject constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(answers: ChallengeAnswer): Result<String> {
        return repository.submitAnswers(answers)
    }
}
