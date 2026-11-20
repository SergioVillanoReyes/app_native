package com.example.nativeposts

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nativeposts.core.common.result.AppResult
import com.example.nativeposts.feature.posts.data.di.PostsDataModule
import com.example.nativeposts.feature.posts.domain.model.Post
import com.example.nativeposts.feature.posts.domain.repository.PostRepository
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@UninstallModules(PostsDataModule::class)
@RunWith(AndroidJUnit4::class)
class PostsNavigationTest {
    @get:Rule(order = 0) val hilt = HiltAndroidRule(this)
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    // Distinct authors make this test detect a lost or incorrectly decoded route ID.
    @BindValue @JvmField val repository: PostRepository = object : PostRepository {
        private val posts = listOf(Post(1, 7, "First publication", "First body"),
            Post(42, 19, "Second publication", "Second body"))
        override suspend fun getPosts() = AppResult.Success(posts)
        override suspend fun getPost(id: Int) = AppResult.Success(posts.first { it.id == id })
    }

    @Test fun opensRequestedDetailAndReturnsToList() {
        compose.onNodeWithText("Second publication").performClick()
        compose.onNodeWithText("Autor 19").assertIsDisplayed()
        compose.onNodeWithText("Second body").assertIsDisplayed()
        compose.onNodeWithText("Volver").performClick()
        compose.onNodeWithText("Publicaciones").assertIsDisplayed()
        compose.onNodeWithText("First publication").assertIsDisplayed()
    }

    @Test fun restoresDetailArgumentAfterActivityRecreation() {
        compose.onNodeWithText("Second publication").performClick()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Autor 19").assertIsDisplayed()
        compose.onNodeWithText("Second body").assertIsDisplayed()
    }
}
