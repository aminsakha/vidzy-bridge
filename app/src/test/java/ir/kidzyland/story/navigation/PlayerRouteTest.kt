package ir.kidzyland.story.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Test

class PlayerRouteTest {
    @Test
    fun sameStoryUsesSameEntryIdentity() {
        val firstVisit = PlayerRoute(78301L)
        val secondVisit = PlayerRoute(78301L)

        assertEquals(firstVisit.storyId, secondVisit.storyId)
        assertEquals(firstVisit, secondVisit)
        assertEquals(entry(firstVisit).contentKey, entry(secondVisit).contentKey)
    }

    @Test
    fun differentStoriesUseDifferentEntryIdentities() {
        val firstVisit = PlayerRoute(78301L)
        val nextVisit = PlayerRoute(78302L)
        assertNotEquals(firstVisit, nextVisit)
        assertNotEquals(entry(firstVisit).contentKey, entry(nextVisit).contentKey)
    }

    @Test
    fun nestedPlayersRestorePreviousEntriesInOrder() {
        val category = CategoryStoriesRoute(78301L)
        val playerA = PlayerRoute(100L)
        val playerB = PlayerRoute(200L)
        val playerC = PlayerRoute(300L)
        val backStack = NavBackStack<NavKey>(category, playerA)
        val playerAContentKey = entry(playerA).contentKey
        val playerBContentKey = entry(playerB).contentKey

        backStack.add(playerB)
        backStack.add(playerC)
        assertEquals(listOf(category, playerA, playerB, playerC), backStack.toList())

        assertSame(playerC, backStack.removeLastOrNull())
        assertSame(playerB, backStack.last())
        assertEquals(playerBContentKey, entry(backStack.last() as PlayerRoute).contentKey)

        assertSame(playerB, backStack.removeLastOrNull())
        assertSame(playerA, backStack.last())
        assertEquals(playerAContentKey, entry(backStack.last() as PlayerRoute).contentKey)

        assertSame(playerA, backStack.removeLastOrNull())
        assertSame(category, backStack.last())
    }

    private fun entry(route: PlayerRoute) = NavEntry(route) {}
}
