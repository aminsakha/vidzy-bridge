package ir.vidzy.domain.usecase.download

interface IPauseDownloadUseCase {
    operator fun invoke(entityId: Long)
}
