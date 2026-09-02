package ir.vidzy.domain.usecase.challenge

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ChallengeQuestion
import ir.vidzy.domain.repository.IChallengeRepository
import javax.inject.Inject

class GetChallengeQuestionsUseCase
@Inject
constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(challengeId: Long): Result<List<ChallengeQuestion>> {
        return repository.getChallengeQuestions(challengeId)
    }
}
