package com.qdpay.app.wallet.ui

import com.qdpay.app.network.ApiException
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

    @Test
    fun `submit with invalid receiver phone number sets validation error without calling repository`() = runTest {
        val vm = TransferViewModel(walletRepository)
        vm.onReceiverPhoneNumberChanged("123")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("Enter a valid receiver phone number")
        verifyNoInteractions(walletRepository)
    }

    @Test
    fun `submit with non-positive amount sets validation error without calling repository`() = runTest {
        val vm = TransferViewModel(walletRepository)
        vm.onReceiverPhoneNumberChanged("0912345678")
        vm.onAmountChanged("0")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("Enter a valid amount")
        verifyNoInteractions(walletRepository)
    }

    @Test
    fun `submit with short pin sets validation error without calling repository`() = runTest {
        val vm = TransferViewModel(walletRepository)
        vm.onReceiverPhoneNumberChanged("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("Enter your 6-digit PIN")
        verifyNoInteractions(walletRepository)
    }

    @Test
    fun `submit with valid input marks the transfer done`() = runTest {
        val vm = TransferViewModel(walletRepository)
        vm.onReceiverPhoneNumberChanged("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.isDone).isTrue()
        assertThat(vm.uiState.value.error).isNull()
    }

    @Test
    fun `submit maps DAILY_OUTBOUND_LIMIT_EXCEEDED to a friendly message`() = runTest {
        whenever(walletRepository.transfer(any(), any(), any(), anyOrNull()))
            .thenThrow(ApiException("DAILY_OUTBOUND_LIMIT_EXCEEDED", "limit hit"))
        val vm = TransferViewModel(walletRepository)
        vm.onReceiverPhoneNumberChanged("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("Đã đạt hạn mức chuyển/rút tiền trong ngày.")
        assertThat(vm.uiState.value.isDone).isFalse()
    }

    @Test
    fun `submit maps IOException to a connectivity-specific message`() = runTest {
        whenever(walletRepository.transfer(any(), any(), any(), anyOrNull()))
            .thenThrow(java.io.IOException())
        val vm = TransferViewModel(walletRepository)
        vm.onReceiverPhoneNumberChanged("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.error).isEqualTo("Không có kết nối mạng. Vui lòng kiểm tra Internet và thử lại.")
        assertThat(vm.uiState.value.isDone).isFalse()
    }
}
