package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.api.CommentApiService
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.repository.CommentRepository
import ir.vidzy.data.source.remote.CommentDataSource
import ir.vidzy.domain.repository.ICommentRepository
import ir.vidzy.domain.usecase.CommentRepositoryUseCase


@Module
@InstallIn(ViewModelComponent::class)
abstract class CommentBindingModule {

    @Binds
    abstract fun bindCommentRepository(commentRepository: CommentRepository): ICommentRepository

}

@Module
@InstallIn(ActivityComponent::class)
class CommentModule {

    @Provides
    fun provideCommentRepositoryUseCase(commentRepository: CommentRepository) =
        CommentRepositoryUseCase(commentRepository)

    @Provides
    fun provideCommentDataSource(
        commentApiService: CommentApiService,
        userDAO: UserDAO
    ) = CommentDataSource(commentApiService, userDAO)

}