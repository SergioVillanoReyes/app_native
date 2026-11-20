package com.example.nativeposts.feature.posts.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nativeposts.core.common.error.AppError
import com.example.nativeposts.core.ui.theme.NativePostsTheme
import com.example.nativeposts.feature.posts.domain.model.Post
import com.example.nativeposts.feature.posts.presentation.detail.PostDetailScreen
import com.example.nativeposts.feature.posts.presentation.detail.PostDetailUiState
import com.example.nativeposts.feature.posts.presentation.list.PostsScreen
import com.example.nativeposts.feature.posts.presentation.list.PostsUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PostsScreenTest {
    @get:Rule val compose = createComposeRule()
    @Test fun clickingPostEmitsItsId() {
        var selectedId: Int? = null
        compose.setContent {
            NativePostsTheme {
                PostsScreen(PostsUiState.Content(listOf(Post(42, 1, "Example title", "Body"))), {}, { selectedId = it })
            }
        }
        compose.onNodeWithText("Example title").performClick()
        compose.runOnIdle { assertEquals(42, selectedId) }
    }
    @Test fun errorAllowsRetry() {
        var retried = false
        compose.setContent {
            NativePostsTheme { PostsScreen(PostsUiState.Error(AppError.Timeout), { retried = true }, {}) }
        }
        compose.onNodeWithText("Reintentar").performClick()
        compose.runOnIdle { assertTrue(retried) }
    }
    @Test fun emptyStateIsVisible() {
        compose.setContent { NativePostsTheme { PostsScreen(PostsUiState.Empty, {}, {}) } }
        compose.onNodeWithText("Todavía no hay publicaciones.").assertIsDisplayed()
    }
    @Test fun detailShowsBodyAndBackAction() {
        var wentBack = false
        compose.setContent {
            NativePostsTheme {
                PostDetailScreen(PostDetailUiState.Content(Post(42, 1, "Title", "Example body")), {}, { wentBack = true })
            }
        }
        compose.onNodeWithText("Example body").assertIsDisplayed()
        compose.onNodeWithText("Volver").performClick()
        compose.runOnIdle { assertTrue(wentBack) }
    }
}
