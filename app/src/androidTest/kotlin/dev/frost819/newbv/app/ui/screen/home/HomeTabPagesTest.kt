package dev.frost819.newbv.app.ui.screen.home

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.frost819.newbv.data.datastore.HomeTopNavItem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class HomeTabPagesTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun switchingBackReusesTheGridAndOnlyTheVisiblePageTakesFocus() {
        val home = HomeTopNavItem.Recommend
        val popular = HomeTopNavItem.Popular
        val dynamics = HomeTopNavItem.Dynamics
        val selected = mutableStateOf(home)
        val previous = mutableStateOf(home)
        val mounted = mutableSetOf<HomeTopNavItem>()
        val created = mutableListOf<HomeTopNavItem>()
        composeRule.setContent {
            Column {
                Box(Modifier.size(48.dp).testTag("top").focusable())
                HomeTabPages(selected.value, previous.value) { page, _ ->
                    DisposableEffect(page) {
                        created.add(page)
                        mounted.add(page)
                        onDispose { mounted.remove(page) }
                    }
                    Box(Modifier.size(48.dp).testTag(page.name).focusable())
                }
            }
        }

        val top = composeRule.onNodeWithTag("top")
        composeRule.onNodeWithTag(home.name).assertIsDisplayed()
        for (next in listOf(popular, home, dynamics)) {
            top.requestFocus()
            composeRule.runOnIdle {
                previous.value = selected.value
                selected.value = next
            }
            composeRule.onNodeWithTag(previous.value.name).assertIsNotDisplayed()
            top.performKeyInput { pressKey(Key.DirectionDown) }
            composeRule.onNodeWithTag(next.name).assertIsDisplayed().assertIsFocused()
        }
        composeRule.runOnIdle {
            assertEquals(listOf(home, popular, dynamics), created)
            assertEquals(setOf(home, dynamics), mounted)
        }
    }
}
