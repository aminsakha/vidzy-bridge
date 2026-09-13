package ir.vidzy.app.feature.home.component

import androidx.compose.runtime.Composable
import ir.vidzy.app.feature.home.HomeContract.Action
import ir.vidzy.domain.model.home.HomeSection
import ir.vidzy.domain.model.home.HomeSectionType

@Composable
internal fun HomeSectionContentDecider(
    section: HomeSection,
    onAction: (Action) -> Unit,
) {
    when (section.type) {
        HomeSectionType.Character ->
            CharacterRail(
                entities = section.entities,
                onCharacterClick = { onAction(Action.CharacterClicked(it)) },
            )

        HomeSectionType.Film,
        HomeSectionType.Serial,
        HomeSectionType.Content,
        ->
            ThumbnailRail(
                title = section.title,
                entities = section.entities,
                showMore = section.showMore,
                onThumbnailClick = {
                    onAction(
                        Action.ThumbnailClicked(
                            section = section,
                            entity = it,
                        )
                    )
                },
                onShowMoreClick = { onAction(Action.ShowMoreClicked(section)) },
            )

        HomeSectionType.Unknown -> Unit
    }
}
