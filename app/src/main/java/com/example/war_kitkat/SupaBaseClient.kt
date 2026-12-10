package com.example.war_kitkat

import android.content.Context
import android.os.Handler
import android.os.Looper
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

object SupabaseConfig {
    const val SUPABASE_URL = "https://xzskpneinvmjsxxmortn.supabase.co"
    const val SUPABASE_ANON_KEY = "sb_publishable_Pr_c8GoYkw6v_hY-EZEJ2Q_SFiQARXh"
}

class SupabaseException(val code: Int, message: String) : Exception(message)

object SupabaseClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
    private val main = Handler(Looper.getMainLooper())
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    fun request(method: String, path: String, body: JSONObject? = null, callback: (Result<String>) -> Unit) {
        val builder = Request.Builder()
            .url("${SupabaseConfig.SUPABASE_URL}/rest/v1/$path")
            .addHeader("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
            .addHeader("Authorization", "Bearer ${SupabaseConfig.SUPABASE_ANON_KEY}")
            .addHeader("Prefer", "return=representation")

        val reqBody = (body?.toString() ?: if (method == "GET" || method == "DELETE") null else "{}")
            ?.toRequestBody(jsonType)
        builder.method(method, reqBody)

        http.newCall(builder.build()).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                main.post { callback(Result.failure(SupabaseException(-1, "Tidak dapat terhubung ke server: ${e.message}"))) }
            }
            override fun onResponse(call: Call, response: Response) {
                response.use {
                    val text = it.body?.string().orEmpty()
                    main.post {
                        if (it.isSuccessful) callback(Result.success(text))
                        else callback(Result.failure(SupabaseException(it.code, parseError(text, it.code))))
                    }
                }
            }
        })
    }

    private fun parseError(text: String, code: Int): String = try {
        JSONObject(text).optString("message", "Error $code")
    } catch (e: Exception) { "Error $code" }

    fun sha256(input: String): String =
        MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
            .joinToString("") { "%02x".format(it) }
}

object Session {
    private const val PREF = "user_pref"
    fun save(ctx: Context, id: Long, nama: String, username: String) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putBoolean("isLogin", true).putLong("user_id", id)
            .putString("nama", nama).putString("username", username).apply()
    }
    fun userId(ctx: Context): Long =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getLong("user_id", -1L)
    fun nama(ctx: Context): String =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("nama", "Mitra Petani") ?: "Mitra Petani"
    fun clear(ctx: Context) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().clear().apply()
    }
}

internal fun JSONArray.toObjects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }