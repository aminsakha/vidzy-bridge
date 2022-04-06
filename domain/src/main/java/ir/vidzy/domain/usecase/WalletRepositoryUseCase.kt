package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IWalletRepository
import javax.inject.Inject

class WalletRepositoryUseCase @Inject constructor(private val iWalletRepository: IWalletRepository) {

    suspend fun updateWallet() = iWalletRepository.updateWallet()

    suspend fun purchaseByWallet(invoiceId: Long) = iWalletRepository.purchaseByWallet(invoiceId)

}