@file:JvmName("FetchErrorUtils")

package ir.tonyodev.fetch2

import ir.tonyodev.fetch2core.CLEAR_TEXT_NETWORK_VIOLATION
import ir.tonyodev.fetch2core.CONNECTION_TIMEOUT
import ir.tonyodev.fetch2core.DATABASE_DISK_FULL
import ir.tonyodev.fetch2core.DOWNLOAD_INCOMPLETE
import ir.tonyodev.fetch2core.DOWNLOAD_NOT_FOUND
import ir.tonyodev.fetch2core.EACCES
import ir.tonyodev.fetch2core.EMPTY_RESPONSE_BODY
import ir.tonyodev.fetch2core.ENOENT
import ir.tonyodev.fetch2core.ENOSPC
import ir.tonyodev.fetch2core.ENQUEUED_REQUESTS_ARE_NOT_DISTINCT
import ir.tonyodev.fetch2core.ENQUEUE_NOT_SUCCESSFUL
import ir.tonyodev.fetch2core.ETIMEDOUT
import ir.tonyodev.fetch2core.FAILED_RENAME_FILE_ASSOCIATED_WITH_INCOMPLETE_DOWNLOAD
import ir.tonyodev.fetch2core.FAILED_TO_ADD_COMPLETED_DOWNLOAD
import ir.tonyodev.fetch2core.FAILED_TO_CONNECT
import ir.tonyodev.fetch2core.FAILED_TO_ENQUEUE_REQUEST
import ir.tonyodev.fetch2core.FAILED_TO_ENQUEUE_REQUEST_FILE_FOUND
import ir.tonyodev.fetch2core.FAILED_TO_UPDATE_REQUEST
import ir.tonyodev.fetch2core.FETCH_DATABASE_ERROR
import ir.tonyodev.fetch2core.FETCH_FILE_SERVER_INVALID_RESPONSE_TYPE
import ir.tonyodev.fetch2core.FETCH_FILE_SERVER_URL_INVALID
import ir.tonyodev.fetch2core.FILE_ALLOCATION_ERROR
import ir.tonyodev.fetch2core.FILE_CANNOT_BE_RENAMED
import ir.tonyodev.fetch2core.FILE_NOT_FOUND
import ir.tonyodev.fetch2core.FNC
import ir.tonyodev.fetch2core.HOST_RESOLVE_ISSUE
import ir.tonyodev.fetch2core.INVALID_CONTENT_HASH
import ir.tonyodev.fetch2core.IO404
import ir.tonyodev.fetch2core.NO_ADDRESS_HOSTNAME
import ir.tonyodev.fetch2core.NO_NETWORK_CONNECTION
import ir.tonyodev.fetch2core.READ_TIME_OUT
import ir.tonyodev.fetch2core.REQUEST_DOES_NOT_EXIST
import ir.tonyodev.fetch2core.REQUEST_WITH_FILE_PATH_ALREADY_EXIST
import ir.tonyodev.fetch2core.RESPONSE_NOT_SUCCESSFUL
import ir.tonyodev.fetch2core.SOFTWARE_ABORT_CONNECTION
import ir.tonyodev.fetch2core.UNIQUE_ID_DATABASE
import java.io.IOException
import java.net.SocketTimeoutException

fun getErrorFromThrowable(throwable: Throwable): Error {
    var message = throwable.message ?: ""
    if (throwable is SocketTimeoutException && message.isEmpty()) {
        message = CONNECTION_TIMEOUT
    }
    var error = getErrorFromMessage(message)
    error = when {
        error == Error.UNKNOWN && throwable is SocketTimeoutException -> Error.CONNECTION_TIMED_OUT
        error == Error.UNKNOWN && throwable is IOException -> Error.UNKNOWN_IO_ERROR
        else -> error
    }
    error.throwable = throwable
    return error
}

