package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.HLSItem
import ir.kidzyland.domain.repositories.IStoryRepository
import java.net.URI
import javax.inject.Inject

class GetHLSUrlUsecase @Inject constructor(private val iStoryRepository: IStoryRepository) {

    suspend operator fun invoke(entityId: Long): Result<HLSItem> {
        return when (val result = iStoryRepository.registerStoryHLS(entityId)) {
            is Result.Error -> result
            is Result.Success -> {
                val uri = runCatching { URI(result.data.m3U8Link) }.getOrNull()
                if (uri != null && !uri.host.isNullOrBlank() &&
                    (uri.scheme.equals("https", ignoreCase = true) ||
                            uri.scheme.equals("http", ignoreCase = true))
                )
                    result
                else
                    Result.Error(Error.Unknown)
            }
        }
    }
}
