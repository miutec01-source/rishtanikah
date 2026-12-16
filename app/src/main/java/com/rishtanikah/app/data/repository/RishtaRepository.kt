package com.rishtanikah.app.data.repository

import android.util.Log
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
    private val client = HttpClient(Android)
    
    private val json = Json { 
        ignoreUnknownKeys = true 
        coerceInputValues = true // اگر ڈیٹا کی ٹائپ میں تھوڑا فرق ہو تو اسے سنبھال لے گا
    }

    suspend fun getProfiles(): List<Profile> = withContext(Dispatchers.IO) {
        try {
            val response: String = client.get(GoogleSheetConfig.WEB_APP_URL).bodyAsText()
            Log.d("RishtaRepo", "Data received: $response")
            json.decodeFromString<List<Profile>>(response)
        } catch (e: Exception) {
            Log.e("RishtaRepo", "Error decoding profiles: ${e.message}")
            emptyList()
        }
    }

    suspend fun getProfileById(id: String): Profile? {
        val all = getProfiles()
        return all.find { it.id == id }
    }

    suspend fun insertProfile(profile: Profile) = withContext(Dispatchers.IO) {
        try {
            val data = json.encodeToString(profile)
            client.post(GoogleSheetConfig.WEB_APP_URL) {
                setBody(data)
            }
        } catch (e: Exception) {
            Log.e("RishtaRepo", "Error inserting profile: ${e.message}")
        }
    }

    suspend fun updateProfile(profile: Profile) = withContext(Dispatchers.IO) {
        try {
            val data = json.encodeToString(profile)
            client.post("${GoogleSheetConfig.WEB_APP_URL}?action=update") {
                setBody(data)
            }
        } catch (e: Exception) { 
            Log.e("RishtaRepo", "Error updating profile: ${e.message}")
        }
    }

    suspend fun deleteProfile(id: String) = withContext(Dispatchers.IO) {
        try {
            client.get("${GoogleSheetConfig.WEB_APP_URL}?action=delete&id=$id")
        } catch (e: Exception) { 
            Log.e("RishtaRepo", "Error deleting profile: ${e.message}")
        }
    }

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

    suspend fun getContactLogs(): List<ContactLog> = emptyList()
    suspend fun insertContactLog(log: ContactLog) { }
}
