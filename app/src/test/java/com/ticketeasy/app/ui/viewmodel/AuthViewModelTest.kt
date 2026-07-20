package com.ticketeasy.app.ui.viewmodel

import com.ticketeasy.app.data.model.User
import com.ticketeasy.app.data.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: AuthRepository
    private lateinit var viewModel: AuthViewModel

    private val testUser = User(
        id = 1L,
        fullName = "Juan Dela Cruz",
        age = 25,
        email = "juan@example.com",
        mobileNumber = "09171234567",
        createdAt = "2026-07-20"
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock(AuthRepository::class.java)
        `when`(repository.isDarkMode()).thenReturn(false)
        viewModel = AuthViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `saveProfile success updates user and exits editing`() = runTest {
        `when`(repository.getActiveUser()).thenReturn(testUser)
        viewModel.loadProfile()
        testDispatcher.scheduler.advanceUntilIdle()
        
        viewModel.startEditing()
        viewModel.onEditNameChange("Juan D. Cruz")
        
        val updatedUser = testUser.copy(fullName = "Juan D. Cruz")
        `when`(repository.updateProfile(eq(1L), anyString(), anyInt(), anyString(), anyString()))
            .thenReturn(Result.success(updatedUser))

        viewModel.saveProfile()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.profileState.value
        assertEquals(updatedUser, state.user)
        assertFalse(state.isEditing)
        assertNull(state.error)
    }

    @Test
    fun `toggleDarkMode updates repository and state`() {
        viewModel.toggleDarkMode(true)
        verify(repository).setDarkMode(true)
        assertTrue(viewModel.isDarkMode.value)
    }

    @Test
    fun `logout clears state and repository session`() {
        viewModel.logout()
        verify(repository).logout()
        assertFalse(viewModel.sessionState.value.isLoggedIn)
        assertNull(viewModel.profileState.value.user)
    }
}
