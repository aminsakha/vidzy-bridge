package ir.vidzy.data.mapper.home

import ir.vidzy.data.model.response.home.HomeSectionDto
import ir.vidzy.data.model.response.home.HomeSectionEntityDto
import ir.vidzy.domain.model.home.HomeSection
import ir.vidzy.domain.model.home.HomeSectionEntity
import ir.vidzy.domain.model.home.HomeSectionType

internal fun HomeSectionDto.toDomain(): HomeSection {
    val sectionType = type.toHomeSectionType()

    return HomeSection(
        title = title.orEmpty(),
        type = sectionType,
        typeId = typeId.orEmpty(),
        showMore = showMore ?: false,
        tagName = tagName,
        entities = entities.orEmpty().map { it.toDomain(sectionType) },
    )
}

private fun HomeSectionEntityDto.toDomain(sectionType: HomeSectionType): HomeSectionEntity =
    HomeSectionEntity(
        entityId = entityId ?: 0L,
        title = title.orEmpty(),
        thumbnailImageHash =
            when (sectionType) {
                HomeSectionType.Film,
                HomeSectionType.Serial,
                HomeSectionType.Content,
                -> thumbnailImageHash

                HomeSectionType.Character,
                HomeSectionType.Unknown,
                -> null
            },
        imageHash =
            when (sectionType) {
                HomeSectionType.Character -> imageHash
                HomeSectionType.Film,
                HomeSectionType.Serial,
                HomeSectionType.Content,
                HomeSectionType.Unknown,
                -> null
            },
    )
