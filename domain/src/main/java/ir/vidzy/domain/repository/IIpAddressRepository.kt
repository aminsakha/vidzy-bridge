package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result

interface IIpAddressRepository {


    suspend fun isUsingIranianIp() : Result<Boolean>

}