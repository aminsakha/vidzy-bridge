package ir.vidzy.data.repository

import ir.vidzy.data.source.WalletDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IWalletRepository
import javax.inject.Inject

class WalletRepository @Inject constructor(private val walletDataSource: WalletDataSource) :
    IWalletRepository {

    override suspend fun updateWallet(): Result<Int> = walletDataSource.updateWallet()

    override suspend fun purchaseByWallet(invoiceId: Long): Result<Boolean> =
        walletDataSource.purchaseByWallet(invoiceId)


}