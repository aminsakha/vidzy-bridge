package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject

class ProfileRepositoryUseCase @Inject constructor(private val profileRepository: IProfileRepository) {

    /**
     * Me
     */

    fun isLoggedIn() = profileRepository.isLoggedIn()

    suspend fun isMe(userId: Long) = profileRepository.isMe(userId)

    suspend fun getProfile(updateFromServer: Boolean = false) =
        profileRepository.getProfile(updateFromServer)

    suspend fun makePrivate() = profileRepository.makePrivate()

    suspend fun makePublic() = profileRepository.makePublic()

    suspend fun updateProfile() = profileRepository.updateProfile()

    suspend fun updateProfile(newName: String, newAge: Int, newAvatar: String?) =
        profileRepository.updateProfile(newName, newAge, newAvatar)

    suspend fun getFavGames(gameCount: Int) = profileRepository.getFavGames(gameCount)

    suspend fun getRecentGames() = profileRepository.getRecentGames()

    suspend fun getAvatars() = profileRepository.getAvatars()

    suspend fun getAvatarsForLogin() = profileRepository.getAvatarsForLogin()

    suspend fun logout() = profileRepository.logout()

    /**
     * Other user
     */

    suspend fun getAnotherUserMetadata(username: String) =
        profileRepository.getAnotherUserMetadata(username)

    suspend fun getAnotherUserMetadataWithSSO(ssoId: Int) =
        profileRepository.getAnotherUserMetadataWithSSO(ssoId)

    suspend fun getSuggestedGames(userId: String) = profileRepository.getSuggestedGames(userId)

}