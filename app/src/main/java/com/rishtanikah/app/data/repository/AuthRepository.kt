package com.rishtanikah.app.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class AuthRepository {
    
    // ہم ایک فرضی متغیر استعمال کریں گے یہ یاد رکھنے کے لیے کہ یوزر لاگ ان ہے یا نہیں
    companion object {
        private var isMockLoggedIn = false
    }

    suspend fun login(email: String, password: String) = withContext(Dispatchers.IO) {
        // تھوڑی دیر انتظار کریں تاکہ لوڈنگ کا اثر نظر آئے
        delay(1000)
        
        // فرضی لاگ ان کی تصدیق
        if (email == "admin@test.com" && password == "admin123") {
            isMockLoggedIn = true
        } else {
            throw Exception("ای میل یا پاس ورڈ غلط ہے")
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        delay(500)
        isMockLoggedIn = false
    }

    fun isUserLoggedIn(): Boolean {
        return isMockLoggedIn
    }
}
