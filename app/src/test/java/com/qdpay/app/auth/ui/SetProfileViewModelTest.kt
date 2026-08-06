package com.qdpay.app.auth.ui

import androidx.lifecycle.SavedStateHandle
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class SetProfileViewModelTest {

    private fun viewModel() = SetProfileViewModel(SavedStateHandle(mapOf("preAuthToken" to "pre-auth-token")))

    private fun validState(vm: SetProfileViewModel) {
        vm.onFullNameChanged("Nguyen Van A")
        vm.onPasswordChanged("longenough1")
        vm.onConfirmPasswordChanged("longenough1")
    }

    @Test
    fun `submit with blank full name sets validation error`() {
        val vm = viewModel()
        vm.onPasswordChanged("longenough1")
        vm.onConfirmPasswordChanged("longenough1")

        vm.submit()

        assertThat(vm.uiState.value.error).isEqualTo("Vui lòng nhập Họ và tên đầy đủ")
        assertThat(vm.uiState.value.validated).isFalse()
    }

    @Test
    fun `submit with short password sets validation error`() {
        val vm = viewModel()
        vm.onFullNameChanged("Nguyen Van A")
        vm.onPasswordChanged("short")
        vm.onConfirmPasswordChanged("short")

        vm.submit()

        assertThat(vm.uiState.value.error).isEqualTo("Mật khẩu phải có ít nhất 6 ký tự")
        assertThat(vm.uiState.value.validated).isFalse()
    }

    @Test
    fun `submit with mismatched passwords sets validation error`() {
        val vm = viewModel()
        vm.onFullNameChanged("Nguyen Van A")
        vm.onPasswordChanged("longenough1")
        vm.onConfirmPasswordChanged("different1")

        vm.submit()

        assertThat(vm.uiState.value.error).isEqualTo("Mật khẩu xác nhận không trùng khớp")
        assertThat(vm.uiState.value.validated).isFalse()
    }

    @Test
    fun `submit with valid required fields marks state validated and carries optional fields`() {
        val vm = viewModel()
        validState(vm)
        vm.onEmailChanged("a@example.com")
        vm.onReferralCodeChanged("QD123")
        vm.onDateOfBirthChanged("2003-10-27")

        vm.submit()

        assertThat(vm.uiState.value.error).isNull()
        assertThat(vm.uiState.value.validated).isTrue()
        assertThat(vm.preAuthToken).isEqualTo("pre-auth-token")
        assertThat(vm.uiState.value.email).isEqualTo("a@example.com")
        assertThat(vm.uiState.value.referralCode).isEqualTo("QD123")
        assertThat(vm.uiState.value.dateOfBirth).isEqualTo("2003-10-27")
    }
}
