package com.qdpay.app.network

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/** Maps known backend error codes to user-facing copy; falls back to the server's own message. */
fun ApiException.friendlyMessage(): String = when (code) {
    "PHONE_ALREADY_REGISTERED" -> "Số điện thoại này đã được đăng ký."
    "OTP_NOT_FOUND" -> "Không có mã OTP nào đang chờ cho số điện thoại này. Vui lòng yêu cầu mã mới."
    "OTP_EXPIRED" -> "Mã OTP đã hết hạn. Vui lòng yêu cầu mã mới."
    "OTP_INVALID" -> "Mã OTP không đúng. Vui lòng thử lại."
    "OTP_LOCKED" -> "Bạn đã nhập sai quá nhiều lần. Vui lòng yêu cầu mã mới."
    "INVALID_CREDENTIALS" -> "Số điện thoại hoặc mật khẩu không đúng."
    "ACCOUNT_NOT_ACTIVE" -> "Tài khoản này chưa được kích hoạt."
    "INVALID_TOKEN", "INVALID_TOKEN_TYPE" -> "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại."
    "USER_NOT_FOUND", "RECEIVER_NOT_FOUND" -> "Không tìm thấy người nhận."
    "SELF_TRANSFER_NOT_ALLOWED" -> "Bạn không thể chuyển tiền cho chính mình."
    "INVALID_PIN" -> "Sai mã PIN."
    "INSUFFICIENT_BALANCE" -> "Số dư không đủ."
    "WALLET_NOT_ACTIVE" -> "Ví này hiện không hoạt động."
    "CURRENCY_MISMATCH" -> "Đơn vị tiền tệ không khớp."
    "DAILY_OUTBOUND_LIMIT_EXCEEDED" -> "Đã đạt hạn mức chuyển/rút tiền trong ngày."
    "DAILY_DEPOSIT_LIMIT_EXCEEDED" -> "Đã đạt hạn mức nạp tiền trong ngày cho tài khoản chưa xác thực."
    "KYC_VERIFICATION_REQUIRED" -> "Vui lòng xác thực danh tính để sử dụng tính năng này."
    "VALIDATION_ERROR" -> message
    else -> message
}

/** Categorizes any thrown error into user-facing Vietnamese copy, distinguishing connectivity/server/data issues instead of one generic message. */
fun Throwable.toUserFacingMessage(): String = when (this) {
    is ApiException -> friendlyMessage()
    is IOException -> "Không có kết nối mạng. Vui lòng kiểm tra Internet và thử lại."
    is HttpException -> "Máy chủ đang gặp sự cố. Vui lòng thử lại sau."
    is SerializationException -> "Đã có lỗi xảy ra khi xử lý dữ liệu. Vui lòng thử lại."
    else -> "Đã có lỗi không xác định. Vui lòng thử lại."
}
