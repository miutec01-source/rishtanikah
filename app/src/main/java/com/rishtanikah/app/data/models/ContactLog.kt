package com.rishtanikah.app.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContactLog(
    val id: String? = null,
    @SerialName("profile_id")
    val profileId: String,
    @SerialName("matched_profile_id")
    val matchedProfileId: String,
    @SerialName("contact_date")
    val contactDate: String? = null,
    val notes: String? = null,
    val status: String? = null
)
