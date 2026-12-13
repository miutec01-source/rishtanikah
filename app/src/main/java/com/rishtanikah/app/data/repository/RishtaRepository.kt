package com.rishtanikah.app.data.repository

import com.rishtanikah.app.data.GoogleSheetConfig
import com.rishtanikah.app.data.models.Profile
import com.rishtanikah.app.data.models.ContactLog
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

class RishtaRepository {
    private val client = HttpClient(Android) {
        // ہم سادہ JSON استعمال کریں گے
    }
    
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getProfiles(): List<Profile> = withContext(Dispatchers.IO) {
        try {
            val response: String = client.get(GoogleSheetConfig.WEB_APP_URL).bodyAsText()
            json.decodeFromString<List<Profile>>(response)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun insertProfile(profile: Profile) = withContext(Dispatchers.IO) {
        try {
            val data = json.encodeToString(profile)
            client.post(GoogleSheetConfig.WEB_APP_URL) {
                setBody(data)
            }
        } catch (e: Exception) {
            // Error handling
        }
    }

    // اسٹیٹس اپ ڈیٹ کرنے کے لیے (Approved/Rejected)
    suspend fun updateProfile(profile: Profile) = withContext(Dispatchers.IO) {
        // گوگل شیٹ میں اپ ڈیٹ کے لیے ہم ایک مخصوص ایکشن بھیجیں گے
        try {
            val data = json.encodeToString(profile)
            client.post(GoogleSheetConfig.WEB_APP_URL) {
                parameter("action", "update")
                setBody(data)
            }
        } catch (e: Exception) { }
    }

    suspend fun deleteProfile(id: String) = withContext(Dispatchers.IO) {
        try {
            client.post(GoogleSheetConfig.WEB_APP_URL) {
                parameter("action", "delete")
                parameter("id", id)
            }
        } catch (e: Exception) { }
    }

    // سٹیٹسٹکس (Stats) کے لیے
    suspend fun getStats(): Map<String, Int> {
        val all = getProfiles()
        return mapOf(
            "total" to all.size,
            "approved" to all.count { it.status == "approved" },
            "pending" to all.count { it.status == "pending" },
            "male" to all.count { it.gender == "male" },
            "female" to all.count { it.gender == "female" }
        )
    }

    // کانٹیکٹ لاگز فی الحال لوکل یا شیٹ میں رکھے جا سکتے ہیں
    suspend fun getContactLogs(): List<ContactLog> = emptyList()
    suspend fun insertContactLog(log: ContactLog) { }
}
