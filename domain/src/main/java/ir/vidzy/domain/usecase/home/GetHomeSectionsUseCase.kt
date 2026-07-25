package ir.vidzy.domain.usecase.home

import ir.vidzy.core.domain.DataError
import ir.vidzy.core.domain.Result
import ir.vidzy.domain.model.home.HomeSection
import ir.vidzy.domain.repository.IHomeRepository
import javax.inject.Inject

class GetHomeSectionsUseCase
@Inject
constructor(private val homeRepository: IHomeRepository) {
    suspend operator fun invoke(): Result<List<HomeSection>, DataError.Network> =
        homeRepository.getHomeSections()
}
