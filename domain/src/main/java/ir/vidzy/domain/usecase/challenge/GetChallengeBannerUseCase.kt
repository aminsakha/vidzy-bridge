package ir.vidzy.domain.usecase.challenge

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IChallengeRepository
import javax.inject.Inject

class GetChallengeBannerUseCase @Inject constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(marketType: String): Result<String> {
        return repository.getChallengeBanner(marketType)
    }
}