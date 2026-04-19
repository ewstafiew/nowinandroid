package com.google.samples.apps.nowinandroid.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.ComposeTestRule
import com.google.samples.apps.nowinandroid.feature.interests.impl.LIST_PANE_TEST_TAG

private fun ComposeTestRule.hasNodeWithTag(tag: String): Boolean =
    onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

open class KaspressoBaseScreen(protected val rule: ComposeTestRule) {

    protected val mainScaffold = rule.onNodeWithTag("MainScaffold")
    protected val topAppBar = rule.onNodeWithTag("TopAppBar")
    protected val forYouNavItem = rule.onNodeWithTag("NiaNavItem_ForYouNavKey")
    protected val bookmarksNavItem = rule.onNodeWithTag("NiaNavItem_BookmarksNavKey")
    protected val interestsNavItem = rule.onNodeWithTag("NiaNavItem_InterestsNavKey")

    fun clickForYouTab() {
        forYouNavItem.performClick()
    }

    fun clickBookmarksTab() {
        bookmarksNavItem.performClick()
    }

    fun clickInterestsTab() {
        interestsNavItem.performClick()
    }

    fun assertNavigationIsVisible() {
        forYouNavItem.assertIsDisplayed()
        bookmarksNavItem.assertIsDisplayed()
        interestsNavItem.assertIsDisplayed()
    }

    fun assertTopAppBarIsVisible() {
        topAppBar.assertIsDisplayed()
    }
}

/**
 * Главный экран приложения с навигацией
 */
class KaspressoMainScreen(rule: ComposeTestRule) : KaspressoBaseScreen(rule) {

    fun assertMainScreenDisplayed() {
        mainScaffold.assertIsDisplayed()
    }
}

/**
 * Экран "Bookmarks" (Закладки)
 */
class KaspressoBookmarksScreen(rule: ComposeTestRule) : KaspressoBaseScreen(rule) {

    private val bookmarkList = rule.onNodeWithTag("bookmarks:feed")
    private val emptyState = rule.onNodeWithTag("bookmarks:empty")
    private val loadingState = rule.onNodeWithTag("bookmarks:loading")

    fun assertBookmarksScreenDisplayed() {
        rule.waitUntil(5_000) {
            rule.hasNodeWithTag("bookmarks:feed") ||
                rule.hasNodeWithTag("bookmarks:empty") ||
                rule.hasNodeWithTag("bookmarks:loading")
        }

        when {
            rule.hasNodeWithTag("bookmarks:feed") -> bookmarkList.assertIsDisplayed()
            rule.hasNodeWithTag("bookmarks:empty") -> emptyState.assertIsDisplayed()
            else -> loadingState.assertIsDisplayed()
        }
    }
}

/**
 * Экран "Interests" (Интересы/Темы)
 */
class KaspressoInterestsScreen(rule: ComposeTestRule) : KaspressoBaseScreen(rule) {

    private val topicsGrid = rule.onNodeWithTag(LIST_PANE_TEST_TAG)
    private val followButton = rule.onNodeWithTag("FollowButton")

    fun assertInterestsScreenDisplayed() {
        rule.waitUntil(5_000) {
            rule.hasNodeWithTag(LIST_PANE_TEST_TAG)
        }
        topicsGrid.assertIsDisplayed()
    }

    fun assertTopicsGridVisible() {
        topicsGrid.assertIsDisplayed()
    }

    fun followTopic(topicName: String) {
        rule.onNodeWithTag("TopicItem_$topicName").performClick()
    }

    fun unfollowTopic(topicName: String) {
        rule.onNodeWithTag("TopicItem_$topicName").performClick()
    }
}

