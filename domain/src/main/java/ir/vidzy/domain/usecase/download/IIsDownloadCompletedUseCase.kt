package ir.vidzy.domain.usecase.download

interface IIsDownloadCompletedUseCase {
    suspend operator fun invoke(entityId: Long): Boolean
}
