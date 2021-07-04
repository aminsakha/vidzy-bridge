package ir.vidzy.data.source

import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import javax.inject.Inject

class ProfileDataSource @Inject constructor(private val userDAO: UserDAO) {


    suspend fun getProfile() : Result<User> {
        val user = userDAO.getUser()
        user?.let { return Result.Success(it.toDomain()) }

        return Result.Error(Error.NotLoggedIn)
    }

}