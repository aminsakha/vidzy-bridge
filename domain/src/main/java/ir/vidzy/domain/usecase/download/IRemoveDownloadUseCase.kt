package ir.vidzy.domain.usecase.download

interface IRemoveDownloadUseCase {
    operator fun invoke(entityId: Long)
}
