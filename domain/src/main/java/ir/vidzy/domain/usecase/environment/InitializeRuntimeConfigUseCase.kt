package ir.vidzy.domain.usecase.environment

import ir.vidzy.domain.repository.IEnvironmentRepository
import ir.vidzy.domain.runtime.RuntimeConfig
import javax.inject.Inject

class InitializeRuntimeConfigUseCase
@Inject
constructor(private val environmentRepository: IEnvironmentRepository) {
    operator fun invoke() {
        RuntimeConfig.initialize(environmentRepository)
    }
}
