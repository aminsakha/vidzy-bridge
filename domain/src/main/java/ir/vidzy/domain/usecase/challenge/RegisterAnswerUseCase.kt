package ir.vidzy.domain.usecase.challenge

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ChallengeSubmission
import ir.vidzy.domain.repository.IChallengeRepository
import javax.inject.Inject

class RegisterAnswerUseCase @Inject constructor(private val repository: IChallengeRepository) {

    suspend operator fun invoke(answers: ChallengeSubmission): Result<String> {
        return repository.registerAnswers(answers)
    }
}
