package ir.vidzy.data.extension

import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.model.response.adapter.ResponseErrorDto
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result

fun <DTO : Any> handleError(response: NetworkResponse<DTO, ResponseErrorDto>) =
    when (response) {
        is NetworkResponse.ApiError ->
            Result.Error(Error.ServerError(response.body?.getErrorMessage()))

        is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
        is NetworkResponse.SuccessWithOutBody -> Result.Error(Error.EmptyResult)
        else -> Result.Error(Error.Unknown)
    }

suspend inline fun <T : Any> requireLogin(
    crossinline userNotLoggedIn: () -> Boolean,
    crossinline block: suspend () -> Result<T>,
): Result<T> {
    if (userNotLoggedIn()) return Result.Error(Error.NotLoggedIn)
    return block()
}

fun <DTO : Any, ITEM, DOMAIN> NetworkResponse<DTO, ResponseErrorDto>.mapEntitiesOrError(
    getList: (DTO) -> List<ITEM>?,
    mapItem: (ITEM) -> DOMAIN,
    emptyError: Error = Error.EmptyResult,
    allowEmpty: Boolean = false,
): Result<List<DOMAIN>> =
    when (this) {
        is NetworkResponse.Success -> {
            val items = getList(body)
            if (items == null || (items.isEmpty() && !allowEmpty)) Result.Error(emptyError)
            else Result.Success(items.map(mapItem))
        }

        is NetworkResponse.SuccessWithOutBody -> Result.Error(emptyError)
        else -> handleError(this)
    }

suspend fun <DTO : Any, ITEM, DOMAIN : Any> NetworkResponse<DTO, ResponseErrorDto>.mapFirstOrError(
    getList: (DTO) -> List<ITEM>?,
    mapOne: suspend (ITEM) -> DOMAIN?,
    emptyError: Error = Error.NotFound,
): Result<DOMAIN> =
    when (this) {
        is NetworkResponse.Success -> {
            val first = getList(body)?.firstOrNull() ?: return Result.Error(emptyError)
            val map = mapOne(first) ?: return Result.Error(emptyError)
            Result.Success(map)
        }

        is NetworkResponse.SuccessWithOutBody -> Result.Error(emptyError)
        else -> handleError(this)
    }

fun <DTO : Any, ITEM, DOMAIN : Any> NetworkResponse<DTO, ResponseErrorDto>.mapLastOrError(
    getList: (DTO) -> List<ITEM>?,
    mapOne: (ITEM) -> DOMAIN,
    emptyError: Error = Error.NotFound,
): Result<DOMAIN> =
    when (this) {
        is NetworkResponse.Success -> {
            val first = getList(body)?.lastOrNull() ?: return Result.Error(emptyError)
            Result.Success(mapOne(first))
        }

        is NetworkResponse.SuccessWithOutBody -> Result.Error(emptyError)
        else -> handleError(this)
    }

suspend fun <DTO : Any, ENTITY, DOMAIN : Any> NetworkResponse<DTO, ResponseErrorDto>.mapEntityOrError(
    getOne: suspend (DTO) -> ENTITY?,
    mapOne: suspend (ENTITY) -> DOMAIN,
    nullError: Error = Error.NotFound,
): Result<DOMAIN> =
    when (this) {
        is NetworkResponse.Success -> {
            val e = getOne(body) ?: return Result.Error(nullError)
            Result.Success(mapOne(e))
        }

        is NetworkResponse.SuccessWithOutBody -> Result.Error(nullError)
        else -> handleError(this)
    }

suspend fun <DTO : Any, ENTITY, DOMAIN : Any> NetworkResponse<DTO, ResponseErrorDto>.mapEntityOrNull(
    getOne: suspend (DTO) -> ENTITY?,
    mapOne: suspend (ENTITY?) -> DOMAIN,
    nullError: Error = Error.NotFound,
): Result<DOMAIN> =
    when (this) {
        is NetworkResponse.Success -> {
            val e = getOne(body)
            Result.Success(mapOne(e))
        }

        is NetworkResponse.SuccessWithOutBody -> Result.Error(nullError)
        else -> handleError(this)
    }

suspend fun <DTO : Any, ENTITY, DOMAIN : Any> NetworkResponse<DTO, ResponseErrorDto>.mapEntityOrError(
    getOne: suspend (DTO) -> ENTITY?,
    mapOne: suspend (ENTITY) -> DOMAIN,
    nullError: Error = Error.NotFound,
    onApiError: (code: Int?, body: ResponseErrorDto?, message: String?) -> Error,
): Result<DOMAIN> =
    when (this) {
        is NetworkResponse.Success -> {
            val e = getOne(body) ?: return Result.Error(nullError)
            Result.Success(mapOne(e))
        }

        is NetworkResponse.ApiError -> {
            Result.Error(onApiError(code, body, body?.getErrorMessage()))
        }

        is NetworkResponse.SuccessWithOutBody -> Result.Error(nullError)
        else -> handleError(this)
    }

suspend fun <DTO : Any> NetworkResponse<DTO, ResponseErrorDto>.mapSuccessOrError(
    block: suspend () -> Unit
): Result<Unit> =
    when (this) {
        is NetworkResponse.Success,
        NetworkResponse.SuccessWithOutBody -> {
            block()
            Result.Success(Unit)
        }

        else -> handleError(this)
    }

fun <DTO : Any> NetworkResponse<DTO, ResponseErrorDto>.mapSuccessOrError(): Result<Unit> =
    when (this) {
        is NetworkResponse.Success,
        NetworkResponse.SuccessWithOutBody -> Result.Success(Unit)

        else -> handleError(this)
    }

fun <DOMAIN : Any> Result<DOMAIN>.getOrThrow(): DOMAIN {
    return when (this) {
        is Result.Success -> data
        is Result.Error -> throw Exception("Error: $error")
    }
}

fun <DOMAIN : Any> Result<DOMAIN>.getOrNull(): DOMAIN? {
    return when (this) {
        is Result.Success -> data
        is Result.Error -> null
    }
}
