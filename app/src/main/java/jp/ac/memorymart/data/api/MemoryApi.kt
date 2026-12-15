package jp.ac.memorymart.data.api

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import jp.ac.memorymart.data.auth.firebaseSignInMutex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resumeWithException

// One memory
data class Memory(
    val memoryId: String,
    val title: String,
    val content: String,
    val userId: String?,
    val price: Int,
    val emotionContext: String,
    val recordedYear: Int?,
    val visibility: String,    // "public" or "private"
    val hasPhoto: Boolean,
    val hasAudio: Boolean,
    val isMine: Boolean,       // true if the signed-in user created it
    val createdAt: String?     // ISO date text, e.g. 2026-12-09T01:50:00.493Z
)

data class ApiUser(val userId: String, val name: String?, val email: String?, val createdAt: String?)

data class MediaLink(
    val mediaId: String,
    val mediaType: String,
    val sortOrder: Int,
    val downloadUrl: String,
)

// Short-lived links for viewing one memory (valid about 10 minutes)
data class MemoryLinks(
    val photoUrl: String?,
    val audioUrl: String?,
    val media: List<MediaLink> = emptyList(),
    val expiresInSeconds: Long = 600,
)

// Thrown when the backend or Blob Storage answers with an error
class MemoryApiException(val statusCode: Int, message: String) : Exception(message)

object MemoryApi {

    // Live API on Azure (always use https)
    private const val BASE_URL =
        "https://memorymartapi-ebgkc0htc5a0chbj.japaneast-01.azurewebsites.net/api"

    private val JSON_TYPE = "application/json".toMediaType()

    private val client = OkHttpClient.Builder()
        .followSslRedirects(false)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .build()

    // ------------------------------------------------------------------
    // Public functions (call these from a coroutine, e.g. lifecycleScope)
    // ------------------------------------------------------------------

    /** Memories the user may see (public ones plus their own), newest first. */
    suspend fun listMemories(): List<Memory> =
        parseMemories(get("/memories").getJSONArray("memories"))

    suspend fun searchMemories(query: String): List<Memory> {
        val path = "/search?q=" + URLEncoder.encode(query, "UTF-8")
        return parseMemories(get(path).getJSONArray("memories"))
    }

    internal suspend fun getCurrentUser(user: FirebaseUser): ApiUser {
        require(!user.isAnonymous)
        val token = checkNotNull(user.getIdToken(false).await().token)
        val json = get("/users/me", token)
        return ApiUser(
            json.getString("userId"), json.optionalText("name"),
            json.optionalText("email"), json.optionalText("createdAt"),
        )
    }

    /** Fresh photo and audio links for one memory. Do not store them. */
    suspend fun getDownloadLinks(memoryId: String): MemoryLinks {
        val json = get("/memories/${encodedId(memoryId)}/download-urls")
        val array = json.optJSONArray("media") ?: JSONArray()
        val media = List(array.length()) { index ->
            val entry = array.getJSONObject(index)
            MediaLink(
                entry.getString("mediaId"), entry.getString("mediaType"),
                entry.getInt("sortOrder"), entry.getString("downloadUrl"),
            )
        }.sortedBy { it.sortOrder }
        return MemoryLinks(
            photoUrl = json.optionalText("photoDownloadUrl"),
            audioUrl = json.optionalText("audioDownloadUrl"),
            media = media,
            expiresInSeconds = json.optLong("expiresInSeconds", 600),
        )
    }

    internal fun signedInWriter(ownerId: String): SignedInWriter {
        val user = checkNotNull(FirebaseAuth.getInstance().currentUser)
        check(user.uid == ownerId && !user.isAnonymous)
        return SignedInWriter(user)
    }

    /** Resume after creation with new upload URLs and verify both media files. */
    internal class SignedInWriter(private val owner: FirebaseUser) {
        suspend fun create(
            title: String, content: String, price: Int, emotionContext: String,
            recordedYear: Int?, visibility: String,
        ): String {
            val body = createBody(title, content, price, emotionContext, recordedYear, visibility)
            return write("", "POST", body).getString("memoryId")
        }

        suspend fun resumeUpload(id: String, photo: File, audio: File) {
            val path = "/${encodedId(id)}"
            val urls = write("$path/upload-urls", "POST")
            putMedia(urls.getString("photoUploadUrl"), photo, "image/jpeg")
            putMedia(urls.getString("audioUploadUrl"), audio, "audio/mpeg")
            val result = write("$path/verify", "POST")
            if (result.getString("status") != "complete" || !result.getBoolean("hasPhoto") || !result.getBoolean("hasAudio")) {
                throw IOException("Upload incomplete")
            }
        }

