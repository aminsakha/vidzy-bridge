package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.models.environment.EnvironmentConfig
import ir.kidzyland.domain.models.environment.EnvironmentType

interface IEnvironmentRepository {

    fun getEnvironmentConfig(): EnvironmentConfig

    fun getEnvironmentType(): EnvironmentType

    fun setEnvironmentConfigType(type: EnvironmentType)

    fun isProductionEnvironment(): Boolean

    fun getApiBaseUrl(): String

}
