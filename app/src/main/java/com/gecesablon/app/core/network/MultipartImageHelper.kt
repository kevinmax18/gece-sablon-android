package com.gecesablon.app.core.network

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import com.gecesablon.app.R
import com.gecesablon.app.core.util.ImageUploadRules
import com.gecesablon.app.core.util.Resource
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Helper untuk membaca dan memvalidasi berkas gambar dari ContentResolver
 * sebelum dikirim sebagai MultipartBody.Part. Tidak pernah mencatat URI atau isi berkas ke log.
 */
object MultipartImageHelper {

    fun buildImagePart(
        context: Context,
        uriString: String,
        fieldName: String = "image"
    ): Resource<MultipartBody.Part> {
        val localizedContext = ContextCompat.getContextForLanguage(context)
        return try {
            val uri = Uri.parse(uriString)
            val resolver = context.contentResolver
            val mimeType = resolver.getType(uri)

            var sizeBytes: Long? = null
            resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (idx >= 0 && !cursor.isNull(idx)) {
                        sizeBytes = cursor.getLong(idx)
                    }
                }
            }

            ImageUploadRules.validate(mimeType, sizeBytes)?.let { err ->
                return Resource.Error(ApiErrorStringResolver.resolveImageValidation(err, localizedContext))
            }

            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return Resource.Error(localizedContext.getString(R.string.error_image_read_failed))

            ImageUploadRules.validateBytes(mimeType, bytes.size)?.let { err ->
                return Resource.Error(ApiErrorStringResolver.resolveImageValidation(err, localizedContext))
            }

            val effectiveMime = mimeType ?: "image/jpeg"
            val ext = ImageUploadRules.fileExtensionForMime(effectiveMime)
            val requestBody = bytes.toRequestBody(effectiveMime.toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData(fieldName, "upload.$ext", requestBody)
            Resource.Success(part)
        } catch (_: Exception) {
            Resource.Error(localizedContext.getString(R.string.error_image_read_failed))
        }
    }
}
