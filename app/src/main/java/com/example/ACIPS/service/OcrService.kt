package com.example.acips.service

import android.net.Uri
import com.example.acips.core.util.ImageOptimizer
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OcrService @Inject constructor(
    private val imageOptimizer: ImageOptimizer
) {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun extractText(uri: Uri, context: android.content.Context): String {
        var bitmap: android.graphics.Bitmap? = null
        return try {
            bitmap = imageOptimizer.loadOptimizedBitmap(context, uri)
            val image = InputImage.fromBitmap(bitmap, 0)
            val result = Tasks.await(recognizer.process(image))
            result.text
        } catch (e: Exception) {
            ""
        } finally {
            bitmap?.recycle()
        }
    }

    fun extractCurp(text: String): String? {
        val pattern = Regex("[A-Z]{4}\\d{6}[HM][A-Z]{5}[A-Z0-9]\\d")
        return pattern.find(text.uppercase())?.value
    }

    fun extractBirthDate(text: String): String? {
        val pattern = Regex("""\b(0?[1-9]|[12]\d|3[01])[\/\-](0?[1-9]|1[0-2])[\/\-](19|20)\d{2}\b""")
        return pattern.find(text)?.value
    }

    fun extractName(text: String): String? {
        val pattern = Regex("""\b[A-ZÁÉÍÓÚÑ]{2,}(?:\s[A-ZÁÉÍÓÚÑ]{2,}){1,3}\b""")
        return pattern.find(text.uppercase())?.value
    }

    fun extractClaveElector(text: String): String? {
        val pattern = Regex("[A-Z]{6}\\d{8}[HM]\\d{3}")
        return pattern.find(text.uppercase())?.value
    }
}
