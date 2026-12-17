package com.rishtanikah.app.data.repository

import android.util.Log
import com.rishtanikah.app.data.GoogleSheetConfig
import com.rishtanikah.app.data.models.Profile
import com.rishtanikah.app.data.models.ContactLog
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

class RishtaRepository {
    private val client = HttpClient(Android) {
        install(HttpTimeout) { requestTimeoutMillis = 15000 }
        followRedirects = true
    }
    
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    companion object {
        private val _profilesFlow = MutableStateFlow<List<Profile>>(emptyList())
        val profilesFlow: StateFlow<List<Profile>> = _profilesFlow
        private var isLoaded = false
    }

    suspend fun refreshProfiles() = withContext(Dispatchers.IO) {
        try {
            val response: String = client.get(GoogleSheetConfig.WEB_APP_URL).bodyAsText()
            val list = json.decodeFromString<List<Profile>>(response)
            _profilesFlow.value = list
            isLoaded = true
        } catch (e: Exception) {
            Log.e("RishtaRepo", "Error fetching data: ${e.message}")
        }
    }

    suspend fun getProfiles(forceRefresh: Boolean = false): List<Profile> {
        if (!isLoaded || forceRefresh) refreshProfiles()
        return _profilesFlow.value
    }

    suspend fun getProfileById(id: String): Profile? {
        return getProfiles().find { it.id == id }
    }

    suspend fun updateProfile(profile: Profile) = withContext(Dispatchers.IO) {
        // لوکل کیشے کو فوراً اپ ڈیٹ کریں
        _profilesFlow.value = _profilesFlow.value.map {
            if (it.id == profile.id) profile else it
        }
        
        try {
            val data = json.encodeToString(profile)
            client.post("${GoogleSheetConfig.WEB_APP_URL}?action=update") {
                setBody(data)
            }
        } catch (e: Exception) {
            Log.e("RishtaRepo", "Server update failed: ${e.message}")
        }
    }

    suspend fun deleteProfile(id: String) = withContext(Dispatchers.IO) {
        _profilesFlow.value = _profilesFlow.value.filter { it.id != id }
        try {
            client.get("${GoogleSheetConfig.WEB_APP_URL}?action=delete&id=$id")
        } catch (e: Exception) { }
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
