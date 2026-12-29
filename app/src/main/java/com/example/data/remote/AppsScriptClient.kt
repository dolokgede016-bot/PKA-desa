package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class SyncResult(
    val ok: Boolean,
    val message: String,
    val payload: String = ""
)

class AppsScriptClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val jsonType = "application/json; charset=utf-8".toMediaType()

    suspend fun ping(baseUrl: String): SyncResult = withContext(Dispatchers.IO) {
        val clean = baseUrl.trim()
        if (!clean.startsWith("https://")) {
            return@withContext SyncResult(false, "URL Web App harus diawali https://")
        }
        try {
            val sep = if (clean.contains("?")) "&" else "?"
            val req = Request.Builder().url("${clean}${sep}action=ping").get().build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) return@withContext SyncResult(false, "HTTP ${resp.code}: Gagal menghubungi Apps Script")
                val json = JSONObject(body)
                if (json.optBoolean("ok")) {
                    SyncResult(true, "Terhubung ke ${json.optString("app", "Google Sheets")}", body)
                } else {
                    SyncResult(false, json.optString("error", "Respons tidak valid"))
                }
            }
        } catch (e: Exception) {
            SyncResult(false, "Koneksi gagal: ${e.localizedMessage ?: "Periksa internet / izin deployment"}")
        }
    }

    suspend fun postJson(baseUrl: String, payload: JSONObject): SyncResult = withContext(Dispatchers.IO) {
        val clean = baseUrl.trim()
        if (!clean.startsWith("https://")) {
            return@withContext SyncResult(false, "URL Web App Apps Script belum diatur di Pengaturan.")
        }
        try {
            val body = payload.toString().toRequestBody(jsonType)
            val req = Request.Builder().url(clean).post(body).build()
            client.newCall(req).execute().use { resp ->
                val text = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) return@withContext SyncResult(false, "HTTP ${resp.code}: Gagal sinkron")
                val json = JSONObject(text)
                if (json.optBoolean("ok")) {
                    SyncResult(true, "Sinkronisasi berhasil ke Google Sheets", text)
                } else {
                    SyncResult(false, json.optString("error", "Server menolak permintaan"))
                }
            }
        } catch (e: Exception) {
            SyncResult(false, "Offline / gagal kirim: ${e.localizedMessage ?: "Coba lagi nanti"}")
        }
    }

    suspend fun uploadFotoBase64(
        baseUrl: String,
        idFoto: String,
        idSpj: String,
        tahun: Int,
        pka: String,
        kategori: String,
        keterangan: String,
        fileName: String,
        base64Data: String,
        user: String
    ): Pair<Boolean, String> {
        val payload = JSONObject().apply {
            put("action", "uploadFoto")
            put("user", user)
            put("idFoto", idFoto)
            put("idSpj", idSpj)
            put("tahun", tahun)
            put("pka", pka)
            put("kategori", kategori)
            put("keterangan", keterangan)
            put("fileName", fileName)
            put("mimeType", "image/jpeg")
            put("base64Data", base64Data)
        }
        val res = postJson(baseUrl, payload)
        return if (res.ok) {
            val url = try { JSONObject(res.payload).optString("url") } catch (_: Exception) { "" }
            true to url
        } else {
            false to res.message
        }
    }

    suspend fun pushRabBatch(baseUrl: String, items: JSONArray, mode: String, tahun: Int, user: String): SyncResult {
        val payload = JSONObject().apply {
            put("action", "importRABBatch")
            put("user", user)
            put("mode", mode)
            put("tahun", tahun)
            put("items", items)
        }
        return postJson(baseUrl, payload)
    }
}
