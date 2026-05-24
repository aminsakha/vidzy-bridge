package ir.vidzy.data.runtime

import ir.vidzy.data.datasource.local.EnvironmentLocalDataSource
import ir.vidzy.domain.model.environment.EnvironmentConfig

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