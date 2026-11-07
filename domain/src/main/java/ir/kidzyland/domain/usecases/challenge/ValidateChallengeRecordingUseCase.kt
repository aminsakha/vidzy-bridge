package ir.kidzyland.domain.usecases.challenge

import ir.kidzyland.domain.base.Error
import javax.inject.Inject

class ValidateChallengeRecordingUseCase @Inject constructor() {
    operator fun invoke(durationMs: Long, sizeBytes: Long): Error? = when {
        durationMs <= 0L || sizeBytes <= 0L -> Error.Empty
        durationMs >= 5L * 60 * 1000 -> Error.WrongFormat
        sizeBytes >= 15L * 1024 * 1024 -> Error.FileTooLarge
        else -> null
    }
}
