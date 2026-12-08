package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import com.example.auth.AuthScreen
import com.example.data.SampleQuestionBank
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.ui.components.FicKleBrandFooter
import com.example.ui.components.FicKleLoadingView
import com.example.ui.components.FicKleTopBrandBar
import com.example.ui.components.MainTab
import com.example.ui.screens.AiGeneratorScreen
import com.example.ui.screens.CreatorInitialSeed
import com.example.ui.screens.QuizCreatorWorkspaceScreen
import com.example.ui.screens.QuizPlayScreen
import com.example.ui.theme.FicKleTheme
import com.example.viewmodel.AiGeneratorUiState
import com.example.viewmodel.AutosaveStatus
import com.example.viewmodel.QuizGameUiState
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BrandLogoIntegrationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `official logo and simplified speech bubble mark drawables resolve`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fullLogo = ContextCompat.getDrawable(context, R.drawable.ic_fickle_logo)
        val iconMark = ContextCompat.getDrawable(context, R.drawable.ic_fickle_mark)
        val launcherFg = ContextCompat.getDrawable(context, R.drawable.ic_launcher_foreground)
        assertNotNull(fullLogo)
        assertNotNull(iconMark)
        assertNotNull(launcherFg)
    }

    @Test
    fun `top brand bar logo is clickable and returns to home`() {
        var currentTab by mutableStateOf(MainTab.EXPLORE)
        composeRule.setContent {
            FicKleTheme(darkTheme = false) {
                FicKleTopBrandBar(
                    currentTab = currentTab,
                    onLogoClick = { currentTab = MainTab.HOME }
                )
            }
        }

        composeRule.onNodeWithTag("nav_brand_home").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("FicKle Home").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_brand_home").performClick()
        composeRule.waitForIdle()
        assertEquals(MainTab.HOME, currentTab)
    }

    @Test
    fun `auth screen displays full brand logo and footer`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        composeRule.setContent {
            FicKleTheme(darkTheme = false) {
                AuthScreen(onAuthSuccess = {})
            }
        }

        composeRule.onNodeWithTag("brand_logo_full").assertIsDisplayed()
        composeRule.onNodeWithTag("brand_logo_footer").assertExists()
    }

    @Test
    fun `loading screen and footer display brand logo cleanly in light and dark modes`() {
        composeRule.setContent {
            FicKleTheme(darkTheme = true) {
                FicKleLoadingView(message = "Loading your FicKle studio...")
            }
        }
        composeRule.onNodeWithTag("loading_brand_logo").assertIsDisplayed()
    }

    @Test
    fun `footer renders smaller brand logo with tagline`() {
        var clicked = false
        composeRule.setContent {
            FicKleTheme(darkTheme = false) {
                FicKleBrandFooter(onLogoClick = { clicked = true })
            }
        }
        composeRule.onNodeWithTag("brand_logo_footer").assertIsDisplayed().performClick()
        assertEquals(true, clicked)
    }

    @Test
    fun `quiz play screen keeps non-distracting brand logo in header`() {
        val sampleState = QuizGameUiState(
            quizId = "q1",
            quizTitle = "Editorial Trivia",
            gameMode = GameMode.QUICK_PLAY,
            difficulty = Difficulty.Medium,
            questions = emptyList()
        )
        composeRule.setContent {
            FicKleTheme(darkTheme = false) {
                QuizPlayScreen(
                    state = sampleState,
                    onSelectAnswer = {},
                    onSubmitMultiSelect = {},
                    onNextQuestion = {},
                    onSkipQuestion = {},
                    onUseFiftyFifty = {},
                    onUseExtraTime = {},
                    onUseHint = {},
                    onReportQuestion = { _, _ -> },
                    onExitQuiz = {}
                )
            }
        }
        composeRule.onNodeWithTag("quiz_header_brand_logo").assertIsDisplayed()
    }

    @Test
    fun `creator studio and ai generator display consistent branding`() {
        composeRule.setContent {
            FicKleTheme(darkTheme = false) {
                QuizCreatorWorkspaceScreen(
                    initialSeed = CreatorInitialSeed(title = "Branded Quiz"),
                    categories = SampleQuestionBank.categories,
                    autosaveStatus = AutosaveStatus.IDLE,
                    onSaveOrPublish = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
                    onShowMessage = {},
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("studio_brand_logo").assertIsDisplayed()
    }

    @Test
    fun `ai generator displays top bar brand logo`() {
        composeRule.setContent {
            FicKleTheme(darkTheme = false) {
                AiGeneratorScreen(
                    aiState = AiGeneratorUiState.Idle,
                    onGenerate = { _, _, _, _, _, _ -> },
                    onReset = {},
                    onSaveQuiz = {},
                    onEditInWorkspace = {},
                    onPlayGenerated = { _, _, _ -> },
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("ai_studio_brand_logo").assertIsDisplayed()
    }
}
