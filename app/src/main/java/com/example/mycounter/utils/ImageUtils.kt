package com.example.mycounter.utils

import android.graphics.*

fun getRoundedFullBitmap(src: Bitmap, width: Int, height: Int): Bitmap {
    val scale = maxOf(
        width.toFloat() / src.width,
        height.toFloat() / src.height
    )

    val scaledWidth = (src.width * scale).toInt()
    val scaledHeight = (src.height * scale).toInt()

    val scaledBitmap = Bitmap.createScaledBitmap(src, scaledWidth, scaledHeight, true)

    val x = (scaledWidth - width) / 2
    val y = (scaledHeight - height) / 2

    val croppedBitmap = Bitmap.createBitmap(
        scaledBitmap,
        x,
        y,
        width,
        height
    )

    val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val rect = Rect(0, 0, width, height)
    val rectF = RectF(rect)

    val radius = 40f

    canvas.drawRoundRect(rectF, radius, radius, paint)

    paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
    canvas.drawBitmap(croppedBitmap, rect, rect, paint)

    return output
}