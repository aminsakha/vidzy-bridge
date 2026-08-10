package ir.vidzy.domain.usecase.challenge

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ChallengeSubmission
import ir.vidzy.domain.repository.IChallengeRepository
import ir.vidzy.domain.usecase.authentication.GetSavesMobileNumberUseCase
import javax.inject.Inject

class RegisterAnswerUseCase
@Inject
constructor(
    private val repository: IChallengeRepository,
    private val getSavesMobileNumberUseCase: GetSavesMobileNumberUseCase,
) {

    suspend operator fun invoke(answers: ChallengeSubmission): Result<String> {
        val mobile = getSavesMobileNumberUseCase().orEmpty()
        return repository.registerAnswers(answers.copy(mobile = mobile))
    }
}
