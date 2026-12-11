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
    val categoryId: String?,
    val categoryName: String?,
    val emotionContext: String,
    val recordedYear: Int?,
    val visibility: String,    // "public" or "private"
    val hasPhoto: Boolean,
    val hasAudio: Boolean,
    val isMine: Boolean,       // true if the signed-in user created it
    val createdAt: String?     // ISO date text, e.g. 2026-12-09T01:50:00.493Z
)

// A category choice (for the upload form and for filtering a search)
data class Category(val categoryId: String, val name: String)

// Short-lived links for viewing one memory (valid about 10 minutes)
data class MemoryLinks(
    val photoUrl: String?,
    val audioUrl: String?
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

    /**
     * Runs the whole save flow: create record -> get upload links ->
     * upload photo and audio -> confirm. Returns the new memoryId.
     * categoryId must be one of the ids from listCategories() (e.g. "cat1").
     * visibility is "public" or "private".
     * Pass the real audio content type if you do not record mp3
     * (for example "audio/mp4" for .m4a files).
     */
    suspend fun saveMemory(
        title: String,
        content: String,
        categoryId: String,
        photo: File,
        audio: File,
        emotionContext: String = "",
        recordedYear: Int? = null,
        visibility: String = "public",
        photoContentType: String = "image/jpeg",
        audioContentType: String = "audio/mpeg"
    ): String {
        val memoryId = createMemory(title, content, categoryId, emotionContext, recordedYear, visibility)
        val (photoUrl, audioUrl) = requestUploadUrls(memoryId)
        upload(photoUrl, photo, photoContentType)
        upload(audioUrl, audio, audioContentType)
        if (!verifyMemory(memoryId)) {
            throw MemoryApiException(409, "Upload incomplete: files were not found in storage")
        }
        return memoryId
    }

    /** Memories the user may see (public ones plus their own), newest first. */
    suspend fun listMemories(): List<Memory> =
        parseMemories(call("GET", "/memories").getJSONArray("memories"))

    /**
     * Search. Words are matched against title, content, feeling and category name.
     * Several words separated by a space must all match.
     * Pass categoryId to limit the search to one category.
     */
    suspend fun searchMemories(query: String, categoryId: String? = null): List<Memory> {
        var path = "/search?q=" + URLEncoder.encode(query, "UTF-8")
        if (categoryId != null) {
            path += "&categoryId=" + URLEncoder.encode(categoryId, "UTF-8")
        }
        return parseMemories(call("GET", path).getJSONArray("memories"))
    }

    /** Delete one of the user's own memories (files and record). */
    suspend fun deleteMemory(memoryId: String) {
        call("DELETE", "/memories/$memoryId")
    }

    /** All categories, for the upload form and the search filter. */
    suspend fun listCategories(): List<Category> {
        val array = call("GET", "/categories").getJSONArray("categories")
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            Category(o.getString("categoryId"), o.optString("name", ""))
        }
    }

    /** Fresh photo and audio links for one memory. Do not store them. */
    suspend fun getDownloadLinks(memoryId: String): MemoryLinks {
        val json = call("GET", "/memories/${encodedId(memoryId)}/download-urls")
        return MemoryLinks(
            photoUrl = if (json.isNull("photoDownloadUrl")) null else json.getString("photoDownloadUrl"),
            audioUrl = if (json.isNull("audioDownloadUrl")) null else json.getString("audioDownloadUrl")
        )
    }

    // ------------------------------------------------------------------
    // Individual steps (saveMemory uses these; call them directly if needed)
    // ------------------------------------------------------------------

    /** Step 1: save the memory details. Returns the memoryId. */
    suspend fun createMemory(
        title: String,
        content: String,
        categoryId: String,
        emotionContext: String = "",
        recordedYear: Int? = null,
        visibility: String = "public"
    ): String {
        val body = createBody(title, content, categoryId, emotionContext, recordedYear, visibility)
        return call("POST", "/memories", body).getString("memoryId")
    }

    /** Step 2: ask for temporary upload links. Returns (photoUrl, audioUrl). */
    suspend fun requestUploadUrls(memoryId: String): Pair<String, String> {
        val json = call("POST", "/memories/$memoryId/upload-urls")
        return Pair(json.getString("photoUploadUrl"), json.getString("audioUploadUrl"))
    }

    /** Step 4: ask the backend to check both files arrived. True if complete. */
    suspend fun verifyMemory(memoryId: String): Boolean {
        val json = call("POST", "/memories/$memoryId/verify")
        return json.getString("status") == "complete"
    }

    internal fun signedInWriter(ownerId: String): SignedInWriter {
        val user = checkNotNull(FirebaseAuth.getInstance().currentUser)
        check(user.uid == ownerId && !user.isAnonymous)
        return SignedInWriter(user)
    }

    /** Resume after creation with new upload URLs and verify both media files. */
    internal class SignedInWriter(private val owner: FirebaseUser) {
        suspend fun create(
            title: String, content: String, categoryId: String, emotionContext: String,
            recordedYear: Int?, visibility: String,
        ): String {
            val body = createBody(title, content, categoryId, emotionContext, recordedYear, visibility)
            return write("", "POST", body).getString("memoryId")
        }

        suspend fun resumeUpload(id: String, photo: File, audio: File) {
            val path = "/${encodedId(id)}"
            val urls = write("$path/upload-urls", "POST")
            putMedia(urls.getString("photoUploadUrl"), photo, "image/jpeg")
            putMedia(urls.getString("audioUploadUrl"), audio, "audio/mp4")
            if (write("$path/verify", "POST").getString("status") != "complete") {
                throw MemoryApiException(409, "Upload incomplete")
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
        title: String, content: String, categoryId: String, emotionContext: String,
        recordedYear: Int?, visibility: String,
    ): RequestBody {
        val json = JSONObject()
            .put("title", title)
            .put("content", content)
            .put("categoryId", categoryId)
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
        categoryId = if (o.isNull("categoryId")) null else o.getString("categoryId"),
        categoryName = if (o.isNull("categoryName")) null else o.getString("categoryName"),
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

    // Step 3: send a file straight to Azure Blob. NO Authorization header here.
    private suspend fun upload(url: String, file: File, contentType: String) {
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(url)
                .header("x-ms-blob-type", "BlockBlob")
                .put(file.asRequestBody(contentType.toMediaType()))
                .build()
            client.newCall(request).execute().use { response ->
                if (response.code != 201) {
                    throw MemoryApiException(response.code, "Upload failed (HTTP ${response.code})")
                }
            }
        }
    }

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
    private suspend fun call(method: String, path: String, body: RequestBody? = null): JSONObject {
        val token = idToken()
        return withContext(Dispatchers.IO) {
            val requestBody = if (method == "GET") null else (body ?: "".toRequestBody())
            val request = Request.Builder()
                .url(BASE_URL + path)
                .header("Authorization", "Bearer $token")
                .method(method, requestBody)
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
