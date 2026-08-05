package com.qdpay.app.user.data

import com.qdpay.app.network.UserApi
import com.qdpay.app.network.unwrap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userApi: UserApi
) {
    suspend fun me(): UserProfileResponse = userApi.me().unwrap()
}
