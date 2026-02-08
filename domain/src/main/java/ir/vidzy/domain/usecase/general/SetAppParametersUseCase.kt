package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.repository.IGeneralRepository
import javax.inject.Inject

class SetAppParametersUseCase @Inject constructor(private val repository: IGeneralRepository) {
    operator fun invoke(versionName: String, versionCode: Int) {
        repository.setAppParameters(versionName, versionCode)
    }
}