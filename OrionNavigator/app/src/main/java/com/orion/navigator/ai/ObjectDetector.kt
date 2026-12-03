package com.orion.navigator.ai

import android.content.Context
import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.RectF
import com.orion.navigator.utils.ImageProcessor

class ObjectDetector {

    companion object {
        private const val MODEL_DIR = "models"
        private const val MODEL_PARAM = "model.ncnn.param"
        private const val MODEL_BIN = "model.ncnn.bin"
        private const val INPUT_SIZE = 320

        private var isLibraryLoaded = false

        init {
            try {
                System.loadLibrary("orion_ncnn")
                isLibraryLoaded = true
            } catch (e: UnsatisfiedLinkError) {
                isLibraryLoaded = false
            }
        }

        val COCO_CLASSES = arrayOf(
            "person", "bicycle", "car", "motorcycle", "airplane",
            "bus", "train", "truck", "boat", "traffic light",
            "fire hydrant", "stop sign", "parking meter", "bench", "bird",
            "cat", "dog", "horse", "sheep", "cow",
            "elephant", "bear", "zebra", "giraffe", "backpack",
            "umbrella", "handbag", "tie", "suitcase", "frisbee",
            "skis", "snowboard", "sports ball", "kite", "baseball bat",
            "baseball glove", "skateboard", "surfboard", "tennis racket", "bottle",
            "wine glass", "cup", "fork", "knife", "spoon",
            "bowl", "banana", "apple", "sandwich", "orange",
            "broccoli", "carrot", "hot dog", "pizza", "donut",
            "cake", "chair", "couch", "potted plant", "bed",
            "dining table", "toilet", "tv", "laptop", "mouse",
            "remote", "keyboard", "cell phone", "microwave", "oven",
            "toaster", "sink", "refrigerator", "book", "clock",
            "vase", "scissors", "teddy bear", "hair drier", "toothbrush"
        )

        val INDONESIAN_NAMES = mapOf(
            "person" to "manusia",
            "bicycle" to "sepeda",
            "car" to "mobil",
            "motorcycle" to "sepeda motor",
            "airplane" to "pesawat terbang",
            "bus" to "bus",
            "train" to "kereta api",
            "truck" to "truk",
            "boat" to "perahu",
            "traffic light" to "lampu lalu lintas",
            "fire hydrant" to "hidran",
            "stop sign" to "rambu berhenti",
            "parking meter" to "meteran parkir",
            "bench" to "bangku",
            "bird" to "burung",
            "cat" to "kucing",
            "dog" to "anjing",
            "horse" to "kuda",
            "sheep" to "domba",
            "cow" to "sapi",
            "elephant" to "gajah",
            "bear" to "beruang",
            "zebra" to "zebra",
            "giraffe" to "jerapah",
            "backpack" to "tas ransel",
            "umbrella" to "payung",
            "handbag" to "tas tangan",
            "tie" to "dasi",
            "suitcase" to "koper",
            "frisbee" to "frisbee",
            "skis" to "alat ski",
            "snowboard" to "papan seluncur salju",
            "sports ball" to "bola",
            "kite" to "layang-layang",
            "baseball bat" to "tongkat bisbol",
            "baseball glove" to "sarung tangan bisbol",
            "skateboard" to "papan luncur",
            "surfboard" to "papan selancar",
            "tennis racket" to "raket tenis",
            "bottle" to "botol",
            "wine glass" to "gelas kaca",
            "cup" to "cangkir",
            "fork" to "garpu",
            "knife" to "pisau",
            "spoon" to "sendok",
            "bowl" to "mangkuk",
            "banana" to "pisang",
            "apple" to "apel",
            "sandwich" to "roti lapis",
            "orange" to "jeruk",
            "broccoli" to "brokoli",
            "carrot" to "wortel",
            "hot dog" to "hot dog",
            "pizza" to "pizza",
            "donut" to "donat",
            "cake" to "kue",
            "chair" to "kursi",
            "couch" to "sofa",
            "potted plant" to "tanaman pot",
            "bed" to "tempat tidur",
            "dining table" to "meja makan",
            "toilet" to "toilet",
            "tv" to "televisi",
            "laptop" to "laptop",
            "mouse" to "mouse komputer",
            "remote" to "remot kontrol",
            "keyboard" to "keyboard",
            "cell phone" to "ponsel",
            "microwave" to "microwave",
            "oven" to "oven",
            "toaster" to "pemanggang roti",
            "sink" to "wastafel",
            "refrigerator" to "kulkas",
            "book" to "buku",
            "clock" to "jam",
            "vase" to "vas bunga",
            "scissors" to "gunting",
            "teddy bear" to "boneka beruang",
            "hair drier" to "pengering rambut",
            "toothbrush" to "sikat gigi",
            "door" to "pintu"
        )

        fun getIndonesianName(englishName: String): String {
            return INDONESIAN_NAMES[englishName] ?: englishName
        }

        fun isNativeLibraryLoaded(): Boolean = isLibraryLoaded

        fun isModelAvailable(context: Context): Boolean {
            return try {
                val assets = context.assets.list(MODEL_DIR) ?: return false
                assets.contains(MODEL_PARAM) && assets.contains(MODEL_BIN)
            } catch (e: Exception) {
                false
            }
        }
    }