        suspend fun deleteMemory(id: String) {
            write("/${encodedId(id)}", "DELETE")
        }

        private suspend fun write(path: String, method: String, body: RequestBody = "".toRequestBody()): JSONObject {
            val token = checkNotNull(owner.getIdToken(false).await().token)
            val request = Request.Builder()
                .url("$BASE_URL/memories$path")
                .header("Authorization", "Bearer $token")
                .method(method, body)
                .build()
            return mutationClient.newCall(request).awaitJson()
        }

        private suspend fun putMedia(url: String, file: File, type: String) {
            val target = url.toHttpUrl()
            require(target.isHttps)
            val request = Request.Builder().url(target)
                .header("x-ms-blob-type", "BlockBlob")
                .put(file.asRequestBody(type.toMediaType()))
                .build()
            mutationClient.newCall(request).awaitJson(expectedCode = 201)
        }
    }

    private val mutationClient by lazy {
        client.newBuilder().retryOnConnectionFailure(false).followRedirects(false)
            .callTimeout(120, TimeUnit.SECONDS).build()
    }

    // ------------------------------------------------------------------
    // Internals
    // ------------------------------------------------------------------

    private fun createBody(
        title: String, content: String, price: Int, emotionContext: String,
        recordedYear: Int?, visibility: String,
    ): RequestBody {
        require(title.isNotBlank() && price >= 0)
        val json = JSONObject()
            .put("title", title)
            .put("content", content)
            .put("price", price)
            .put("emotionContext", emotionContext)
            .put("visibility", visibility)
        if (recordedYear != null) json.put("recordedYear", recordedYear)
        return json.toString().toRequestBody(JSON_TYPE)
    }

    private fun parseMemories(array: JSONArray): List<Memory> =
        List(array.length()) { i -> parseMemory(array.getJSONObject(i)) }

    private fun parseMemory(o: JSONObject) = Memory(
        memoryId = o.getString("memoryId"),
        title = o.optionalText("title").orEmpty(),
        content = o.optionalText("content").orEmpty(),
        userId = o.optionalText("userId"),
        price = o.optInt("price", 0),
        emotionContext = o.optionalText("emotionContext").orEmpty(),
        recordedYear = if (o.isNull("recordedYear")) null else o.getInt("recordedYear"),
        visibility = o.optionalText("visibility") ?: "private",
        hasPhoto = o.optBoolean("hasPhoto", false),
        hasAudio = o.optBoolean("hasAudio", false),
        isMine = o.optBoolean("isMine", false),
        createdAt = if (o.isNull("createdAt")) null else o.getString("createdAt")
    )

    private fun JSONObject.optionalText(name: String): String? =
        if (isNull(name)) null else optString(name)

    // Signs in anonymously the first time, then returns a fresh login token
    private suspend fun idToken(): String {
        val auth = FirebaseAuth.getInstance()
        val user = firebaseSignInMutex.withLock {
            auth.currentUser ?: withContext(NonCancellable) { auth.signInAnonymously().await().user }
        } ?: throw IllegalStateException("Firebase sign-in failed")
        return user.getIdToken(false).await().token
            ?: throw IllegalStateException("Could not get Firebase token")
    }

    // Sends one request to the backend with the login token attached
    private suspend fun get(path: String): JSONObject = get(path, idToken())

    private suspend fun get(path: String, token: String): JSONObject {
        return withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(BASE_URL + path)
                .header("Authorization", "Bearer $token")
                .get()
                .build()
            client.newCall(request).awaitJson()
        }
    }

    private fun encodedId(id: String): String {
        require(id.isNotBlank() && id != "." && id != "..")
        return BASE_URL.toHttpUrl().newBuilder().addPathSegment(id).build().encodedPathSegments.last()
    }

    private suspend fun Call.awaitJson(expectedCode: Int? = null): JSONObject = suspendCancellableCoroutine { continuation ->
        continuation.invokeOnCancellation { cancel() }
        enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                continuation.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                val result = runCatching {
                    response.use {
                        if (!it.isSuccessful || (expectedCode != null && it.code != expectedCode)) {
                            throw MemoryApiException(it.code, "HTTP ${it.code}")
                        }
                        val body = if (expectedCode == null) it.body?.string().orEmpty() else ""
                        if (body.isBlank()) JSONObject() else JSONObject(body)
                    }
                }
                continuation.resumeWith(result)
            }
        })
    }
}
