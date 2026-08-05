package com.qdpay.app.network

import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ErrorMappingTest {

    @Test
    fun `ApiException delegates to friendlyMessage`() {
        val error: Throwable = ApiException("INVALID_PIN", "wrong pin")
        assertThat(error.toUserFacingMessage()).isEqualTo("Sai mã PIN.")
    }

    @Test
    fun `IOException maps to a connectivity message`() {
        val error: Throwable = IOException("no network")
        assertThat(error.toUserFacingMessage()).isEqualTo("Không có kết nối mạng. Vui lòng kiểm tra Internet và thử lại.")
    }

    @Test
    fun `HttpException maps to a server error message`() {
        val response = Response.error<Any>(500, "".toResponseBody("application/json".toMediaType()))
        val error: Throwable = HttpException(response)
        assertThat(error.toUserFacingMessage()).isEqualTo("Máy chủ đang gặp sự cố. Vui lòng thử lại sau.")
    }

    @Test
    fun `SerializationException maps to a data error message`() {
        val error: Throwable = SerializationException("malformed body")
        assertThat(error.toUserFacingMessage()).isEqualTo("Đã có lỗi xảy ra khi xử lý dữ liệu. Vui lòng thử lại.")
    }

    @Test
    fun `unknown exceptions map to a generic message`() {
        val error: Throwable = RuntimeException("boom")
        assertThat(error.toUserFacingMessage()).isEqualTo("Đã có lỗi không xác định. Vui lòng thử lại.")
    }
}
