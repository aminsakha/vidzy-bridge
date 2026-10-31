package ir.kidzyland.domain.usecases.challenge

import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.challenge.ChallengeQuestion
import ir.kidzyland.domain.repositories.IChallengeRepository
import javax.inject.Inject

class GetChallengeQuestionsUseCase
@Inject
constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(challengeId: Long): Result<List<ChallengeQuestion>> {
        val result = repository.getChallengeQuestions(challengeId)
        return if (result is Result.Success &&
            (result.data.any { !it.isValid } || result.data.distinctBy { it.id }.size != result.data.size)
        ) Result.Error(Error.WrongFormat) else result
    }
}
