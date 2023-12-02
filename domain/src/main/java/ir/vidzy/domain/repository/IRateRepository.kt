package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import java.util.Date

interface IRateRepository {

    fun setRememberMeDate(newDate: Date)

    fun setDontShowDate(newDate: Date)

    suspend fun isUserAllowedToRate(marketType: String): Result<Boolean>

}