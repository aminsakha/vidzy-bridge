package ir.kidzyland.data.source

import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result

open class BaseDataSource {

    fun <T : Any> handleError(response: GenericResponse<T>) = when (response) {
        is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body.getErrorMessage()))
        is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
        is NetworkResponse.SuccessWithOutBody -> Result.Error(Error.EmptyResult)
        else -> Result.Error(Error.Unknown)
    }

}