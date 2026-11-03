package ir.kidzyland.domain.usecases.base_info

import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class IsLoginEnabledUseCase @Inject constructor(private val repository: IBaseInfoRepository) {
    operator fun invoke(): Boolean = repository.isLoginEnabled()
}
