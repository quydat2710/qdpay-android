package com.qdpay.app.wallet.ui

import androidx.lifecycle.SavedStateHandle
import com.qdpay.app.network.ApiException
import com.qdpay.app.wallet.data.SavedRecipientResponse
import com.qdpay.app.wallet.data.WalletLookupResponse
import com.qdpay.app.wallet.data.WalletRepository
import com.qdpay.app.wallet.data.WalletTransactionResponse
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

    private fun fakeTransaction(description: String? = "Nguyen Van Test") = WalletTransactionResponse(
        id = "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
        type = "TRANSFER",
        status = "COMPLETED",
        amount = 100000.0,
        currency = "VND",
        description = description,
        createdAt = "2026-08-06T07:56:00Z",
        direction = "SENT",
        balanceAfter = 900000.0
    )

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
        verify(walletRepository, never()).transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull())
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
    fun `submit with valid phone identifier stores a successful result`() = runTest {
        stubSuccessfulLookup()
        whenever(walletRepository.transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull()))
            .thenReturn(fakeTransaction())
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        val result = vm.uiState.value.result
        assertThat(result).isInstanceOf(TransferOutcome.Success::class.java)
        assertThat((result as TransferOutcome.Success).transaction).isEqualTo(fakeTransaction())
        assertThat(vm.uiState.value.error).isNull()
        verify(walletRepository).transfer(
            receiverPhoneNumber = "0912345678",
            receiverAccountNumber = null,
            amount = 100000.0,
            pin = "123456",
            description = "Nguyen Van Test"
        )
    }

    @Test
    fun `submit with valid account number identifier stores a successful result`() = runTest {
        stubSuccessfulLookup()
        whenever(walletRepository.transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull()))
            .thenReturn(fakeTransaction())
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("1234567890")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.result).isInstanceOf(TransferOutcome.Success::class.java)
        verify(walletRepository).transfer(
            receiverPhoneNumber = null,
            receiverAccountNumber = "1234567890",
            amount = 100000.0,
            pin = "123456",
            description = "Nguyen Van Test"
        )
    }

    @Test
    fun `submit maps DAILY_OUTBOUND_LIMIT_EXCEEDED to a friendly failure result`() = runTest {
        stubSuccessfulLookup()
        whenever(walletRepository.transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull()))
            .thenThrow(ApiException("DAILY_OUTBOUND_LIMIT_EXCEEDED", "limit hit"))
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        val result = vm.uiState.value.result
        assertThat(result).isInstanceOf(TransferOutcome.Failure::class.java)
        assertThat((result as TransferOutcome.Failure).message).isEqualTo("Đã đạt hạn mức chuyển/rút tiền trong ngày.")
    }

    @Test
    fun `submit maps IOException to a connectivity-specific failure result`() = runTest {
        stubSuccessfulLookup()
        whenever(walletRepository.transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull()))
            .thenAnswer { throw java.io.IOException() }
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        val result = vm.uiState.value.result
        assertThat(result).isInstanceOf(TransferOutcome.Failure::class.java)
        assertThat((result as TransferOutcome.Failure).message).isEqualTo("Không có kết nối mạng. Vui lòng kiểm tra Internet và thử lại.")
    }

    @Test
    fun `description defaults to resolved receiver name but stops once user edits it`() = runTest {
        stubSuccessfulLookup(name = "Nguyen Van A")
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        assertThat(vm.uiState.value.description).isEqualTo("Nguyen Van A")

        vm.onDescriptionChanged("Cam on nhe")
        whenever(walletRepository.lookup(anyOrNull(), anyOrNull()))
            .thenReturn(WalletLookupResponse(fullName = "Tran Thi B", phoneNumberMasked = "091****999"))
        vm.setReceiverAndResolve("0987654321")

        assertThat(vm.uiState.value.description).isEqualTo("Cam on nhe")
        assertThat(vm.uiState.value.resolvedReceiverName).isEqualTo("Tran Thi B")
    }

    @Test
    fun `retryAfterFailure clears pin and result but keeps amount and description`() = runTest {
        stubSuccessfulLookup()
        whenever(walletRepository.transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull()))
            .thenThrow(ApiException("INVALID_PIN", "wrong pin"))
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        vm.onAmountChanged("100000")
        vm.onDescriptionChanged("Tra no")
        vm.onPinChanged("123456")
        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()
        assertThat(vm.uiState.value.result).isInstanceOf(TransferOutcome.Failure::class.java)

        vm.retryAfterFailure()

        assertThat(vm.uiState.value.pin).isEmpty()
        assertThat(vm.uiState.value.result).isNull()
        assertThat(vm.uiState.value.amount).isEqualTo("100000")
        assertThat(vm.uiState.value.description).isEqualTo("Tra no")
    }

    @Test
    fun `submit calls saveRecipient when the save-recipient toggle is enabled`() = runTest {
        stubSuccessfulLookup(name = "Nguyen Van Test")
        whenever(walletRepository.transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull()))
            .thenReturn(fakeTransaction())
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")
        vm.onSaveRecipientToggled(true)

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        verify(walletRepository).saveRecipient(
            receiverPhoneNumber = "0912345678",
            receiverAccountNumber = null,
            nickname = "Nguyen Van Test"
        )
    }

    @Test
    fun `submit does not call saveRecipient when the toggle is off`() = runTest {
        stubSuccessfulLookup()
        whenever(walletRepository.transfer(anyOrNull(), anyOrNull(), any(), any(), anyOrNull()))
            .thenReturn(fakeTransaction())
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        vm.setReceiverAndResolve("0912345678")
        vm.onAmountChanged("100000")
        vm.onPinChanged("123456")

        vm.submit()
        dispatcher.scheduler.advanceUntilIdle()

        verify(walletRepository, never()).saveRecipient(anyOrNull(), anyOrNull(), any())
    }

    @Test
    fun `deleteSavedRecipient removes the entry from state on success`() = runTest {
        val saved = SavedRecipientResponse(
            id = "saved-1",
            nickname = "Ban than",
            fullName = "Nguyen Van B",
            phoneNumberMasked = "091****678",
            accountNumber = "1234567890"
        )
        whenever(walletRepository.savedRecipients()).thenReturn(listOf(saved))
        val vm = TransferViewModel(walletRepository, SavedStateHandle())
        dispatcher.scheduler.advanceUntilIdle()
        assertThat(vm.uiState.value.savedRecipients).containsExactly(saved)

        vm.deleteSavedRecipient("saved-1")
        dispatcher.scheduler.advanceUntilIdle()

        assertThat(vm.uiState.value.savedRecipients).isEmpty()
        verify(walletRepository).deleteSavedRecipient("saved-1")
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
