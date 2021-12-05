package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WalletApiService {

    @NeedAuthentication
    @GET("/api/wallet/getCreditWithSign")
    suspend fun updateWallet() : GenericResponse<Int>


    @NeedAuthentication
    @GET("/api/wallet/payInvoiceByCreditWithSign")
    suspend fun purchaseByWallet(
        @Query("invoiceId") invoiceId: Long
    ) : GenericResponse<Boolean>
}