package com.gencrm.android.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Customer(
    @Json(name = "_id") val _id: String?,
    @Json(name = "cid") val cid: String?,
    @Json(name = "fname") val fname: String?,
    @Json(name = "lname") val lname: String?,
    @Json(name = "email") val email: String?,
    @Json(name = "phone") val phone: String?,
    @Json(name = "location") val location: String?,
    @Json(name = "extraEmails") val extraEmails: List<String>?,
    @Json(name = "logo") val logo: String?,
    @Json(name = "status") val status: String? = "active"
) {
    val fullName: String
        get() = "${fname ?: ""} ${lname ?: ""}".trim().ifEmpty { email ?: "Unknown" }
    
    val initials: String
        get() = when {
            !fname.isNullOrEmpty() && !lname.isNullOrEmpty() -> 
                "${fname!!.first()}${lname!!.first()}".uppercase()
            !fname.isNullOrEmpty() -> fname!!.first().uppercase()
            !email.isNullOrEmpty() -> email!!.first().uppercase()
            else -> "?"
        }
}

@JsonClass(generateAdapter = true)
data class CustomerListResponse(
    @Json(name = "customers") val customers: List<Customer>?,
    @Json(name = "total") val total: Int?,
    @Json(name = "page") val page: Int?,
    @Json(name = "limit") val limit: Int?
)

@JsonClass(generateAdapter = true)
data class CreateCustomerRequest(
    @Json(name = "fname") val fname: String,
    @Json(name = "lname") val lname: String,
    @Json(name = "email") val email: String,
    @Json(name = "phone") val phone: String? = null,
    @Json(name = "location") val location: String? = null,
    @Json(name = "status") val status: String? = "active"
)

@JsonClass(generateAdapter = true)
data class UpdateCustomerRequest(
    @Json(name = "fname") val fname: String?,
    @Json(name = "lname") val lname: String?,
    @Json(name = "email") val email: String?,
    @Json(name = "phone") val phone: String?,
    @Json(name = "location") val location: String?,
    @Json(name = "status") val status: String?
)

