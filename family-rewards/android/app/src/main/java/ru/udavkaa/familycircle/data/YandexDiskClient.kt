package ru.udavkaa.familycircle.data

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class YandexDiskClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(40, TimeUnit.SECONDS)
        .build()

    fun sync(token: String, remotePath: String, localState: FamilyState, now: Long): FamilyState {
        ensureFolder(token, remotePath.substringBeforeLast('/'))
        val remoteText = download(token, remotePath)
        val remoteState = remoteText?.let { FamilyStateJson.parser.decodeFromString(FamilyState.serializer(), it) }
        val merged = remoteState?.let { localState.mergedWith(it, now) } ?: localState.copy(
            revision = localState.revision + 1,
            updatedAtEpochMs = now
        )
        val serialized = FamilyStateJson.parser.encodeToString(FamilyState.serializer(), merged)
        upload(token, remotePath, serialized)
        return merged
    }

    private fun ensureFolder(token: String, folderPath: String) {
        val segments = folderPath.split('/').filter { it.isNotBlank() }
        var current = ""
        segments.forEach { segment ->
            current = if (current.isEmpty()) segment else "$current/$segment"
            val request = Request.Builder()
                .url(url(current))
                .header("Authorization", "OAuth $token")
                .method("MKCOL", null)
                .build()
            client.newCall(request).execute().use { response ->
                check(response.isSuccessful || response.code == 405) {
                    "Яндекс Диск не смог создать папку: HTTP ${response.code}"
                }
            }
        }
    }

    private fun download(token: String, remotePath: String): String? {
        val request = Request.Builder()
            .url(url(remotePath))
            .header("Authorization", "OAuth $token")
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            if (response.code == 404) return null
            check(response.isSuccessful) { "Не удалось скачать файл семьи: HTTP ${response.code}" }
            return response.body?.string()
        }
    }

    private fun upload(token: String, remotePath: String, content: String) {
        val body = content.toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(url(remotePath))
            .header("Authorization", "OAuth $token")
            .header("Content-Type", "application/json; charset=utf-8")
            .put(body)
            .build()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "Не удалось записать файл семьи: HTTP ${response.code}" }
        }
    }

    private fun url(remotePath: String): String = "https://webdav.yandex.ru"
        .toHttpUrl()
        .newBuilder()
        .addPathSegments(remotePath)
        .build()
        .toString()
}

object FamilyStateJson {
    val parser = kotlinx.serialization.json.Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
}
