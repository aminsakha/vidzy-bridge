package ir.kidzyland.data.runtime

import ir.kidzyland.data.source.local.EnvironmentLocalDataSource
import ir.kidzyland.domain.models.environment.EnvironmentConfig

object RuntimeConfig {

    private lateinit var environmentLocalDataSource: EnvironmentLocalDataSource

    fun initialize(
        environmentLocalDataSource: EnvironmentLocalDataSource
    ): RuntimeConfig {
        this.environmentLocalDataSource = environmentLocalDataSource
        return this
    }

    val env: EnvironmentConfig
        get() = environmentLocalDataSource.getEnvironmentConfig()

}
