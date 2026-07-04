package ir.vidzy.app.util

import androidx.paging.AsyncPagingDataDiffer
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.recyclerview.widget.ListUpdateCallback
import ir.vidzy.app.view.adapter.basePaging.BaseDiffCallback
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

suspend fun Flow<PagingData<Video>>.firstPageResult(): Result<List<Video>> = coroutineScope {
    val differ =
        AsyncPagingDataDiffer<Video>(
            diffCallback =
                BaseDiffCallback<Video>(
                    areItemsTheSameCallback = { old, new ->
                        old.postId == new.postId && old.entityId == new.entityId
                    },
                    areContentsTheSameCallback = { old, new -> old == new },
                ),
            updateCallback = NoOpListUpdateCallback,
            mainDispatcher = Dispatchers.Main.immediate,
            workerDispatcher = Dispatchers.Default,
        )

    val pagingData = first()
    val submitJob = launch { differ.submitData(pagingData) }

    try {
        when (
            val refresh =
                differ.loadStateFlow
                    .map { it.refresh }
                    .first { it is LoadState.NotLoading || it is LoadState.Error }
        ) {
            is LoadState.Error -> {
                when (val error = refresh.error.toDomainError()) {
                    Error.EmptyResult,
                    Error.NotFound -> Result.Success(emptyList())

                    else -> Result.Error(error)
                }
            }
            is LoadState.NotLoading -> {
                val items = differ.snapshot().items
                if (items.isEmpty()) Result.Success(emptyList()) else Result.Success(items)
            }

            else -> Result.Error(Error.Unknown)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (t: Throwable) {
        Result.Error(t.toDomainError())
    } finally {
        submitJob.cancel()
    }
}

private fun Throwable.toDomainError(): Error = this as? Error ?: Error.Unknown

private object NoOpListUpdateCallback : ListUpdateCallback {
    override fun onInserted(position: Int, count: Int) = Unit

    override fun onRemoved(position: Int, count: Int) = Unit

    override fun onMoved(fromPosition: Int, toPosition: Int) = Unit

    override fun onChanged(position: Int, count: Int, payload: Any?) = Unit
}
