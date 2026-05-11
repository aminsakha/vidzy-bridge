package ir.vidzy.domain.usecase.download

interface IResumeDownloadUseCase {
    operator fun invoke(entityId: Long)
}
