package com.chaitu.cdinventory.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class OcrReader {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    suspend fun read(context: Context, uri: Uri): String = suspendCancellableCoroutine { cont ->
        try {
            recognizer.process(InputImage.fromFilePath(context, uri))
                .addOnSuccessListener { if (cont.isActive) cont.resume(it.text) }
                .addOnFailureListener { if (cont.isActive) cont.resumeWithException(it) }
        } catch (e: Exception) { if (cont.isActive) cont.resumeWithException(e) }
    }
    fun close() = recognizer.close()
}
