package ir.vidzy.domain.usecase.challenge

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.repository.IChallengeRepository
import javax.inject.Inject

class GetAllChallengesUseCase @Inject constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(): Result<List<Challenge>> = repository.getAllChallenges()
}
