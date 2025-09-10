package ir.vidzy.data.repository

import ir.vidzy.data.source.remote.IpAddressDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IIpAddressRepository
import javax.inject.Inject

class IpAddressRepository @Inject constructor(private val ipAddressDataSource: IpAddressDataSource) :
    IIpAddressRepository {

    override suspend fun isUsingIranianIp(): Result<Boolean> {
        return ipAddressDataSource.isUsingIranianIp()
    }


}