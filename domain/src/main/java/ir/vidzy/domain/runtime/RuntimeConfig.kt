package ir.vidzy.domain.runtime

import ir.vidzy.domain.model.environment.EnvironmentConfig
import ir.vidzy.domain.repository.IEnvironmentRepository

object RuntimeConfig {

    private lateinit var environmentRepository: IEnvironmentRepository

    fun initialize(environmentRepository: IEnvironmentRepository): RuntimeConfig {
        this.environmentRepository = environmentRepository
        return this
    }

    val env: EnvironmentConfig
        get() = environmentRepository.getEnvironmentConfig()
}
