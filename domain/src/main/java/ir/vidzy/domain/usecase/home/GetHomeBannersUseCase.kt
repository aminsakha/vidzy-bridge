package ir.vidzy.domain.usecase.home

import ir.vidzy.domain.model.HomeProduct
import ir.vidzy.domain.repository.IHomeRepository
import javax.inject.Inject

class GetHomeBannersUseCase
@Inject
constructor(private val homeRepository: IHomeRepository) {
    suspend operator fun invoke(): List<HomeProduct> = homeRepository.getHomeBanners()
}
