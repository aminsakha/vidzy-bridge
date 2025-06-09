package ir.kidzyland.data.mappers

import ir.kidzyland.data.models.response.AvatarCat
import ir.kidzyland.data.models.response.AvatarItem
import ir.kidzyland.data.models.response.BannerItem
import ir.kidzyland.data.models.response.ChildLoginResponse
import ir.kidzyland.data.models.response.ChildrenItem
import ir.kidzyland.data.models.response.CollectionItem
import ir.kidzyland.data.models.response.ConfirmOTPResponse
import ir.kidzyland.data.models.response.CreateChildResponse
import ir.kidzyland.data.models.response.DependentUserItem
import ir.kidzyland.data.models.response.GuestCreditResponse
import ir.kidzyland.data.models.response.GuidItem
import ir.kidzyland.data.models.response.HLSItemResponse
import ir.kidzyland.data.models.response.HomeTagTreeItem
import ir.kidzyland.data.models.response.ProfileResponse
import ir.kidzyland.data.models.response.RateReportResponse
import ir.kidzyland.data.models.response.StaticsFieldsItem
import ir.kidzyland.data.models.response.StoryItem
import ir.kidzyland.data.models.response.StreamItemResponse
import ir.kidzyland.data.models.response.UpdateItem
import ir.kidzyland.data.models.response.UserPostInfoItem
import ir.kidzyland.data.models.response.VerifyOtpForParentResponse
import ir.kidzyland.domain.models.Avatar
import ir.kidzyland.domain.models.AvatarCategory
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.models.CampaignGuid
import ir.kidzyland.domain.models.Child
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.domain.models.DependentUser
import ir.kidzyland.domain.models.GuestCredit
import ir.kidzyland.domain.models.HLSItem
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StoryInfo
import ir.kidzyland.domain.models.StoryRateReport
import ir.kidzyland.domain.models.StreamItem
import ir.kidzyland.domain.models.UpdateInfo
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.models.UserStoryStatics


internal fun VerifyOtpForParentResponse.toDomain(): User {
    return User(
        userId = userId,
        token = accessToken,
        username = username,
        nickName = null,
        firstName = null,
        lastName = null,
        picture = null,
        age = 0
    )
}


/**
 *  DependentUser
 */
internal fun ChildLoginResponse.toDomain(): User {
    return User(
        userId = userId,
        username = username,
        nickName = nickname,
        firstName = null,
        lastName = null,
        picture = null,
        age = age ?: 0
    )
}

internal fun CreateChildResponse.toDomain(): User {
    return User(
        userId = userId.toLong(),
        username = username,
        nickName = nickname,
        firstName = null,
        lastName = null,
        picture = null,
        age = age ?: 0
    )
}

internal fun ConfirmOTPResponse.toDomain(): User {
    return User(
        userId = userId,
        token = accessToken,
        username = username,
        nickName = null,
        firstName = null,
        lastName = null,
        picture = null,
        age = 0
    )
}

/**
 * Child
 */
internal fun ChildrenItem.toDomain(): Child {
    return Child(
        avatar = avatar,
        nickname = nickname,
        ssoId = ssoId,
        userId = userId,
        username = username,
        age = age?:-1,
        gender = gender
    )
}

internal fun DependentUserItem.toDomain(): DependentUser {
    return DependentUser(
        userId = userId,
        ssoId = ssoId,
        avatar = avatar,
        nickname = nickname,
        privateInfo = privateInfo,
        username = username
    )
}


/**
 * Profile
 */

internal fun ProfileResponse.toDomain(accessToken: String): User {
    return User(
        userId = entity.userId,
        ssoId = entity.ssoId,
        token = accessToken,
        username = entity.username,
        nickName = entity.nickName,
        firstName = entity.firstName,
        lastName = entity.lastName,
        picture = entity.profileImage,
        age = entity.age
    )
}

/**
 * Guest can play
 */

internal fun GuestCreditResponse.toDomain(): GuestCredit {
    return GuestCredit(
        canPlay = canPlay,
        listenedCount = listenCount
    )
}


/**
 * Avatar
 */

internal fun AvatarCat.toDomain(): AvatarCategory {
    return AvatarCategory(
        name = packageName,
        imageHash = avatars[0].picture,
        avatars = avatars.map { it.toDomain() })
}

