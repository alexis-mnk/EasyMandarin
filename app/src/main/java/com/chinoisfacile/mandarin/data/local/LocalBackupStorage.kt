package com.chinoisfacile.mandarin.data.local

import android.content.Context
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocalBackupStorage(context: Context) {

    private val contentResolver = context.applicationContext.contentResolver

    suspend fun writeJson(uri: Uri, jsonContent: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val stream = try {
                contentResolver.openOutputStream(uri, "wt")
            } catch (_: Throwable) {
                contentResolver.openOutputStream(uri, "w")
            } ?: return@withContext Result.failure(IOException("Unable to open output stream."))

            stream.use { out ->
                out.write(jsonContent.toByteArray(Charsets.UTF_8))
                out.flush()
            }
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun readJson(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val stream = contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(IOException("Unable to open input stream."))

            val raw = stream.use { input ->
                val buffer = ByteArray(8 * 1024)
                val out = ByteArrayOutputStream()
                var totalRead = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    totalRead += count
                    if (totalRead > MAX_BACKUP_FILE_BYTES) {
                        throw IOException("Backup file exceeds maximum supported size.")
                    }
                    out.write(buffer, 0, count)
                }
                out.toString(Charsets.UTF_8.name())
            }
            Result.success(raw)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    private companion object {
        const val MAX_BACKUP_FILE_BYTES = 10 * 1024 * 1024
    }
}
