package ir.kidzyland.data.util

import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.models.response.adapter.Response
import ir.kidzyland.data.models.response.adapter.ResponseError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import java.net.HttpURLConnection

fun <DTO : Any, ITEM, DOMAIN> NetworkResponse<Response<DTO>, ResponseError>.mapEntitiesOrError(
    getList: (Response<DTO>) -> List<ITEM>?,
    mapItem: (ITEM) -> DOMAIN,
    emptyError: Error = Error.NotFound,
): Result<List<DOMAIN>> =
    when (this) {
        is NetworkResponse.Success -> {
            val items = getList(body)
            if (items.isNullOrEmpty()) Result.Error(emptyError)
            else Result.Success(items.map(mapItem))
        }

        is NetworkResponse.SuccessWithOutBody -> Result.Error(emptyError)
        else -> getGenericError(this)
    }

fun <DTO : Any, ITEM, DOMAIN> NetworkResponse<Response<DTO>, ResponseError>.mapEntitiesAllowEmpty(
    getList: (Response<DTO>) -> List<ITEM>?,
    mapItem: (ITEM) -> DOMAIN,
): Result<List<DOMAIN>> =
    when (this) {
        is NetworkResponse.Success -> {
            val items = getList(body).orEmpty()
            Result.Success(items.map(mapItem))
        }

        is NetworkResponse.SuccessWithOutBody -> Result.Success(emptyList())

        else -> getGenericError(this)
    }

fun <DTO : Any, ITEM, DOMAIN : Any> NetworkResponse<Response<DTO>, ResponseError>.mapFirstOrError(
    getList: (Response<DTO>) -> List<ITEM>?,
    mapOne: (ITEM) -> DOMAIN?,
    emptyError: Error = Error.NotFound,
): Result<DOMAIN> =
    when (this) {
        is NetworkResponse.Success -> {
            val first = getList(body)?.firstOrNull() ?: return Result.Error(emptyError)
            val domain = mapOne(first) ?: return Result.Error(emptyError)
            Result.Success(domain)
        }

        is NetworkResponse.SuccessWithOutBody -> Result.Error(emptyError)
        else -> getGenericError(this)
    }

suspend fun <DTO : Any, ENTITY, DOMAIN : Any> NetworkResponse<Response<DTO>, ResponseError>
    .mapEntityOrError(
    getOne: (Response<DTO>) -> ENTITY?,
    mapOne: suspend (ENTITY) -> DOMAIN?,
    nullError: Error = Error.NotFound,
): Result<DOMAIN> =
    when (this) {
        is NetworkResponse.Success -> {
            val entity = getOne(body) ?: return Result.Error(nullError)
            val domain = mapOne(entity) ?: return Result.Error(nullError)
            Result.Success(domain)
        }

        is NetworkResponse.SuccessWithOutBody -> Result.Error(nullError)
        else -> getGenericError(this)
    }

fun <DTO : Any> NetworkResponse<Response<DTO>, ResponseError>.mapSuccessOrError(): Result<Unit> =
    when (this) {
        is NetworkResponse.Success,
        NetworkResponse.SuccessWithOutBody -> Result.Success(Unit)

        else -> getGenericError(this)
    }

fun <DOMAIN : Any> Result<DOMAIN>.getOrThrow(): DOMAIN {
    return when (this) {
        is Result.Success -> data
        is Result.Error -> throw kotlin.Exception("Error: $error")
    }
}

suspend fun <DTO : Any> NetworkResponse<Response<DTO>, ResponseError>.onResponse(
    onError: () -> Unit = {},
    onSuccess: suspend (Response<DTO>?) -> Unit = {},
): NetworkResponse<Response<DTO>, ResponseError> {
    when (this) {
        is NetworkResponse.Success -> onSuccess(this.body)
        NetworkResponse.SuccessWithOutBody -> onSuccess(null)

        is NetworkResponse.ApiError<*>,
        is NetworkResponse.AuthenticationError<*>,
        is NetworkResponse.NetworkError,
        is NetworkResponse.UnknownError -> onError()
    }
    return this
}

private fun getGenericError(response: GenericResponse<*>) =
    when (response) {
        is NetworkResponse.ApiError -> {
            when (response.code) {
                HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                else -> Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
        }

        is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)

        is NetworkResponse.NetworkError -> Result.Error(Error.Internet)

        else -> Result.Error(Error.Unknown)
    }
