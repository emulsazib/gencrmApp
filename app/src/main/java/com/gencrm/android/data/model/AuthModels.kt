package com.gencrm.android.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
    @Json(name = "accountType") val accountType: String? = null
)

@JsonClass(generateAdapter = true)
data class LoginResponse(
    @Json(name = "token") val token: String,
    @Json(name = "user") val user: User
)

@JsonClass(generateAdapter = true)
data class User(
    @Json(name = "_id") val id: String?,
    @Json(name = "email") val email: String,
    @Json(name = "name") val name: String?,
    @Json(name = "avatar") val avatar: String? = null
)

