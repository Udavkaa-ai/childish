package ru.udavka.familycircle.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class VideoRepository(private val context: Context) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    suspend fun resolve(spec: VideoSpec, publicLink: String, token: String, familyPath: String): String =
        withContext<String>(Dispatchers.IO) {
            spec.localResource?.let { resourceName ->
                val resourceId = context.resources.getIdentifier(resourceName, "raw", context.packageName)
                check(resourceId != 0) { "Встроенное видео не найдено: $resourceName" }
                return@withContext "android.resource://${context.packageName}/$resourceId"
            }
            val cached = File(File(context.cacheDir, "family-videos"), "${spec.id}.mp4")
            if (cached.isFile && cached.length() > 1024) return@withContext Uri.fromFile(cached).toString()
            require(publicLink.isNotBlank() || token.isNotBlank()) {
                "Добавьте публичную ссылку или OAuth-токен в разделе «Семья»"
            }
            val source = if (publicLink.isNotBlank()) publicDownloadUrl(publicLink) else {
                val folder = familyPath.substringBeforeLast('/')
                webDavUrl("$folder/media/${spec.remoteFileName}")
            }
            cached.parentFile?.mkdirs()
            val temporary = File(cached.parentFile, "${spec.id}.download")
            val request = Request.Builder().url(source)
            if (publicLink.isBlank()) request.header("Authorization", "OAuth $token")
            client.newCall(request.get().build()).execute().use { response ->
                check(response.isSuccessful) { "Видео не скачалось: HTTP ${response.code}" }
                response.body?.byteStream()?.use { input ->
                    temporary.outputStream().use { output -> input.copyTo(output) }
                } ?: error("Яндекс Диск вернул пустой файл")
            }
            check(temporary.length() > 1024) { "Скачанный видеофайл повреждён" }
            if (cached.exists()) cached.delete()
            check(temporary.renameTo(cached)) { "Не удалось сохранить видео в кэш" }
            Uri.fromFile(cached).toString()
        }

    private fun publicDownloadUrl(publicLink: String): String {
        val endpoint = "https://cloud-api.yandex.net/v1/disk/public/resources/download".toHttpUrl()
            .newBuilder().addQueryParameter("public_key", publicLink.trim()).build()
        client.newCall(Request.Builder().url(endpoint).get().build()).execute().use { response ->
            check(response.isSuccessful) { "Публичная ссылка не открылась: HTTP ${response.code}" }
            val body = response.body?.string().orEmpty()
            return JSONObject(body).getString("href")
        }
    }

    private fun webDavUrl(remotePath: String): String = "https://webdav.yandex.ru".toHttpUrl()
        .newBuilder().addPathSegments(remotePath).build().toString()
}
