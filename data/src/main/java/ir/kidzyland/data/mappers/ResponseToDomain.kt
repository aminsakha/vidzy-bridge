package ir.kidzyland.data.mappers

import android.util.Log
import ir.kidzyland.data.models.response.BannerItem
import ir.kidzyland.data.models.response.ChildLoginResponse
import ir.kidzyland.data.models.response.DownloadDetailItemResponse
import ir.kidzyland.data.models.response.HLSItemResponse
import ir.kidzyland.data.models.response.HomeTagTreeItem
import ir.kidzyland.data.models.response.StoryItem
import ir.kidzyland.data.models.response.UpdateItem
import ir.kidzyland.data.models.response.UserItem
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.DownloadDetailItem
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.HLSItem
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.models.SearchedStoryState
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.UpdateInfo
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.models.UserType


/**
 *  DependentUser
 */
internal fun ChildLoginResponse.toDomain(isAuthorized: Boolean, phoneNumber: String): User {
    return User(
        ssoId = ssoId.toLong(),
        username = username,
        name = name,
        age = age ?: 0,
        avatar = image,
        gender = gender,
        isAuthorized = isAuthorized,
        userType = UserType.CHILD,
        phoneNumber = phoneNumber,
        isCached = false
    )
}


internal fun UserItem.toDomain(isCached: Boolean): User {
    return User(
        ssoId = ssoId,
        username = username,
        age = age,
        name = name,
        avatar = image,
        gender = gender,
        userType = UserType.CHILD,
        isAuthorized = authorized,
        isCached = isCached,
        phoneNumber = null
    )
}


/**
 * Update App
 */

internal fun UpdateItem.toDomain(currentVersionCode: Int): UpdateInfo {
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

    return UpdateInfo(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title,
        description,
        link,
        newFeature.toMutableList(),
        podBoxLink = podBoxLink ?: "",
        adminMobileNumber = adminMobileNumber,
        freeDownloadLimitCount = try {
            freeDownloadLimitCount.toInt()
        } catch (e: Exception) {
            null
        },
        userChangedSliderTimerCount = try {
            userChangedSliderTimerCount.toInt()
        } catch (e: Exception) {
            null
        }
    )
}

internal fun StoryItem.toDomain(downloadState:DownloadState? = null): SingleStory {
    val galleryImages = imageGallery
        ?.takeIf { it.isNotEmpty() }
        ?.let { items ->
            val hasValidOrder = items.any { it.order != null }
            val sortedItems = if (hasValidOrder) {
                items.sortedBy { it.order ?: Int.MAX_VALUE }
            } else {
                items
            }
            sortedItems.mapNotNull { it.imageHash }.takeIf { hashes -> hashes.isNotEmpty() }
        }

    val galleryTimes = imageGallery
        ?.sortedBy { it.order ?: Int.MAX_VALUE }
        ?.mapNotNull { item ->
            val displayTime = item.displayTime ?: return@mapNotNull null
            if (displayTime > 0) displayTime else null
        }
        ?.takeIf { it.isNotEmpty() }

    Log.d(
        "ImageGalleryDebug",
        "entityId=$entityId " +
                "galleryImages=${galleryImages?.size} " +
                "galleryTimes=$galleryTimes"
    )

    return SingleStory(
        id = id?.toLong() ?: 0,
        entityId = entityId,
        postId = postId?.toLong(),
        imagesGalleryModels = galleryImages ?: imageGalleryIds,
        imagesGalleryTimes = galleryTimes,
        tags = null,
        timelineId = null,
        hasSubscription = true,
        audioFile = customFields?.audioFile?.value,
        audioTitle = customFields?.audioTitle?.value,
        collectionPersianName = null,
        coverImage = customFields?.coverImage?.value,
        displayMode = customFields?.displayMode?.value,
        englishName = customFields?.englishName?.value,
        narrators = customFields?.narrators?.value,
        aboutStory = customFields?.aboutStory?.value,
        author = customFields?.author?.value,
        editor = customFields?.author?.value,
        translator = customFields?.translator?.value,
        illustrator = customFields?.illustrator?.value,
        soundDesigner = customFields?.soundDesigner?.value,
        persianName = customFields?.persianName?.value,
        previewImage = customFields?.previewImage?.value,
        price = customFields?.price?.value,
        studio = customFields?.studio?.value,
        summaryFile = customFields?.summaryFile?.value,
        text = null,
        isFaved = userPostInfo?.favorite ?: false,
        durationTime = customFields?.durationTime?.value,
        episode = null,
        downloadState = downloadState,
        isRated = false,
        submitted = false,
        rate = rate?.rate ?: 0F,
        rateCount = rate?.rateCount ?: 0
    )
}

internal fun StoryItem.toDomain(isSearched: Boolean): SearchedStoryState {
    return isSearched to this.toDomain()

}


internal fun DownloadDetailItemResponse.toDomain(): DownloadDetailItem {
    return DownloadDetailItem(link = progressiveLink, size = size)
}

internal fun HLSItemResponse.toDomain(): HLSItem {
    return HLSItem(
        audioHash = audioHash,
        m3U8Link = m3u8Link!!
    )
}


/**
 * TagTree
 */

internal fun HomeTagTreeItem.toDomain(): HomeTagTree {

    return HomeTagTree(
        id = id,
        name = name,
        displayName = name,
        image = preview,
        iconSquare = icon,
        children = children?.map { it.toDomain() },
        level = level,
        order = order,
    )
}


/**
 * Banner
 */
internal fun BannerItem.toDomain(): Banner {

    return Banner(
        postId = postId,
        entityId = entityId,
        description = description,
        file = file,
        fileType = fileType,
        image = image,
        link = androidLink,
        order = order,
        title = title,
    )
}
