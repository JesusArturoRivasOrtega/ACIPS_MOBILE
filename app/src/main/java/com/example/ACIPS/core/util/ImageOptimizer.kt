package com.example.acips.core.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

data class OptimizedImage(
    val bytes: ByteArray,
    val mimeType: String
)

@Singleton
class ImageOptimizer @Inject constructor() {

    fun loadOptimizedBitmap(
        context: Context,
        uri: Uri,
        maxDimension: Int = 1280
    ): Bitmap {
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        openInputStream(context, uri).use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IOException("No se pudo leer la imagen capturada")
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val bitmap = openInputStream(context, uri).use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: throw IOException("No se pudo decodificar la imagen")

        val rotatedBitmap = rotateIfNeeded(context, uri, bitmap)
        return scaleDownIfNeeded(rotatedBitmap, maxDimension)
    }

    fun optimizeForUpload(
        context: Context,
        uri: Uri,
        maxDimension: Int = 1600,
        jpegQuality: Int = 84
    ): OptimizedImage {
        val bitmap = loadOptimizedBitmap(context, uri, maxDimension)
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality, outputStream)
        bitmap.recycle()

        return OptimizedImage(
            bytes = outputStream.toByteArray(),
            mimeType = "image/jpeg"
        )
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDimension: Int): Int {
        var sampleSize = 1
        val largestSide = max(width, height)

        while (largestSide / sampleSize > maxDimension * 2) {
            sampleSize *= 2
        }

        return sampleSize
    }

    private fun rotateIfNeeded(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val rotation = openInputStream(context, uri).use { stream ->
            when (
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            ) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        }

        if (rotation == 0f) {
            return bitmap
        }

        val matrix = Matrix().apply {
            postRotate(rotation)
        }

        val rotatedBitmap = Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true
        )

        if (rotatedBitmap != bitmap) {
            bitmap.recycle()
        }

        return rotatedBitmap
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val largestSide = max(bitmap.width, bitmap.height)
        if (largestSide <= maxDimension) {
            return bitmap
        }

        val scale = maxDimension.toFloat() / largestSide.toFloat()
        val scaledBitmap = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).toInt(),
            (bitmap.height * scale).toInt(),
            true
        )

        if (scaledBitmap != bitmap) {
            bitmap.recycle()
        }

        return scaledBitmap
    }

    private fun openInputStream(context: Context, uri: Uri): InputStream {
        return when (uri.scheme?.lowercase()) {
            "file" -> {
                val path = uri.path ?: throw IOException("No se encontro la ruta de la imagen")
                FileInputStream(File(path))
            }
            else -> context.contentResolver.openInputStream(uri)
                ?: throw IOException("No se pudo abrir la imagen")
        }
    }
}