internal fun AvatarItem.toDomain(): Avatar {
    return Avatar(imageHash = picture)
}

/**
 * Update App
 */

internal fun UpdateItem.toDomain(currentVersionCode: Int): UpdateInfo {
    val isUpdateReady = try {
        lastVersion.value.toInt() > currentVersionCode
    } catch (e: Exception) {
        false
    }
    val isForce = try {
        leastVersion.value.toInt() > currentVersionCode
    } catch (e: Exception) {
        false
    }

    val newFeature = newFeaturs?.let {
        it.value.split(",")
    } ?: run {
        arrayListOf()
    }

    return UpdateInfo(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title.value,
        description.value,
        link.value,
        newFeature.toMutableList(),
        podBoxLink = podBoxLink?.value.toString(),
        startDay = startDay?.value.toString(),
        endDay = endDay?.value.toString(),
        adminMobileNumber = adminMobileNumber?.value,
        freeDownloadLimitCount = try {
            freeDownloadLimitCount.value.toInt()
        } catch (e: Exception) {
            null
        },
        storyLimitCountForGuestUser = try {
            storyLimitCountForGuestUser.value.toInt()
        } catch (e: Exception) {
            null
        },
        userChangedSliderTimerCount = try {
            userChangedSliderTimerCount.value.toInt()
        } catch (e: Exception) {
            null
        }
    )
}

/**
 * Guid
 */

internal fun GuidItem.toDomain(): CampaignGuid {

    return CampaignGuid(
        title.value,
        guidDescription.value,
        tagTreeId.value,
        tagTree.value,
        link?.value,
        buttonTitle?.value,
        isActive = try {
            isActive?.value.toBoolean()
        } catch (e: Exception) {
            null
        },
        goalCount = try {
            goalCount?.value?.toInt()
        } catch (e: Exception) {
            null
        }
    )
}

/**
 * UserStoryStatics
 */
internal fun StaticsFieldsItem.toDomain(): UserStoryStatics {
    return UserStoryStatics(
        storyIds = storyIds.toMutableList(),
        totalReadCount = totalReadCount
    )
}

// TODO: must remove
internal fun StoryItem.toDomain(): SingleStory {
    return SingleStory(
        id = id?.toLong() ?: 0,
        entityId = entityId.toLong(),
        postId = postId?.toLong(),
        imagesGalleryModels = imageGallery,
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
        isFaved = false,
        durationTime = customFields?.durationTime?.value,
        episode = null,
        downloadState = null,
        isRated = false,
        submitted = false,
        rate = rate?.rate ?: 0F,
        rateCount = rate?.rateCount ?: 0
    )
}

internal fun CollectionItem.toDomain(): ir.kidzyland.domain.models.Collection {
    return Collection(
        id = id,
        entityId = entityId,
        coverImage = fields.coverImage?.value,
        persianName = fields.persianName?.value,
        previewImage = fields.previewImage?.value,
        price = fields.price?.value,
    )
}

internal fun StreamItemResponse.toDomain(userToken: String): StreamItem {
    return StreamItem(userToken = userToken, link = progressiveLink, size = size)
}

internal fun HLSItemResponse.toDomain(userToken: String): HLSItem {
    return HLSItem(
        userToken = userToken,
        consumLink = consumLink,
        produceLink = produceLink,
        refreshLink = refreshLink,
        manifest = manifest,
        m3U8Link = m3U8Link
    )
}

internal fun UserPostInfoItem.toDomain(): StoryInfo {
    return StoryInfo(
        favorite = favorite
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
        code = null,
        level = level,
        order = order,
    )
}


/**
 * Banner
 */
internal fun BannerItem.toDomain(): Banner {

    val bannerType = when (bannerType) {
        "slider" -> BannerType.SLIDER
        "news" -> BannerType.NEWS
        else -> BannerType.SLIDER
    }
    return Banner(
        postId = postId,
        entityId = entityId,
        bannerType = bannerType,
        description = description,
        file = file,
        fileType = fileType,
        image = image,
        link = androidLink,
        order = order,
        title = title,
    )
}

/**
 * RateStory
 */
internal fun RateReportResponse.toDomain(): StoryRateReport {
    return StoryRateReport(
        storyId = entity.storyId,
        averageRating = entity.averageRating,
        totalRatings = entity.totalRatings
    )
}