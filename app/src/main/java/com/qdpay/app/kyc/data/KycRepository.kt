package com.qdpay.app.kyc.data

import com.qdpay.app.network.KycApi
import com.qdpay.app.network.unwrap
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KycRepository @Inject constructor(
    private val kycApi: KycApi
) {
    suspend fun upload(frontCard: File, backCard: File, faceImg: File): KycUploadResponse {
        return kycApi.upload(
            frontCard = filePart("front_card", frontCard),
            backCard = filePart("back_card", backCard),
            faceImg = filePart("face_img", faceImg)
        ).unwrap()
    }

    suspend fun status(): KycStatusResponse = kycApi.status().unwrap()

    private fun filePart(fieldName: String, file: File): MultipartBody.Part {
        val body = file.asRequestBody("image/jpeg".toMediaType())
        return MultipartBody.Part.createFormData(fieldName, file.name, body)
    }
}
