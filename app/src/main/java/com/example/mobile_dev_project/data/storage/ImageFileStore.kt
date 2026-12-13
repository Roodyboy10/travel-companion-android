package com.example.mobile_dev_project.data.storage

import android.graphics.BitmapFactory
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.*

class ImageFileStore(private val directory: File, private val client: OkHttpClient) {
    private val writes = Mutex()

    // Only our own deterministic names may be resolved under filesDir/recipe_images.
    fun file(filename: String): File {
        require(filename.matches(Regex("recipe_[1-9][0-9]*\\.img")))
        return File(directory, filename)
    }

    suspend fun readSaved(filename: String): File? = withContext(Dispatchers.IO) {
        file(filename).takeIf { it.isFile && it.length() > 0 }
    }

    suspend fun save(id: Int, url: String): String = writes.withLock {
        withContext(Dispatchers.IO) {
            require(id > 0)
            val name = "recipe_$id.img"
            if (!directory.isDirectory && !directory.mkdirs()) throw IOException("Cannot create image directory")
            val temporary = File(directory, "recipe_$id.part")
            try {
                client.newCall(Request.Builder().url(url).build()).await().use { response ->
                    if (!response.isSuccessful) throw IOException("Image HTTP ${response.code}")
                    val body = response.body ?: throw IOException("Empty image response")
                    if (body.contentType()?.type != "image") throw IOException("Response is not an image")
                    val expected = body.contentLength()
                    if (expected > MAX_BYTES) throw IOException("Image is too large")
                    var count = 0L
                    body.byteStream().use { input ->
                        temporary.outputStream().use { output ->
                            val buffer = ByteArray(8192)
                            while (true) {
                                currentCoroutineContext().ensureActive()
                                val size = input.read(buffer)
                                if (size == -1) break
                                count += size
                                if (count > MAX_BYTES) throw IOException("Image is too large")
                                output.write(buffer, 0, size)
                            }
                        }
                    }
                    if (count == 0L || (expected >= 0 && count != expected)) throw IOException("Incomplete image")
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(temporary.path, bounds)
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Invalid image data")
                }
                currentCoroutineContext().ensureActive()
                // Same-directory atomic replacement keeps the previous file intact on failure.
                Files.move(temporary.toPath(), file(name).toPath(),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
                name
            } finally {
                temporary.delete()
            }
        }
    }

    private suspend fun Call.await(): Response = suspendCancellableCoroutine { continuation ->
        continuation.invokeOnCancellation { cancel() }
        enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (!continuation.isCancelled) continuation.resumeWithException(e)
            }
            override fun onResponse(call: Call, response: Response) {
                continuation.resume(response) { _, resource, _ -> resource.close() }
            }
        })
    }

    private companion object { const val MAX_BYTES = 10L * 1024 * 1024 }
}
