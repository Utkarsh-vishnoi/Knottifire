package io.github.utkarshvishnoi.knottifire.util

import android.os.Build
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ConnectionSpec
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

object ApiClient {
    private const val TAG = "ApiClient"

    // Replace with your N8N webhook URLs
    private const val REGISTER_TOKEN_URL = "http://n8n:5678/webhook/register-token"
    private const val CONFIRM_DELIVERY_URL = "http://n8n:5678/webhook/confirm-delivery"

    private val client = OkHttpClient()
    private val JSON = "application/json; charset=utf-8".toMediaType()

    suspend fun registerToken(token: String) = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("fcmToken", token)
                put("deviceName", "${Build.MANUFACTURER} ${Build.MODEL}")
            }

            val request = Request.Builder()
                .url(REGISTER_TOKEN_URL)
                .post(json.toString().toRequestBody(JSON))
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Log.d(TAG, "Token registered successfully")
                } else {
                    Log.e(TAG, "Failed to register token: ${response.code}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error registering token: ${e.message}")
        }
    }

    suspend fun confirmDelivery(notificationId: String) = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("notificationId", notificationId)
                put("deliveredAt", System.currentTimeMillis())
                put("status", "delivered")
            }

            val request = Request.Builder()
                .url(CONFIRM_DELIVERY_URL)
                .post(json.toString().toRequestBody(JSON))
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Log.d(TAG, "Delivery confirmed for: $notificationId")
                } else {
                    Log.e(TAG, "Failed to confirm delivery: ${response.code}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error confirming delivery: ${e.message}")
        }
    }
}