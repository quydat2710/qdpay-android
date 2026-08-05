package com.qdpay.app.auth.ui

import com.qdpay.app.auth.data.AuthRepository
import com.qdpay.app.network.ApiException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val authRepository: AuthRepository = mock()
    private val dispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `submit with blank fields sets validation error without calling repository`() = runTest {
        val viewModel = LoginViewModel(authRepository)

        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(viewModel.uiState.value.error).isEqualTo("Enter your phone number and password")
        verifyNoInteractions(authRepository)
    }

    @Test
    fun `submit success marks the session logged in`() = runTest {
        val viewModel = LoginViewModel(authRepository)
        viewModel.onPhoneNumberChanged("0987654321")
        viewModel.onPasswordChanged("Password123")

        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(viewModel.uiState.value.isLoggedIn).isTrue()
        assertThat(viewModel.uiState.value.error).isNull()
    }

    @Test
    fun `submit maps a known ApiException code to a friendly message`() = runTest {
        whenever(authRepository.login("0987654321", "wrong")).thenThrow(ApiException("INVALID_CREDENTIALS", "bad creds"))
        val viewModel = LoginViewModel(authRepository)
        viewModel.onPhoneNumberChanged("0987654321")
        viewModel.onPasswordChanged("wrong")

        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(viewModel.uiState.value.error).isEqualTo("Incorrect phone number or password.")
        assertThat(viewModel.uiState.value.isLoggedIn).isFalse()
    }
}
