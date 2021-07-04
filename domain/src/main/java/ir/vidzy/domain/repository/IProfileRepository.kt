package ir.vidzy.domain.repository

import ir.vidzy.domain.model.User
import ir.vidzy.domain.base.Result

interface IProfileRepository {

    suspend fun getProfile() : Result<User>
}