package ir.vidzy.domain.usecase.subscription

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Voucher
import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class CheckVoucherUseCase @Inject constructor(private val repository: ISubscriptionRepository) {
    suspend operator fun invoke(voucherHash: String): Result<Voucher> {
        return repository.checkVoucher(voucherHash)
    }
}
