package ir.vidzy.domain.usecase.download

interface IRefreshDownloadsUseCase {
    suspend operator fun invoke()
}
