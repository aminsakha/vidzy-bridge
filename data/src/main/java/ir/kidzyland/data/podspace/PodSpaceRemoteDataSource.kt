package ir.kidzyland.data.podspace

import android.content.Context
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.kidzyland.data.models.response.toDomain
import ir.kidzyland.data.util.TokenRefresher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.job
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PodSpaceRemoteDataSource @Inject constructor(
    private val podSpaceApiService: PodSpaceApiService,
    private val tokenRefresher: TokenRefresher,
    @ApplicationContext private val context: Context,
) {
    fun uploadFileToPodSpace(file: File?, folderHash: String?): Flow<Result<PodSpaceUploadFile>> =
        uploadFileToPodSpace(
            file?.toURI()?.toString().orEmpty(),
            folderHash,
            Long.MAX_VALUE,
            listOf("*/*")
        )

    fun uploadFileToPodSpace(
        uriString: String,
        groupHash: String?,
        maxSizeBytes: Long,
        mimeTypes: List<String>,
    ): Flow<Result<PodSpaceUploadFile>> = channelFlow {
        try {
            if (groupHash.isNullOrBlank()) throw Error.UploadFileError(
                500,
                "UploadUserGroupHashNotFound"
            )
            val uri = uriString.toUri()
            val resolver = context.contentResolver
            var name = uri.lastPathSegment.orEmpty().substringAfterLast('/')
            var size = -1L
            when (uri.scheme) {
                "content" -> {
                    resolver.query(
                        uri,
                        arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                        null,
                        null,
                        null
                    )?.use {
                        if (it.moveToFirst()) {
                            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
                            if (nameIndex >= 0) name = it.getString(nameIndex) ?: name
                            if (sizeIndex >= 0 && !it.isNull(sizeIndex)) size = it.getLong(sizeIndex)
                        }
                    }
                }
                "file" -> {
                    size = File(uri.path ?: throw Error.NoFile).length()
                }
                else -> throw Error.NoFile
            }
            val extensionType = MimeTypeMap.getSingleton()
                .getMimeTypeFromExtension(name.substringAfterLast('.', "").lowercase())
            val mime = resolver.getType(uri)?.takeUnless { it == "application/octet-stream" }
                ?: extensionType ?: "application/octet-stream"
            if (mimeTypes.none {
                    it == "*/*" || it == mime || (it.endsWith("/*") && mime.startsWith(
                        it.substringBefore('/') + "/"
                    ))
                }) {
                throw Error.WrongFormat
            }
            if (size > maxSizeBytes) throw Error.FileTooLarge
            if (size < 0L) {
                size = 0L
                (resolver.openInputStream(uri) ?: throw Error.NoFile).use {
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = it.read(buffer)
                        if (count == -1) break
                        size += count
                        if (size > maxSizeBytes) throw Error.FileTooLarge
                    }
                }
            }
            if (size == 0L) throw Error.NoFile
            if (tokenRefresher.refreshToken().isNullOrBlank()) throw Error.NotLoggedIn
            send(Result.Success(PodSpaceUploadFile(name = name, progress = 0)))
            val request = ContentUriRequestBody(
                resolver,
                uri,
                mime.toMediaTypeOrNull(),
                size,
                maxSizeBytes,
                currentCoroutineContext().job
            ) {
                trySend(Result.Success(PodSpaceUploadFile(name = name, progress = it)))
            }
            val response = podSpaceApiService.uploadChallengeFile(
                groupHash,
                MultipartBody.Part.createFormData("file", name, request),
            )
            val result = response.body()?.result
            if (response.isSuccessful && response.body()?.status == 200 && !result?.hash.isNullOrBlank()) {
                send(Result.Success(result.toDomain()))
            } else {
                send(
                    Result.Error(
                        Error.UploadFileError(
                            response.code(),
                            response.headers()["reference-id"]
                        )
                    )
                )
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            currentCoroutineContext().ensureActive()
            send(
                Result.Error(
                    when (error) {
                        is Error -> error
                        is FileNotFoundException, is SecurityException -> Error.NoFile
                        is IOException -> (error.cause as? Error) ?: Error.Internet
                        else -> Error.Unknown
                    }
                )
            )
        }
    }.flowOn(Dispatchers.IO)
}
