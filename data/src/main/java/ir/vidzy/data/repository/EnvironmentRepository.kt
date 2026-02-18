package ir.vidzy.data.repository


import ir.vidzy.data.datasource.local.EnvironmentLocalDataSource
import ir.vidzy.domain.model.environment.EnvironmentConfig
import ir.vidzy.domain.model.environment.EnvironmentType
import ir.vidzy.domain.repository.IEnvironmentRepository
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

    override fun getImageBaseUrl(): String {
        return environmentLocalDataSource.getImageBaseUrl()
    }

    override fun getVideoBaseUrl(): String {
        return environmentLocalDataSource.getVideoBaseUrl()
    }

}
