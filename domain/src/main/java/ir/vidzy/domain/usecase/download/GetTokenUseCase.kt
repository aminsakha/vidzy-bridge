package ir.vidzy.domain.usecase.download

import ir.vidzy.domain.repository.IProfileRepository
import javax.inject.Inject

class GetTokenUseCase @Inject constructor(private val iProfileRepository: IProfileRepository) {
    operator fun invoke(): String? {
        return iProfileRepository.getToken()
    }
}