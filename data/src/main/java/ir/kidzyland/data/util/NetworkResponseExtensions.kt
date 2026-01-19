package ir.kidzyland.data.util


import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.models.response.adapter.Response
import ir.kidzyland.data.models.response.adapter.ResponseError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import java.net.HttpURLConnection

fun getGenericError(response: GenericResponse<*>) = when (response) {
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

suspend fun <DTO : Any, ITEM, DOMAIN> NetworkResponse<Response<DTO>, ResponseError>.mapEntitiesOrError(
    onSuccess: suspend (Response<DTO>) -> List<ITEM>?,
    toDomain: (ITEM) -> DOMAIN,
    defaultError: Error = Error.NotFound,
): Result<List<DOMAIN>> = when (this) {
    is NetworkResponse.Success -> {
        val items = onSuccess(body)
        if (items.isNullOrEmpty()) Result.Error(defaultError)
        else Result.Success(items.map(toDomain))
    }

    is NetworkResponse.SuccessWithOutBody -> Result.Error(defaultError)
    else -> getGenericError(this)
}

fun <DTO : Any, ITEM, DOMAIN : Any> NetworkResponse<Response<DTO>, ResponseError>.mapFirstOrError(
    getList: (Response<DTO>) -> List<ITEM>?,
    toDomain: (ITEM) -> DOMAIN?,
    defaultError: Error = Error.NotFound,
): Result<DOMAIN> = when (this) {
    is NetworkResponse.Success -> {
        val first = getList(body)?.firstOrNull() ?: return Result.Error(defaultError)
        val domain = toDomain(first) ?: return Result.Error(defaultError)
        Result.Success(domain)
    }

    is NetworkResponse.SuccessWithOutBody -> Result.Error(defaultError)
    else -> getGenericError(this)
}

suspend fun <DTO : Any, ENTITY, DOMAIN : Any> NetworkResponse<Response<DTO>, ResponseError>.mapEntityOrError(
    toDomain: suspend (ENTITY) -> DOMAIN?,
    onSuccess: suspend (Response<DTO>) -> ENTITY?,
    customizeGenericError: ((Result.Error) -> Result.Error)? = null,
    defaultError: Error = Error.NotFound
): Result<DOMAIN> = when (this) {
    is NetworkResponse.Success -> {
        val entity = onSuccess(body) ?: return Result.Error(defaultError)
        val domain = toDomain(entity) ?: return Result.Error(defaultError)
        Result.Success(domain)
    }

    is NetworkResponse.SuccessWithOutBody -> Result.Error(defaultError)
    else -> {
        val error = getGenericError(this)
        customizeGenericError?.invoke(error) ?: error
    }
}

suspend fun <DTO : Any> NetworkResponse<Response<DTO>, ResponseError>.mapSuccessOrError(
    onSuccessData: suspend () -> Unit,
): Result<Unit> =
    when (this) {
        is NetworkResponse.Success, NetworkResponse.SuccessWithOutBody -> Result.Success(
            onSuccessData()
        )

        else -> getGenericError(this)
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
