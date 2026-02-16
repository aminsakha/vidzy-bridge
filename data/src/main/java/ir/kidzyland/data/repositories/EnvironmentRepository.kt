package ir.kidzyland.data.repositories


import ir.kidzyland.data.source.local.EnvironmentLocalDataSource
import ir.kidzyland.domain.models.environment.EnvironmentConfig
import ir.kidzyland.domain.models.environment.EnvironmentType
import ir.kidzyland.domain.repositories.IEnvironmentRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
data class EnvironmentRepository @Inject constructor(
    val environmentLocalDataSource: EnvironmentLocalDataSource,
) : IEnvironmentRepository {

    override fun getEnvironmentConfig(): EnvironmentConfig =
        environmentLocalDataSource.getEnvironmentConfig()

    override fun getEnvironmentType(): EnvironmentType {
        return environmentLocalDataSource.currentEnvironmentType ?: EnvironmentType.PRODUCTION
    }

    override fun setEnvironmentConfigType(type: EnvironmentType) {
        environmentLocalDataSource.currentEnvironmentType = type
    }

    override fun isProductionEnvironment(): Boolean {
        return environmentLocalDataSource.currentEnvironmentType == EnvironmentType.PRODUCTION
    }

    override fun getApiBaseUrl(): String {
        return environmentLocalDataSource.getApiBaseUrl()
    }

}
