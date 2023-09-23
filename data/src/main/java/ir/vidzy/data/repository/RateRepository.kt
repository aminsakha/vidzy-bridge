package ir.vidzy.data.repository

import ir.vidzy.data.source.RateDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IRateRepository
import java.util.Date
import javax.inject.Inject

class RateRepository @Inject constructor(private val rateDataSource: RateDataSource) :
    IRateRepository {
    override fun setRememberMeDate(newDate: Date) {
        rateDataSource.setRememberMeDate(newDate)
    }

    override fun setDontShowDate(newDate: Date) {
        rateDataSource.setDontShowDate(newDate)
    }

    override suspend fun isUserAllowedToRate(marketType: String): Result<Boolean> {
        return rateDataSource.isUserAllowedToRate(marketType)
    }
}