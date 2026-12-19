package com.example.sporta.Profil

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.util.AtomicFile
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

object FotoProfil {
    private fun berkas(c: Context, id: String) = File(c.noBackupFilesDir, "avatar_$id.jpg")

    fun tampilkan(foto: ImageView, id: String) {
        // Inisial di bawah foto tetap terlihat jika belum ada foto atau berkas rusak.
        Glide.with(foto).load(berkas(foto.context, id).takeIf { it.exists() })
            .circleCrop().skipMemoryCache(true).diskCacheStrategy(DiskCacheStrategy.NONE).into(foto)
    }

    suspend fun simpan(c: Context, id: String, uri: Uri?) = withContext(Dispatchers.IO) {
        val file = berkas(c, id)
        if (uri == null) {
            if (file.exists() && !file.delete()) throw IOException()
            return@withContext
        }
        // Salinan kecil di direktori privat, tanpa izin permanen untuk galeri.
        val sumber = ImageDecoder.createSource(c.contentResolver, uri)
        val gambar = ImageDecoder.decodeBitmap(sumber) { decoder, info, _ ->
            val sisi = maxOf(info.size.width, info.size.height)
            decoder.setTargetSampleSize((sisi / 480).coerceAtLeast(1))
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
        val tujuan = AtomicFile(file)
        val aliran = tujuan.startWrite()
        try {
            if (!gambar.compress(Bitmap.CompressFormat.JPEG, 90, aliran)) throw IOException()
            tujuan.finishWrite(aliran)
        } catch (e: Exception) {
            tujuan.failWrite(aliran)
            throw e
        } finally {
            gambar.recycle()
        }
    }
}
