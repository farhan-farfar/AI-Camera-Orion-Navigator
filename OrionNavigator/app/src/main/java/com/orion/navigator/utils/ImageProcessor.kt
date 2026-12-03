package com.orion.navigator.utils

import android.graphics.Bitmap
import android.graphics.Matrix

object ImageProcessor {

    fun resizeBitmap(bitmap: Bitmap, targetWidth: Int, targetHeight: Int): Bitmap {
        if (bitmap.width == targetWidth && bitmap.height == targetHeight) {
            return bitmap
        }
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }

    fun resizeProportionally(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val maxSide = maxOf(width, height)
        if (maxSide <= maxDimension && bitmap.config == Bitmap.Config.ARGB_8888) {
            return bitmap
        }
        val scale = if (maxSide > maxDimension) maxDimension.toFloat() / maxSide else 1f
        val newWidth = (width * scale).toInt().coerceAtLeast(1)
        val newHeight = (height * scale).toInt().coerceAtLeast(1)
        val scaled = if (newWidth != width || newHeight != height) {
            Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
        } else {
            bitmap
        }
        return if (scaled.config != Bitmap.Config.ARGB_8888) {
            val converted = scaled.copy(Bitmap.Config.ARGB_8888, false)
            if (scaled != bitmap) {
                recycleSafely(scaled)
            }
            converted
        } else {
            scaled
        }
    }

    fun rotateBitmap(bitmap: Bitmap, rotation: Int): Bitmap {
        if (rotation == 0) return bitmap
        val matrix = Matrix().apply {
            postRotate(rotation.toFloat())
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun recycleSafely(bitmap: Bitmap?) {
        if (bitmap != null && !bitmap.isRecycled) {
            bitmap.recycle()
        }
    }
}