    @Volatile
    private var isInitialized = false

    fun isNativeLibraryLoaded(): Boolean = isLibraryLoaded

    fun isModelLoaded(): Boolean = isInitialized

    @Synchronized
    fun init(assetManager: AssetManager): Boolean {
        if (isInitialized) return true
        if (!isLibraryLoaded) return false
        return try {
            isInitialized = NativeInference.nativeInit(assetManager, MODEL_DIR)
            isInitialized
        } catch (e: Exception) {
            isInitialized = false
            false
        }
    }

    fun detect(bitmap: Bitmap, confidenceThreshold: Float = 0.45f): List<DetectionResult> {
        if (!isInitialized) return emptyList()

        val inputBitmap = ImageProcessor.resizeProportionally(bitmap, INPUT_SIZE)
        return try {
            val rawResults = NativeInference.nativeDetect(
                inputBitmap,
                inputBitmap.width,
                inputBitmap.height,
                confidenceThreshold
            ) ?: return emptyList()

            parseResults(rawResults, bitmap.width, bitmap.height, inputBitmap.width, inputBitmap.height)
                .sortedByDescending { it.confidence }
        } finally {
            if (inputBitmap != bitmap) {
                ImageProcessor.recycleSafely(inputBitmap)
            }
        }
    }

    private fun parseResults(
        rawResults: FloatArray,
        originalWidth: Int,
        originalHeight: Int,
        inputWidth: Int,
        inputHeight: Int
    ): List<DetectionResult> {
        val results = mutableListOf<DetectionResult>()
        val numDetections = rawResults.size / 6

        for (i in 0 until numDetections) {
            val offset = i * 6
            val x1 = rawResults[offset]
            val y1 = rawResults[offset + 1]
            val x2 = rawResults[offset + 2]
            val y2 = rawResults[offset + 3]
            val confidence = rawResults[offset + 4]
            val classId = rawResults[offset + 5].toInt()

            if (classId < 0 || classId >= COCO_CLASSES.size) continue

            val scaleX = originalWidth.toFloat() / inputWidth
            val scaleY = originalHeight.toFloat() / inputHeight

            val boundingBox = RectF(
                x1 * scaleX,
                y1 * scaleY,
                x2 * scaleX,
                y2 * scaleY
            )

            val label = COCO_CLASSES[classId]
            results.add(DetectionResult(label, confidence, boundingBox, classId))
        }

        return results
    }

    fun release() {
        if (isInitialized) {
            try {
                NativeInference.nativeRelease()
            } catch (_: Exception) {
            }
            isInitialized = false
        }
    }
}
