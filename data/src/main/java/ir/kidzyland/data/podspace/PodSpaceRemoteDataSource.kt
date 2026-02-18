package ir.kidzyland.data.podspace

import io.tus.java.client.TusClient
import io.tus.java.client.TusUpload
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.models.response.PodSpaceUploadFileResultDTO
import ir.kidzyland.data.models.response.toDomain
import ir.kidzyland.data.util.CheckConnectivityUtil
import ir.kidzyland.data.util.TokenRefresher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.story.view.utils.AppLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PodSpaceRemoteDataSource @Inject constructor(
    private val podSpaceApiService: PodSpaceApiService,
    private val tusClient: TusClient,
    private val tokenRefresher: TokenRefresher,
) {

    fun uploadFileToPodSpace(file: File?, folderHash: String?): Flow<Result<PodSpaceUploadFile>> =
        flow {
            if (file == null) {
                emit(Result.Error(Error.NoFile))
                return@flow
            }

            val accessToken = tokenRefresher.refreshToken()

            if (folderHash.isNullOrEmpty()) {
                emit(Result.Error(Error.UploadFileError(500, "UploadUserGroupHashNotFound")))
                return@flow
            }

            val totalBytes: Long
            val uploader =
                try {
                    tusClient.headers =
                        mapOf(Pair(BuildConfig.AUTH_KEY, "${BuildConfig.AUTH_VALUE} $accessToken"))

                    val tusUpload =
                        TusUpload(file).apply {
                            // add needed metadata
                            metadata["fileFullName"] = file.name
                            metadata["userGroupHash"] = folderHash
                        }

                    totalBytes = tusUpload.size
                    AppLog.d("File fingerprint is : ${tusUpload.fingerprint}")

                    tusClient.resumeOrCreateUpload(tusUpload).apply { chunkSize = 10 * 1024 }
                } catch (e: Exception) {
                    emit(Result.Error(Error.Internet))
                    return@flow
                }

            try {
                while (uploader.uploadChunk() > -1) {
                    val bytesUploaded = uploader.offset
                    val progress = (bytesUploaded.toDouble() / totalBytes) * 100
                    AppLog.d(
                        "Uploading ${file.name} & uploaded size is : ${bytesUploaded.bytesToHumanReadableSize()} & progress is : ${progress}. . ."
                    )

                    emit(
                        Result.Success(
                            PodSpaceUploadFileResultDTO(name = file.name, progress = progress.toInt())
                                .toDomain()
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (
                    CheckConnectivityUtil.checkHasConnectionAndInternet() ==
                    CheckConnectivityUtil.ConnectivityState.HASINTERNET
                ) {
                    emit(Result.Error(Error.UploadFileError(500, "UploadTimeOut")))
                } else {
                    emit(Result.Error(Error.Internet))
                }
                return@flow
            }

            try {
                uploader.finish(true)
                AppLog.d("${file.name} Uploaded Successfully")
                AppLog.d("Uploaded file URL is :  ${uploader.uploadURL}")

                emit(getUploadedFileHash(uploader.uploadURL))
            } catch (e: Exception) {
                e.printStackTrace()
                emit(Result.Error(Error.UploadFileError(502, "UploadNotFinished")))
            }
        }.flowOn(Dispatchers.IO)

    private suspend fun getUploadedFileHash(uploadedFileUrl: URL): Result<PodSpaceUploadFile> {
        val fingerprint = uploadedFileUrl.toString().split("/").last()
        val response = podSpaceApiService.getUploadedFileData(fingerprint)

        val headers = response.headers()

        return if (
            response.code() == HttpURLConnection.HTTP_OK &&
            !response.body()?.result?.hash.isNullOrEmpty()
        ) {
            Result.Success(response.body()!!.result!!.toDomain())
        } else {
            Result.Error(Error.UploadFileError(response.code(), headers.get("reference-id")))
        }
    }

    private fun Double.bytesToHumanReadableSize() =
        when {
            this >= 1 shl 30 -> "%.1f GB".format(this / (1 shl 30))
            this >= 1 shl 20 -> "%.1f MB".format(this / (1 shl 20))
            this >= 1 shl 10 -> "%.0f kB".format(this / (1 shl 10))
            else -> "$this bytes"
        }

    private fun Long.bytesToHumanReadableSize() = this.toDouble().bytesToHumanReadableSize()
}
