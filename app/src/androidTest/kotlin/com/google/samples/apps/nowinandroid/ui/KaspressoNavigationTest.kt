package com.google.samples.apps.nowinandroid.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import com.google.samples.apps.nowinandroid.MainActivity
import com.google.samples.apps.nowinandroid.core.rules.GrantPostNotificationsPermissionRule
import com.google.samples.apps.nowinandroid.ui.screens.KaspressoMainScreen
import com.google.samples.apps.nowinandroid.ui.screens.KaspressoBookmarksScreen
import com.google.samples.apps.nowinandroid.ui.screens.KaspressoInterestsScreen
import com.kaspersky.components.alluresupport.withAllureSupport
import com.kaspersky.kaspresso.kaspresso.Kaspresso
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.qameta.allure.android.runners.AllureAndroidJUnit4
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.google.samples.apps.nowinandroid.feature.settings.impl.R as SettingsR

@RunWith(AllureAndroidJUnit4::class)
@HiltAndroidTest
class KaspressoNavigationTest : TestCase(
    kaspressoBuilder = Kaspresso.Builder.withAllureSupport(),
) {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val postNotificationsPermission = GrantPostNotificationsPermissionRule()

    @get:Rule(order = 2)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private val settings by composeTestRule.stringResource(SettingsR.string.feature_settings_impl_top_app_bar_action_icon_description)
    private val brand by composeTestRule.stringResource(SettingsR.string.feature_settings_impl_brand_android)
    private val ok by composeTestRule.stringResource(SettingsR.string.feature_settings_impl_dismiss_dialog_button_text)

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    /**
     * Тест 1: Проверка отображения основного экрана при запуске
     *
     * Шаги:
     * 1. Приложение запускается
     * 2. Проверяем что отображается основной экран
     */
    @Test
    fun testMainScreenDisplayed() = run {
        val mainScreen = KaspressoMainScreen(composeTestRule)

        step("Проверяем что основной экран отображен") {
            mainScreen.assertMainScreenDisplayed()
        }

        step("Проверяем что навигация видна") {
            mainScreen.assertNavigationIsVisible()
        }

        step("Проверяем что TopAppBar видна") {
            mainScreen.assertTopAppBarIsVisible()
        }
    }

    /**
     * Тест 2: Навигация между вкладками
     *
     * Шаги:
     * 1. Стартуем приложение
     * 2. Кликаем на вкладку Bookmarks
     * 3. Проверяем что открылась вкладка Bookmarks
     * 4. Возвращаемся на For You
     */
    @Test
    fun testNavigationBetweenTabs() = run {
        val mainScreen = KaspressoMainScreen(composeTestRule)
        val bookmarksScreen = KaspressoBookmarksScreen(composeTestRule)

        step("Проверяем что мы на главном экране") {
            mainScreen.assertMainScreenDisplayed()
        }

        step("Кликаем на вкладку Bookmarks") {
            mainScreen.clickBookmarksTab()
        }

        step("Проверяем что экран Bookmarks открылся") {
            bookmarksScreen.assertBookmarksScreenDisplayed()
        }

        step("Возвращаемся на For You") {
            mainScreen.clickForYouTab()
        }

        step("Проверяем что мы вернулись на главный экран") {
            mainScreen.assertMainScreenDisplayed()
        }
    }

    /**
     * Тест 3: Взаимодействие с диалогом настроек
     *
     * Шаги:
     * 1. Открываем диалог настроек
     * 2. Проверяем что диалог отобразился
     * 3. Закрываем диалог
     */
    @Test
    fun testSettingsDialogInteraction() = run {
        val mainScreen = KaspressoMainScreen(composeTestRule)

        step("Проверяем что главный экран отображен") {
            mainScreen.assertMainScreenDisplayed()
        }

        step("Открываем меню настроек") {
            composeTestRule.onNodeWithContentDescription(settings).performClick()
        }

        step("Проверяем что диалог настроек отображается") {
            composeTestRule.onNodeWithText(brand).assertIsDisplayed()
        }

        step("Закрываем диалог настроек") {
            composeTestRule.onNodeWithText(ok).performClick()
        }

        step("Проверяем навигацию все еще видна") {
            mainScreen.assertNavigationIsVisible()
        }
    }

    /**
     * Тест 4: Навигация на экран интересов
     *
     * Шаги:
     * 1. Кликаем на вкладку Interests
     * 2. Проверяем что экран загрузился
     * 3. Проверяем наличие элементов на экране
     */
    @Test
    fun testInterestsScreenNavigation() = run {
        val mainScreen = KaspressoMainScreen(composeTestRule)
        val interestsScreen = KaspressoInterestsScreen(composeTestRule)

        step("Проверяем что мы на главном экране") {
            mainScreen.assertMainScreenDisplayed()
        }

        step("Кликаем на вкладку Interests") {
            mainScreen.clickInterestsTab()
        }

        step("Проверяем что экран Interests загрузился") {
            interestsScreen.assertInterestsScreenDisplayed()
        }

        step("Проверяем что грид с темами видна") {
            interestsScreen.assertTopicsGridVisible()
        }

        step("Возвращаемся на главный экран") {
            mainScreen.clickForYouTab()
        }

        step("Проверяем что вернулись") {
            mainScreen.assertMainScreenDisplayed()
        }
    }

    /**
     * Тест 5: Проверка видимости навигационной панели на всех экранах
     *
     * Шаги:
     * 1. На For You - панель видна
     * 2. На Bookmarks - панель видна
     * 3. На Interests - панель видна
     */
    @Test
    fun testNavigationBarVisibilityOnAllScreens() = run {
        val mainScreen = KaspressoMainScreen(composeTestRule)

        step("Проверяем видимость навбара на For You") {
            mainScreen.assertNavigationIsVisible()
            mainScreen.assertTopAppBarIsVisible()
        }

        step("Переходим на Bookmarks и проверяем видимость") {
            mainScreen.clickBookmarksTab()
            mainScreen.assertNavigationIsVisible()
            mainScreen.assertTopAppBarIsVisible()
        }

        step("Переходим на Interests и проверяем видимость") {
            mainScreen.clickInterestsTab()
            mainScreen.assertNavigationIsVisible()
            mainScreen.assertTopAppBarIsVisible()
        }

        step("Возвращаемся на For You") {
            mainScreen.clickForYouTab()
            mainScreen.assertNavigationIsVisible()
        }
    }
}
