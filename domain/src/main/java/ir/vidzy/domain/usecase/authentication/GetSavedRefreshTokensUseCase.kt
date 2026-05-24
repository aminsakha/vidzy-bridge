package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class GetSavedRefreshTokensUseCase
@Inject
constructor(private val authRepository: IAuthRepository) {
    operator fun invoke(): List<ir.vidzy.domain.model.SavedToken> =
        authRepository.getSavedRefreshTokens()
}
