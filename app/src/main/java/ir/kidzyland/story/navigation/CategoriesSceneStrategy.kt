package ir.kidzyland.story.navigation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.SceneStrategy

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun rememberCategoriesSceneStrategies(backStack: List<NavKey>): List<SceneStrategy<NavKey>> {
    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val paneDirective = calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(windowAdaptiveInfo)
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(
        backNavigationBehavior = BackNavigationBehavior.PopLatest,
        directive = paneDirective.copy(
            maxHorizontalPartitions = if (
                windowAdaptiveInfo.windowSizeClass.isHeightAtLeastBreakpoint(CATEGORIES_TWO_PANE_MIN_HEIGHT_DP)
            ) minOf(2, paneDirective.maxHorizontalPartitions) else 1,
            maxVerticalPartitions = 1,
            horizontalPartitionSpacerSize = 0.dp,
        ),
    )
    return if (backStack.any { it is AllCategoriesRoute }) listOf(listDetailStrategy) else emptyList()
}

private const val CATEGORIES_TWO_PANE_MIN_HEIGHT_DP = 480
