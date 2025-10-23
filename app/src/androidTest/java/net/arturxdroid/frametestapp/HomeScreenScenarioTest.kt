package net.arturxdroid.frametestapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import net.arturxdroid.frametestapp.data.FavoritesDataSource
import net.arturxdroid.frametestapp.data.LocalDataSource
import net.arturxdroid.frametestapp.data.MediaRepository
import net.arturxdroid.frametestapp.ui.screens.HomeScreen
import net.arturxdroid.frametestapp.ui.theme.FrameTestAppTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.test.KoinTest

@RunWith(AndroidJUnit4::class)
class HomeScreenScenarioTest : KoinTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var repository: MediaRepository
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setUp() {
        stopKoin()
        
        startKoin {
            androidContext(context)
            modules(
                module {
                    single { FavoritesDataSource(context) }
                    single { LocalDataSource() }
                    single { MediaRepository(get(), get()) }
                }
            )
        }
        
        repository = MediaRepository(FavoritesDataSource(context), LocalDataSource())
    }

    @Test
    fun homeScreen_displaysCorrectTitle() {
        composeTestRule.setContent {
            FrameTestAppTheme {
                HomeScreen()
            }
        }

        composeTestRule
            .onNodeWithText(context.getString(R.string.media_library))
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_displaysCatalogButton() {
        composeTestRule.setContent {
            FrameTestAppTheme {
                HomeScreen()
            }
        }

        composeTestRule
            .onNodeWithText(context.getString(R.string.catalog))
            .assertIsDisplayed()
            .assertHasClickAction()
    }

    @Test
    fun homeScreen_displaysMediaCards() {
        composeTestRule.setContent {
            FrameTestAppTheme {
                HomeScreen()
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("media_list_0")
            .assertExists()
        
        composeTestRule
            .onAllNodesWithTag("media_card_1")
            .assertCountEquals(1)
    }

    @Test
    fun homeScreen_catalogButtonNavigation() {
        var catalogClicked = false
        
        composeTestRule.setContent {
            FrameTestAppTheme {
                HomeScreen(
                    onNavigateToCatalog = { catalogClicked = true }
                )
            }
        }

        composeTestRule
            .onNodeWithText(context.getString(R.string.catalog))
            .performClick()

        assert(catalogClicked) { "Catalog navigation was not triggered" }
    }

    @Test
    fun homeScreen_scrollableLists() {
        composeTestRule.setContent {
            FrameTestAppTheme {
                HomeScreen()
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("media_list_0")
            .assertExists()
    }

    @Test
    fun homeScreen_uiElementsLayout() {
        composeTestRule.setContent {
            FrameTestAppTheme {
                HomeScreen()
            }
        }

        composeTestRule
            .onNodeWithText(context.getString(R.string.media_library))
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText(context.getString(R.string.subtitle))
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText(repository.getListTitles().first())
            .assertIsDisplayed()
    }
}
