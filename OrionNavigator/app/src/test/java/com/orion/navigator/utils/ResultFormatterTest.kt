package com.orion.navigator.utils

import android.graphics.RectF
import com.orion.navigator.ai.DetectionResult
import com.orion.navigator.ai.ObjectDetector
import org.junit.Assert.assertEquals
import org.junit.Test

class ResultFormatterTest {

    @Test
    fun formatResults_emptyList_returnsFallbackMessage() {
        val text = ResultFormatter.formatResults(emptyList())
        assertEquals(
            "Maaf, saya belum dapat mengenali objek pada gambar. Silakan coba mengambil gambar kembali.",
            text
        )
    }

    @Test
    fun formatResults_singleChair_returnsSingleIndonesianSentence() {
        val results = listOf(
            DetectionResult("chair", 0.94f, RectF(0f, 0f, 100f, 100f), 56)
        )
        val text = ResultFormatter.formatResults(results)
        assertEquals("Saya mendeteksi sebuah kursi di depan kamera.", text)
    }

    @Test
    fun formatResults_multipleObjects_returnsGroupedIndonesianSentence() {
        val results = listOf(
            DetectionResult("chair", 0.90f, RectF(0f, 0f, 50f, 50f), 56),
            DetectionResult("dining table", 0.85f, RectF(10f, 10f, 80f, 80f), 60),
            DetectionResult("bottle", 0.80f, RectF(20f, 20f, 40f, 40f), 39)
        )
        val text = ResultFormatter.formatResults(results)
        assertEquals(
            "Saya mendeteksi 3 objek. Terdapat satu kursi, satu meja makan, dan satu botol.",
            text
        )
    }

    @Test
    fun indonesianMapping_coversAllCocoClasses() {
        for (cocoClass in ObjectDetector.COCO_CLASSES) {
            val mapped = ObjectDetector.getIndonesianName(cocoClass)
            assert(mapped.isNotBlank())
        }
    }
}
