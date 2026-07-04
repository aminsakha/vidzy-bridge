package ir.vidzy.domain.usecase.profile

import ir.vidzy.domain.repository.IProfileRepository
import javax.inject.Inject

class IsUserLogInUseCase @Inject constructor(private val repository: IProfileRepository) {
    operator fun invoke(): Boolean {
        return repository.isUserLogIn()
    }
}
