package com.windtrip.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 本地相册记忆墙存储与内存 LRU 缓存工具：
 * 1. 通过系统 Photo Picker 导入照片时压缩至合理分辨率（最长边 1280px）存入私有目录，零权限、永不失效。
 * 2. 使用 LruCache 缓存缩略图与原图，确保滚动列表时 120Hz 零掉帧。
 */
object PhotoStorageHelper {
  private const val PHOTOS_DIR = "trip_photos"
  private const val MAX_LONG_EDGE = 1280

  private val thumbCache = object : LruCache<String, ImageBitmap>(36) {}

  fun photoDir(context: Context): File {
    val dir = File(context.applicationContext.filesDir, PHOTOS_DIR)
    if (!dir.exists()) dir.mkdirs()
    return dir
  }

  fun resolveFile(context: Context, fileName: String): File {
    return File(photoDir(context), fileName)
  }

  suspend fun importFromUris(context: Context, uris: List<Uri>): List<String> = withContext(Dispatchers.IO) {
    val saved = mutableListOf<String>()
    val resolver = context.contentResolver
    val dir = photoDir(context)

    for (uri in uris) {
      runCatching {
        // 先读取边界以按比例降采样，防止 50MP 照片撑爆内存
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val srcW = bounds.outWidth
        val srcH = bounds.outHeight
        if (srcW <= 0 || srcH <= 0) return@runCatching

        var sample = 1
        while (maxOf(srcW / sample, srcH / sample) > MAX_LONG_EDGE * 2) {
          sample *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val rawBitmap = resolver.openInputStream(uri)?.use {
          BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: return@runCatching

        val finalBitmap = scaleDownIfNeeded(rawBitmap, MAX_LONG_EDGE)
        val fileName = "mem_${UUID.randomUUID().toString().take(12)}.jpg"
        val outFile = File(dir, fileName)
        FileOutputStream(outFile).use { fos ->
          finalBitmap.compress(Bitmap.CompressFormat.JPEG, 84, fos)
        }
        if (finalBitmap !== rawBitmap) {
          rawBitmap.recycle()
        }
        finalBitmap.recycle()
        saved += fileName
      }
    }
    saved
  }

  suspend fun loadImageBitmap(
    context: Context,
    fileName: String,
    reqWidth: Int = 420,
  ): ImageBitmap? {
    val cacheKey = "${fileName}_$reqWidth"
    thumbCache.get(cacheKey)?.let { return it }

    return withContext(Dispatchers.IO) {
      val file = resolveFile(context, fileName)
      if (!file.exists()) return@withContext null

      runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        var sample = 1
        while (bounds.outWidth / sample > reqWidth * 2 && bounds.outHeight / sample > reqWidth * 2) {
          sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return@runCatching null
        val img = bmp.asImageBitmap()
        thumbCache.put(cacheKey, img)
        img
      }.getOrNull()
    }
  }

  fun deletePhotoFile(context: Context, fileName: String) {
    runCatching {
      val file = resolveFile(context, fileName)
      if (file.exists()) file.delete()
    }
  }

  private fun scaleDownIfNeeded(bitmap: Bitmap, maxEdge: Int): Bitmap {
    val w = bitmap.width
    val h = bitmap.height
    val maxDim = maxOf(w, h)
    if (maxDim <= maxEdge) return bitmap
    val ratio = maxEdge.toFloat() / maxDim.toFloat()
    val newW = (w * ratio).toInt().coerceAtLeast(1)
    val newH = (h * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
  }
}
