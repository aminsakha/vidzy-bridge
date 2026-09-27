package ir.kidzyland.domain.usecases.base_info

import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class ReportClientMessageUseCase
@Inject
constructor(private val baseInfoRepository: IBaseInfoRepository) {

    suspend operator fun invoke(type: String, metadata: Map<String, Any?>) =
        baseInfoRepository.reportClientMessage(type, metadata)

    companion object {
        const val PLAYBACK_STATS = "playback_stats"
        const val PLAYBACK_ERROR = "playback_error"
        const val APP_CRASH = "app_crash"
    }
}
