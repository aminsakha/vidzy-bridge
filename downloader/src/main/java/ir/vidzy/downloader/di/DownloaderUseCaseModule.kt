package ir.vidzy.downloader.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.domain.usecase.download.IDownloadUpdatesUseCase
import ir.vidzy.domain.usecase.download.IDownloadsListUseCase
import ir.vidzy.domain.usecase.download.IGetDownloadUseCase
import ir.vidzy.domain.usecase.download.IIsDownloadCompletedUseCase
import ir.vidzy.domain.usecase.download.ILoadDownloadsUseCase
import ir.vidzy.domain.usecase.download.IPauseDownloadUseCase
import ir.vidzy.domain.usecase.download.IRefreshDownloadsUseCase
import ir.vidzy.domain.usecase.download.IRemoveDownloadUseCase
import ir.vidzy.domain.usecase.download.IResumeDownloadUseCase
import ir.vidzy.domain.usecase.download.IStartDownloadUseCase
import ir.vidzy.downloader.domain.usecase.DownloadUpdatesUseCase
import ir.vidzy.downloader.domain.usecase.DownloadsListUseCase
import ir.vidzy.downloader.domain.usecase.GetDownloadUseCase
import ir.vidzy.downloader.domain.usecase.IsDownloadCompletedUseCase
import ir.vidzy.downloader.domain.usecase.LoadDownloadsUseCase
import ir.vidzy.downloader.domain.usecase.PauseDownloadUseCase
import ir.vidzy.downloader.domain.usecase.RefreshDownloadsUseCase
import ir.vidzy.downloader.domain.usecase.RemoveDownloadUseCase
import ir.vidzy.downloader.domain.usecase.ResumeDownloadUseCase
import ir.vidzy.downloader.domain.usecase.StartDownloadUseCase

@Module
@InstallIn(ViewModelComponent::class)
abstract class DownloaderUseCaseModule {

    @Binds
    abstract fun bindGetDownloadUseCase(getDownloadUseCase: GetDownloadUseCase): IGetDownloadUseCase

    @Binds
    abstract fun bindIsDownloadCompletedUseCase(
        isDownloadCompletedUseCase: IsDownloadCompletedUseCase
    ): IIsDownloadCompletedUseCase

    @Binds
    abstract fun bindLoadDownloadsUseCase(
        loadDownloadsUseCase: LoadDownloadsUseCase
    ): ILoadDownloadsUseCase

    @Binds
    abstract fun bindPauseDownloadUseCase(
        pauseDownloadUseCase: PauseDownloadUseCase
    ): IPauseDownloadUseCase

    @Binds
    abstract fun bindRefreshDownloadsUseCase(
        refreshDownloadsUseCase: RefreshDownloadsUseCase
    ): IRefreshDownloadsUseCase

    @Binds
    abstract fun bindRemoveDownloadUseCase(
        removeDownloadUseCase: RemoveDownloadUseCase
    ): IRemoveDownloadUseCase

    @Binds
    abstract fun bindResumeDownloadUseCase(
        resumeDownloadUseCase: ResumeDownloadUseCase
    ): IResumeDownloadUseCase

    @Binds
    abstract fun bindStartDownloadUseCase(
        startDownloadUseCase: StartDownloadUseCase
    ): IStartDownloadUseCase

    @Binds
    abstract fun bindDownloadListUseCase(
        downloadListUseCase: DownloadsListUseCase
    ): IDownloadsListUseCase

    @Binds
    abstract fun bindDownloadUpdatesUseCase(
        downloadUpdatesUseCase: DownloadUpdatesUseCase
    ): IDownloadUpdatesUseCase
}
