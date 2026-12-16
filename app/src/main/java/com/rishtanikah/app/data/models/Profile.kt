package com.rishtanikah.app.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String? = null,
    @SerialName("registration_no")
    val registrationNo: String? = null,
    val name: String,
    val gender: String,
    val age: Int,
    val city: String,
    val caste: String,
    @SerialName("marital_status")
    val maritalStatus: String,
    val education: String,
    val occupation: String,
    val height: String,
    val phone: String,
    @SerialName("photo_url")
    val photoUrl: String? = null,
    val notes: String? = null,
    
    // New Fields Added Previously
    val cnic: String? = null,
    val maslak: String? = null,
    @SerialName("monthly_income")
    val monthlyIncome: String? = null,
    @SerialName("father_alive")
    val fatherAlive: String? = null,
    @SerialName("mother_alive")
    val motherAlive: String? = null,
    @SerialName("children_details")
    val childrenDetails: String? = null,
    @SerialName("children_custody")
    val childrenCustody: String? = null,

    // Latest Requirements
    val complexion: String? = null, // رنگت
    val address: String? = null, // موجودہ پتہ
    @SerialName("house_status")
    val houseStatus: String? = null, // رہائش: ذاتی یا کرایہ
    
    @SerialName("brothers_married")
    val brothersMarried: Int? = null,
    @SerialName("brothers_unmarried")
    val brothersUnmarried: Int? = null,
    @SerialName("sisters_married")
    val sistersMarried: Int? = null,
    @SerialName("sisters_unmarried")
    val sistersUnmarried: Int? = null,
    
    val demand: String? = null, // ڈیمانڈ کا حصہ
    @SerialName("household_skills")
    val householdSkills: String? = null, // گھر کے کام کاج

    // Partner Preferences
    @SerialName("preferred_age_min")
    val preferredAgeMin: Int? = null,
    @SerialName("preferred_age_max")
    val preferredAgeMax: Int? = null,
    @SerialName("preferred_city")
    val preferredCity: String? = null,
    @SerialName("preferred_caste")
    val preferredCaste: String? = null,
    @SerialName("preferred_education")
    val preferredEducation: String? = null,
    @SerialName("preferred_marital_status")
    val preferredMaritalStatus: String? = null,
    @SerialName("preferred_height")
    val preferredHeight: String? = null,
    @SerialName("additional_requirements")
    val additionalRequirements: String? = null,
    
    val status: String = "pending",
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null
)
