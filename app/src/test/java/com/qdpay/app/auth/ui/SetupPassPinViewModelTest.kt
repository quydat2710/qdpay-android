package com.qdpay.app.auth.ui

import androidx.lifecycle.SavedStateHandle
import com.qdpay.app.auth.data.AuthRepository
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
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions

@OptIn(ExperimentalCoroutinesApi::class)
class SetupPassPinViewModelTest {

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

    private fun viewModel() = SetupPassPinViewModel(authRepository, SavedStateHandle(mapOf("preAuthToken" to "pre-auth-token")))

    @Test
    fun `submit with short password sets validation error without calling repository`() = runTest {
        val vm = viewModel()
        vm.onPasswordChanged("short")
        vm.onConfirmPasswordChanged("short")
        vm.onPinChanged("123456")
        vm.onConfirmPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("Password must be at least 8 characters")
        verifyNoInteractions(authRepository)
    }

    @Test
    fun `submit with mismatched pins sets validation error`() = runTest {
        val vm = viewModel()
        vm.onPasswordChanged("longenough1")
        vm.onConfirmPasswordChanged("longenough1")
        vm.onPinChanged("123456")
        vm.onConfirmPinChanged("654321")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("PINs don't match")
        verifyNoInteractions(authRepository)
    }

    @Test
    fun `submit with valid input calls repository with the preAuthToken from SavedStateHandle`() = runTest {
        val vm = viewModel()
        vm.onPasswordChanged("longenough1")
        vm.onConfirmPasswordChanged("longenough1")
        vm.onPinChanged("123456")
        vm.onConfirmPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        verify(authRepository).setupPassPin("pre-auth-token", "longenough1", "123456")
        assertThat(vm.uiState.value.isDone).isTrue()
    }
}
