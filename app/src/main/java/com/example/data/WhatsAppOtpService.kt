/**
 * HOMIGO CARE — Real WhatsApp OTP Private Server Client (whatsapp-otp.bot-keep.xyz)
 * Technology: Kotlin / OkHttp3 / Coroutines / JSON (POST /api/v1/send-otp & /api/v1/verify-otp with x-api-key)
 */
package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class WhatsAppOtpResult(
    val success: Boolean,
    val httpCode: Int,
    val message: String,
    val rawJson: String = "",
    val usedDemoFallback: Boolean = false
)

object WhatsAppOtpService {

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    /**
     * Normalizes Pakistani mobile input (03495031007, +923495031007, 92349-5031007)
     * into the gateway's required 12-digit format: 923XXXXXXXXX.
     */
    fun normalizePakistanNumber(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("923") && digits.length == 12 -> digits
            digits.startsWith("03") && digits.length == 11 -> "92" + digits.drop(1)
            digits.startsWith("3") && digits.length == 10 -> "92$digits"
            else -> digits
        }
    }

    fun isValidPakistanGatewayNumber(normalized: String): Boolean =
        normalized.matches(Regex("^923\\d{9}$"))

    suspend fun sendOtp(
        settings: AdminIntegrationSettings,
        rawPhone: String
    ): WhatsAppOtpResult = withContext(Dispatchers.IO) {
        val normalized = normalizePakistanNumber(rawPhone)
        if (!isValidPakistanGatewayNumber(normalized)) {
            return@withContext WhatsAppOtpResult(
                success = false,
                httpCode = 400,
                message = "Enter a valid Pakistani mobile number (e.g. 03495031007 or 923495031007)."
            )
        }

        if (!settings.whatsappEnabled || settings.whatsappApiKey.isBlank()) {
            return@withContext if (settings.demoOtpEnabled) {
                WhatsAppOtpResult(
                    success = true,
                    httpCode = 200,
                    message = "WhatsApp API key not set or disabled — Demo OTP 123456 active for pitching.",
                    rawJson = """{"demo":true,"number":"$normalized","otp":"123456"}""",
                    usedDemoFallback = true
                )
            } else {
                WhatsAppOtpResult(
                    success = false,
                    httpCode = 401,
                    message = "WhatsApp OTP is disabled or x-api-key is empty in Admin Settings."
                )
            }
        }

        val baseUrl = settings.whatsappApiUrl.trim().trimEnd('/')
        val path = "/" + settings.whatsappSendPath.trim().trimStart('/')
        val url = "$baseUrl$path"

        val payload = JSONObject().apply {
            put("number", normalized)
        }.toString()

        try {
            val request = Request.Builder()
                .url(url)
                .post(payload.toRequestBody(jsonMediaType))
                .addHeader("Content-Type", "application/json")
                .addHeader("x-api-key", settings.whatsappApiKey.trim())
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    WhatsAppOtpResult(
                        success = true,
                        httpCode = response.code,
                        message = "WhatsApp OTP sent to $normalized",
                        rawJson = body
                    )
                } else {
                    WhatsAppOtpResult(
                        success = false,
                        httpCode = response.code,
                        message = "Gateway returned HTTP ${response.code}: ${body.take(180)}",
                        rawJson = body
                    )
                }
            }
        } catch (e: Exception) {
            if (settings.demoOtpEnabled) {
                WhatsAppOtpResult(
                    success = true,
                    httpCode = 0,
                    message = "Network unreachable (${e.localizedMessage}) — Demo OTP 123456 fallback active.",
                    usedDemoFallback = true
                )
            } else {
                WhatsAppOtpResult(
                    success = false,
                    httpCode = 0,
                    message = "Network error: ${e.localizedMessage ?: "Request failed"}"
                )
            }
        }
    }

    suspend fun verifyOtp(
        settings: AdminIntegrationSettings,
        rawPhone: String,
        otp: String
    ): WhatsAppOtpResult = withContext(Dispatchers.IO) {
        val normalized = normalizePakistanNumber(rawPhone)
        val cleanOtp = otp.trim()
        if (!isValidPakistanGatewayNumber(normalized)) {
            return@withContext WhatsAppOtpResult(false, 400, "Invalid Pakistani mobile number.")
        }
        if (cleanOtp.length != 6) {
            return@withContext WhatsAppOtpResult(false, 400, "OTP must be 6 digits.")
        }

        if (settings.demoOtpEnabled && cleanOtp == "123456" && (!settings.whatsappEnabled || settings.whatsappApiKey.isBlank())) {
            return@withContext WhatsAppOtpResult(
                success = true,
                httpCode = 200,
                message = "Verified via Demo Pitching OTP (123456).",
                usedDemoFallback = true
            )
        }

        val baseUrl = settings.whatsappApiUrl.trim().trimEnd('/')
        val path = "/" + settings.whatsappVerifyPath.trim().trimStart('/')
        val url = "$baseUrl$path"

        val payload = JSONObject().apply {
            put("number", normalized)
            put("otp", cleanOtp)
        }.toString()

        try {
            val request = Request.Builder()
                .url(url)
                .post(payload.toRequestBody(jsonMediaType))
                .addHeader("Content-Type", "application/json")
                .addHeader("x-api-key", settings.whatsappApiKey.trim())
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    WhatsAppOtpResult(
                        success = true,
                        httpCode = response.code,
                        message = "WhatsApp OTP verified for $normalized",
                        rawJson = body
                    )
                } else {
                    WhatsAppOtpResult(
                        success = false,
                        httpCode = response.code,
                        message = "Verification failed (HTTP ${response.code}): ${body.take(180)}",
                        rawJson = body
                    )
                }
            }
        } catch (e: Exception) {
            WhatsAppOtpResult(
                success = false,
                httpCode = 0,
                message = "Verification network error: ${e.localizedMessage ?: "Failed"}"
            )
        }
    }
}
