package com.google.samples.apps.nowinandroid.ui.screens

import io.github.kakaocup.kakao.screen.Screen
import io.github.kakaocup.kakao.text.KButton
import io.github.kakaocup.kakao.common.views.KView

object MainScreen : Screen<MainScreen>() {
    val mainScaffold = KView { withTag("MainScaffold") }
    val topAppBar = KView { withTag("TopAppBar") }
    val snackbarHost = KView { withTag("SnackbarHost") }

    // Navigation items
    val forYouNavItem = KView { withTag("NiaNavItem_ForYouNavKey") }
    val bookmarksNavItem = KView { withTag("NiaNavItem_BookmarksNavKey") }
    val interestsNavItem = KView { withTag("NiaNavItem_InterestsNavKey") }
}

/**
 * For You screen
 */
object ForYouScreen : Screen<ForYouScreen>() {
    val screenContent = KView { withTag("forYou:feed") }
}

/**
 * Bookmarks screen
 */
object BookmarksScreen : Screen<BookmarksScreen>() {
    val screenContent = KView { withTag("bookmarks:screen") }
}

/**
 * Interests screen (Topics)
 */
object InterestsScreen : Screen<InterestsScreen>() {
    val screenContent = KView { withTag("interests:") }
}

/**
 * Settings dialog
 */
object SettingsDialog : Screen<SettingsDialog>() {
    val dismissButton = KButton { withText("OK") }
}

