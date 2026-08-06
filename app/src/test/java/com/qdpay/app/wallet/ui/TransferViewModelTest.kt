package com.qdpay.app.wallet.ui

import androidx.lifecycle.SavedStateHandle
import com.qdpay.app.network.ApiException
import com.qdpay.app.wallet.data.WalletLookupResponse
import com.qdpay.app.wallet.data.WalletRepository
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
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class TransferViewModelTest {

    private val walletRepository: WalletRepository = mock()
    private val dispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun stubSuccessfulLookup(name: String = "Nguyen Van Test") {
        whenever(walletRepository.lookup(anyOrNull(), anyOrNull()))
            .thenReturn(WalletLookupResponse(fullName = name, phoneNumberMasked = "091****678"))
    }

    /** Sets a valid receiver identifier and lets its triggered lookup coroutine resolve. */
    private fun TransferViewModel.setReceiverAndResolve(identifier: String) {
        onReceiverIdentifierChanged(identifier)
        dispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun `submit with malformed receiver identifier sets validation error without calling repository`() = runTest {
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.onReceiverIdentifierChanged("123")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("Nhập số điện thoại hoặc số tài khoản người nhận hợp lệ")
        verifyNoInteractions(walletRepository)
    }

    @Test
    fun `submit before receiver lookup resolves sets validation error without calling transfer`() = runTest {
        whenever(walletRepository.lookup(anyOrNull(), anyOrNull())).thenThrow(RuntimeException("not found"))
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.receiverNotFound).isTrue()
        assertThat(vm.uiState.value.error).isEqualTo("Chưa xác định được người nhận")
        verify(walletRepository, never()).transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull())
    }

    @Test
    fun `submit with non-positive amount sets validation error without calling transfer`() = runTest {
        stubSuccessfulLookup()
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        vm.onAmountChanged("0")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("Nhập số tiền hợp lệ")
        verify(walletRepository, never()).transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull())
    }

    @Test
    fun `submit with short pin sets validation error without calling transfer`() = runTest {
        stubSuccessfulLookup()
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("Nhập đủ 6 số PIN")
        verify(walletRepository, never()).transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull())
    }

    @Test
    fun `submit with valid phone identifier marks the transfer done`() = runTest {
        stubSuccessfulLookup()
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.isDone).isTrue()
        assertThat(vm.uiState.value.error).isNull()
        verify(walletRepository).transfer(
            receiverPhoneNumber = "0912345678",
            receiverAccountNumber = null,
            amount = 100000.0,
            pin = "123456",
            description = null
        )
    }

    @Test
    fun `submit with valid account number identifier marks the transfer done`() = runTest {
        stubSuccessfulLookup()
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("1234567890")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.isDone).isTrue()
        verify(walletRepository).transfer(
            receiverPhoneNumber = null,
            receiverAccountNumber = "1234567890",
            amount = 100000.0,
            pin = "123456",
            description = null
        )
    }

    @Test
    fun `submit maps DAILY_OUTBOUND_LIMIT_EXCEEDED to a friendly message`() = runTest {
        stubSuccessfulLookup()
        whenever(walletRepository.transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull()))
            .thenThrow(ApiException("DAILY_OUTBOUND_LIMIT_EXCEEDED", "limit hit"))
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("Đã đạt hạn mức chuyển/rút tiền trong ngày.")
        assertThat(vm.uiState.value.isDone).isFalse()
    }

    @Test
    fun `submit maps IOException to a connectivity-specific message`() = runTest {
        stubSuccessfulLookup()
        whenever(walletRepository.transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull()))
            .thenAnswer { throw java.io.IOException() }
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("Không có kết nối mạng. Vui lòng kiểm tra Internet và thử lại.")
        assertThat(vm.uiState.value.isDone).isFalse()
    }

    @Test
    fun `receiverIdentifier is prefilled from the prefillPhoneNumber nav arg`() = runTest {
        val vm = TransferViewModel(walletRepository, SavedStateHandle(mapOf("prefillPhoneNumber" to "0912345678")))

        assertThat(vm.uiState.value.receiverIdentifier).isEqualTo("0912345678")
    }

    @Test
    fun `receiverIdentifier is prefilled from the prefillAccountNumber nav arg, taking priority over phone`() = runTest {
        val vm = TransferViewModel(
            walletRepository,
            SavedStateHandle(mapOf("prefillAccountNumber" to "1234567890", "prefillPhoneNumber" to "0912345678"))
        )

        assertThat(vm.uiState.value.receiverIdentifier).isEqualTo("1234567890")
    }
}
