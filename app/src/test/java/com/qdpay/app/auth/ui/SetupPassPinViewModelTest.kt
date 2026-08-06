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

    private fun viewModel() = SetupPassPinViewModel(
        authRepository,
        SavedStateHandle(mapOf("preAuthToken" to "pre-auth-token", "password" to "longenough1"))
    )

    @Test
    fun `submit with mismatched pins sets validation error`() = runTest {
        val vm = viewModel()
        vm.onPinChanged("123456")
        vm.onConfirmPinChanged("654321")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("Mã PIN xác nhận không trùng khớp")
        verifyNoInteractions(authRepository)
    }

    @Test
    fun `submit with valid input calls repository with the preAuthToken and password from SavedStateHandle`() = runTest {
        val vm = viewModel()
        vm.onPinChanged("123456")
        vm.onConfirmPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        verify(authRepository).setupPassPin(
            "pre-auth-token", "longenough1", "123456", null, null, null, null, null
        )
        assertThat(vm.uiState.value.isDone).isTrue()
    }

    @Test
    fun `submit carries fullName, email, referralCode and dateOfBirth from SavedStateHandle`() = runTest {
        val vm = SetupPassPinViewModel(
            authRepository,
            SavedStateHandle(
                mapOf(
                    "preAuthToken" to "pre-auth-token",
                    "password" to "longenough1",
                    "fullName" to "Nguyen Van A",
                    "email" to "a@example.com",
                    "referralCode" to "QD123",
                    "dateOfBirth" to "2003-10-27"
                )
            )
        )
        vm.onPinChanged("123456")
        vm.onConfirmPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        verify(authRepository).setupPassPin(
            "pre-auth-token", "longenough1", "123456", "Nguyen Van A", "a@example.com", null, "QD123", "2003-10-27"
        )
    }
}