fun getErrorFromMessage(message: String?): Error {
    return if (message.isNullOrEmpty()) {
        Error.UNKNOWN
    } else if (message.equals(REQUEST_WITH_FILE_PATH_ALREADY_EXIST, true)
            || message.contains(FAILED_TO_ENQUEUE_REQUEST_FILE_FOUND, true)) {
        Error.REQUEST_WITH_FILE_PATH_ALREADY_EXIST
    } else if (message.contains(UNIQUE_ID_DATABASE)) {
        Error.REQUEST_WITH_ID_ALREADY_EXIST
    } else if (message.contains(EMPTY_RESPONSE_BODY, true)) {
        Error.EMPTY_RESPONSE_FROM_SERVER
    } else if (message.equals(FNC, ignoreCase = true) || message.equals(ENOENT, ignoreCase = true)) {
        Error.FILE_NOT_CREATED
    } else if (message.contains(ETIMEDOUT, ignoreCase = true)
            || message.contains(CONNECTION_TIMEOUT, ignoreCase = true)
            || message.contains(SOFTWARE_ABORT_CONNECTION, ignoreCase = true)
            || message.contains(READ_TIME_OUT, ignoreCase = true)) {
        Error.CONNECTION_TIMED_OUT
    } else if (message.equals(IO404, ignoreCase = true) || message.contains(NO_ADDRESS_HOSTNAME)) {
        Error.HTTP_NOT_FOUND
    } else if (message.contains(HOST_RESOLVE_ISSUE)) {
        Error.UNKNOWN_HOST
    } else if (message.equals(EACCES, ignoreCase = true)) {
        Error.WRITE_PERMISSION_DENIED
    } else if (message.equals(ENOSPC, ignoreCase = true)
            || message.equals(DATABASE_DISK_FULL, ignoreCase = true)) {
        Error.NO_STORAGE_SPACE
    } else if (message.equals(FAILED_TO_ENQUEUE_REQUEST, true)) {
        Error.REQUEST_ALREADY_EXIST
    } else if (message.equals(DOWNLOAD_NOT_FOUND, true)) {
        Error.DOWNLOAD_NOT_FOUND
    } else if (message.equals(FETCH_DATABASE_ERROR, true)) {
        Error.FETCH_DATABASE_ERROR
    } else if (message.contains(RESPONSE_NOT_SUCCESSFUL, true) || message.contains(FAILED_TO_CONNECT, true)) {
        Error.REQUEST_NOT_SUCCESSFUL
    } else if (message.contains(INVALID_CONTENT_HASH, true)) {
        Error.INVALID_CONTENT_HASH
    } else if (message.contains(DOWNLOAD_INCOMPLETE, true)) {
        Error.UNKNOWN_IO_ERROR
    } else if (message.contains(FAILED_TO_UPDATE_REQUEST, true)) {
        Error.FAILED_TO_UPDATE_REQUEST
    } else if (message.contains(FAILED_TO_ADD_COMPLETED_DOWNLOAD, true)) {
        Error.FAILED_TO_ADD_COMPLETED_DOWNLOAD
    } else if (message.contains(FETCH_FILE_SERVER_INVALID_RESPONSE_TYPE, true)) {
        Error.FETCH_FILE_SERVER_INVALID_RESPONSE
    } else if (message.contains(REQUEST_DOES_NOT_EXIST, true)) {
        Error.REQUEST_DOES_NOT_EXIST
    } else if (message.contains(NO_NETWORK_CONNECTION, true)) {
        Error.NO_NETWORK_CONNECTION
    } else if (message.contains(FILE_NOT_FOUND, true)) {
        Error.FILE_NOT_FOUND
    } else if (message.contains(FETCH_FILE_SERVER_URL_INVALID, true)) {
        Error.FETCH_FILE_SERVER_URL_INVALID
    } else if (message.contains(ENQUEUED_REQUESTS_ARE_NOT_DISTINCT, true)) {
        Error.ENQUEUED_REQUESTS_ARE_NOT_DISTINCT
    } else if (message.contains(ENQUEUE_NOT_SUCCESSFUL, true)) {
        Error.ENQUEUE_NOT_SUCCESSFUL
    } else if(message.contains(FAILED_RENAME_FILE_ASSOCIATED_WITH_INCOMPLETE_DOWNLOAD, true)) {
        Error.FAILED_TO_RENAME_INCOMPLETE_DOWNLOAD_FILE
    } else if(message.contains(FILE_CANNOT_BE_RENAMED, true)) {
        Error.FAILED_TO_RENAME_FILE
    } else if(message.contains(FILE_ALLOCATION_ERROR, true)) {
        Error.FILE_ALLOCATION_FAILED
    }  else if(message.contains(CLEAR_TEXT_NETWORK_VIOLATION, true)) {
        Error.HTTP_CONNECTION_NOT_ALLOWED
    } else {
        Error.UNKNOWN
    }

}