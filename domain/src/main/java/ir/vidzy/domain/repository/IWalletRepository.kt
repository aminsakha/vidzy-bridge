package ir.vidzy.domain.repository

import ir.vidzy.domain.model.Wallet
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result

interface IWalletRepository {

    suspend fun updateWallet() : Result<Int>

    suspend fun purchaseByWallet(invoiceId: Long) : Result<Boolean>

}