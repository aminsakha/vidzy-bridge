package ir.kidzyland.data.util


import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.models.response.adapter.Response
import ir.kidzyland.data.models.response.adapter.ResponseError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result

fun handleError(response: GenericResponse<*>) = when (response) {
    is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body.getErrorMessage()))
    is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
    is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
    else -> Result.Error(Error.Unknown)
}

suspend inline fun <T : Any> requireLogin(
    crossinline userNotLoggedIn: () -> Boolean,
    crossinline block: suspend () -> Result<T>,
): Result<T> {
    if (userNotLoggedIn()) return Result.Error(Error.NotLoggedIn)
    return block()
}

fun <DTO : Any, ITEM, DOMAIN> NetworkResponse<Response<DTO>, ResponseError>.mapEntitiesOrError(
    getList: (Response<DTO>) -> List<ITEM>?,
    mapItem: (ITEM) -> DOMAIN,
    emptyError: Error = Error.NotFound,
): Result<List<DOMAIN>> = when (this) {
    is NetworkResponse.Success -> {
        val items = getList(body)
        if (items.isNullOrEmpty()) Result.Error(emptyError)
        else Result.Success(items.map(mapItem))
    }

    is NetworkResponse.SuccessWithOutBody -> Result.Error(emptyError)
    else -> handleError(this)
}

fun <DTO : Any, ITEM, DOMAIN : Any> NetworkResponse<Response<DTO>, ResponseError>.mapFirstOrError(
    getList: (Response<DTO>) -> List<ITEM>?,
    mapOne: (ITEM) -> DOMAIN,
    emptyError: Error = Error.NotFound,
): Result<DOMAIN> = when (this) {
    is NetworkResponse.Success -> {
        val first = getList(body)?.firstOrNull() ?: return Result.Error(emptyError)
        Result.Success(mapOne(first))
    }

    is NetworkResponse.SuccessWithOutBody -> Result.Error(emptyError)
    else -> handleError(this)
}

fun <DTO : Any, ENTITY, DOMAIN : Any> NetworkResponse<Response<DTO>, ResponseError>.mapEntityOrError(
    getOne: (Response<DTO>) -> ENTITY?,
    mapOne: (ENTITY) -> DOMAIN,
    nullError: Error = Error.NotFound,
): Result<DOMAIN> = when (this) {
    is NetworkResponse.Success -> {
        val e = getOne(body) ?: return Result.Error(nullError)
        Result.Success(mapOne(e))
    }

    is NetworkResponse.SuccessWithOutBody -> Result.Error(nullError)
    else -> handleError(this)
}

fun <DTO : Response<Any>> NetworkResponse<DTO, ResponseError>.mapSuccessOrError(): Result<Unit> =
    when (this) {
        is NetworkResponse.Success, NetworkResponse.SuccessWithOutBody -> Result.Success(Unit)

        else -> handleError(this)
    }

fun <DOMAIN : Any> Result<DOMAIN>.getOrThrow(): DOMAIN {
    return when (this) {
        is Result.Success -> data
        is Result.Error -> throw kotlin.Exception("Error: $error")
    }
}


fun <JsonModel : Any, DomainModel : Any> GenericResponse<JsonModel>.getApiResult(
    successWithoutBodyMapper: () -> Result<DomainModel> = { Result.Error(Error.EmptyResult) },
    successMapper: (response: Response<JsonModel>) -> Result<DomainModel>,
): Result<DomainModel> {

    return when (this) {
        is NetworkResponse.Success<Response<JsonModel>> -> {
            this.body.let { response ->
                successMapper(response)
            } ?: run {
                Result.Error(Error.EmptyResult)
            }
        }

        NetworkResponse.SuccessWithOutBody -> {
            successWithoutBodyMapper()
        }

        is NetworkResponse.ApiError<ResponseError> -> {
            Result.Error(Error.ServerError(body.getErrorMessage()))
        }

        is NetworkResponse.AuthenticationError<ResponseError> -> {
            Result.Error(Error.TokenExpired)
        }

        is NetworkResponse.NetworkError -> {
            Result.Error(Error.Internet)
        }

        is NetworkResponse.UnknownError -> {
            Result.Error(Error.Unknown)
        }
    }
}
