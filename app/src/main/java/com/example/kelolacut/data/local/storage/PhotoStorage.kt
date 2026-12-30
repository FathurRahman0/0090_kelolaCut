package com.example.kelolacut.data.local.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Menyimpan dan membaca foto karyawan di penyimpanan internal aplikasi (Local File Storage).
// Foto dipilih dari galeri, dikecilkan, lalu disalin ke folder aplikasi.
// Yang dikirim ke server hanya alamat filenya.
class PhotoStorage(context: Context) {

    private val appContext = context.applicationContext
    private val photoDir = File(appContext.filesDir, PHOTO_FOLDER)

    // Mengembalikan alamat file ("file:///...") atau null jika gagal
    suspend fun savePhoto(source: Uri): String? = withContext(Dispatchers.IO) {
        try {
            photoDir.mkdirs()
            val bitmap = decodeScaled(source) ?: return@withContext null
            val target = File(photoDir, "${UUID.randomUUID()}.$FILE_EXTENSION")

            FileOutputStream(target).use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
            }
            bitmap.recycle()
            Uri.fromFile(target).toString()
        } catch (e: Exception) {
            null
        }
    }

    // Menghapus file foto lama (alamat berbentuk "file:///...")
    suspend fun deletePhoto(path: String?) = withContext(Dispatchers.IO) {
        val file = path?.let { Uri.parse(it).path }?.let { File(it) }
        if (file != null && file.exists() && file.parentFile == photoDir) {
            file.delete()
        }
    }

    // Membaca gambar dengan ukuran yang diperkecil agar file tidak terlalu besar
    private fun decodeScaled(source: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        appContext.contentResolver.openInputStream(source)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }

        var sample = 1
        while (bounds.outWidth / sample > MAX_DIMENSION || bounds.outHeight / sample > MAX_DIMENSION) {
            sample *= SAMPLE_STEP
        }

        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return appContext.contentResolver.openInputStream(source)?.use {
            BitmapFactory.decodeStream(it, null, options)
        }
    }

    private companion object {
        const val PHOTO_FOLDER = "barber_photos"
        const val FILE_EXTENSION = "jpg"
        const val JPEG_QUALITY = 85
        const val MAX_DIMENSION = 1024
        const val SAMPLE_STEP = 2
    }
}
