package com.gencrm.android.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Employee(
    @Json(name = "_id") val _id: String?,
    @Json(name = "accountName") val accountName: String,
    @Json(name = "department") val department: String?,
    @Json(name = "email") val email: String,
    @Json(name = "phone") val phone: String?,
    @Json(name = "location") val location: String?,
    @Json(name = "website") val website: String?,
    @Json(name = "industry") val industry: String?,
    @Json(name = "logo") val logo: String?,
    @Json(name = "status") val status: String? = "active"
) {
    val initials: String
        get() = accountName.split(" ")
            .take(2)
            .joinToString("") { if (it.isNotEmpty()) it.first().uppercase() else "" }
            .ifEmpty { accountName.firstOrNull()?.uppercase() ?: "?" }
}

@JsonClass(generateAdapter = true)
data class EmployeeListResponse(
    @Json(name = "employees") val employees: List<Employee>?,
    @Json(name = "total") val total: Int?,
    @Json(name = "page") val page: Int?,
    @Json(name = "limit") val limit: Int?
)

@JsonClass(generateAdapter = true)
data class CreateEmployeeRequest(
    @Json(name = "accountName") val accountName: String,
    @Json(name = "department") val department: String? = null,
    @Json(name = "email") val email: String,
    @Json(name = "phone") val phone: String? = null,
    @Json(name = "location") val location: String? = null,
    @Json(name = "website") val website: String? = null,
    @Json(name = "industry") val industry: String? = null
)

@JsonClass(generateAdapter = true)
data class UpdateEmployeeRequest(
    @Json(name = "accountName") val accountName: String?,
    @Json(name = "department") val department: String?,
    @Json(name = "email") val email: String?,
    @Json(name = "phone") val phone: String?,
    @Json(name = "location") val location: String?,
    @Json(name = "website") val website: String?,
    @Json(name = "industry") val industry: String?,
    @Json(name = "status") val status: String?
)

