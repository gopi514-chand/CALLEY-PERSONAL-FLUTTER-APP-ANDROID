package com.example.flutterapp.data.models

import com.google.gson.annotations.SerializedName

data class ListSummaryDto(
    @SerializedName("_id") val id: String? = null,
    val name: String? = null,
    val agents: List<String> = emptyList(),
    val clientId: String? = null
)

data class CallItemDto(
    @SerializedName("FirstName") val firstName: String? = null,
    @SerializedName("LastName") val lastName: String? = null,
    @SerializedName("Title") val title: String? = null,
    @SerializedName("Phone") val phone: Any? = null,
    @SerializedName("Other Phone 1") val otherPhone1: Any? = null,
    @SerializedName("Other Phone 2") val otherPhone2: Any? = null,
    @SerializedName("Other Phone 3") val otherPhone3: Any? = null,
    @SerializedName("Other Phone 4") val otherPhone4: Any? = null,
    @SerializedName("Email") val email: String? = null,
    @SerializedName("Address") val address: String? = null,
    @SerializedName("Company") val company: String? = null,
    @SerializedName("Age") val age: Int? = null,
    @SerializedName("Zip") val zip: Any? = null,
    @SerializedName("MaritalStatus") val maritalStatus: String? = null,
    @SerializedName("Notes") val notes: String? = null,
    val calledAt: String? = null,
    val rescheduledAt: String? = null,
    val createdAt: String? = null,
    val status: String? = null,
    val agentName: String? = null,
    val agentId: String? = null,
    val duration: Int? = null,
    val feedback: String? = null
) {
    val fullName: String
        get() = listOfNotNull(title, firstName, lastName).filter { it.isNotBlank() }.joinToString(" ")

    val displayPhone: String
        get() = phone?.toString() ?: ""
}

data class ListDetailsDto(
    val pending: Int = 0,
    val called: Int = 0,
    val rescheduled: Int = 0,
    val calls: List<CallItemDto> = emptyList()
)
