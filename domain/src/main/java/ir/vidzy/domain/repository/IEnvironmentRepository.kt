package ir.vidzy.domain.repository


import ir.vidzy.domain.model.environment.EnvironmentConfig
import ir.vidzy.domain.model.environment.EnvironmentType

interface IEnvironmentRepository {

    fun getEnvironmentConfig(): EnvironmentConfig

    fun getEnvironmentType(): EnvironmentType

    fun setEnvironmentConfigType(type: EnvironmentType)

    fun isProductionEnvironment(): Boolean

    fun getApiBaseUrl(): String

    fun getImageBaseUrl(): String

    fun getVideoBaseUrl(): String
}
