package ir.kidzyland.data.models.response.update

import com.google.gson.annotations.SerializedName
import ir.kidzyland.domain.models.Update


data class UpdateDTO(
    @SerializedName("last-version") val lastVersion: String,
    @SerializedName("least-version") val leastVersion: String,
    val title: String,
    val description: String,
    val link: String,
    val newFeaturs: String?,
    val podBoxLink: String?,
    val startDay: String?,
    val endDay: String?,
    val adminMobileNumber: String,
    val userChangedSliderTimerCount: String
)


internal fun UpdateDTO.toDomain(currentVersionCode: Int): Update {
    val isUpdateReady = try {
        lastVersion.toInt() > currentVersionCode
    } catch (e: Exception) {
        false
    }
    val isForce = try {
        leastVersion.toInt() > currentVersionCode
    } catch (e: Exception) {
        false
    }

    val newFeature = newFeaturs?.let {
        it.split(",")
    } ?: run {
        arrayListOf()
    }

    return Update(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title = title,
        description = description,
        link = link,
        newFeatures = newFeature.toMutableList(),
        podBoxLink = podBoxLink ?: "",
        adminMobileNumber = adminMobileNumber,
        userChangedSliderTimerCount = try {
            userChangedSliderTimerCount.toInt()
        } catch (e: Exception) {
            null
        }
    )
}