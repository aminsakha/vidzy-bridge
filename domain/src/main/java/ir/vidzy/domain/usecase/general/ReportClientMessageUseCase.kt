package ir.vidzy.domain.usecase.general

import ir.vidzy.domain.model.ClientMessageType
import ir.vidzy.domain.repository.IGeneralRepository
import javax.inject.Inject

class ReportClientMessageUseCase @Inject constructor(private val repository: IGeneralRepository) {

    suspend operator fun invoke(
        type: ClientMessageType,
        metadata: Map<String, Any?>,
    ) = repository.reportClientMessage(type, metadata)
}
