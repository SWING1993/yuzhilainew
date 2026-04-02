package com.sharker.util

import android.content.Context
import android.graphics.*
import androidx.core.content.ContextCompat
import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation
import com.sharker.R
import java.security.MessageDigest
import kotlin.math.min

class CircleWithBorder(context: Context) : BitmapTransformation() {
    //    private var mBorderPaint: Paint = Paint()
//    private var mBorderWidth = borderWidth.toFloat()
//    private var labelText: String? = null
//    private var labelTextSize: Float = 0F
//    private var labelTextColor: Int = 0
//    private var labelBackground: Int = 0
//
//    fun setText(
//        label: String,
//        size: Float,
//        color: Int,
//        background: Int
//    ) {
//        labelText = label
//        labelTextSize = size
//        labelTextColor = color
//        labelBackground = background
//    }
//
//    init {
//        mBorderPaint = Paint()
//        mBorderPaint.isAntiAlias = true
//        mBorderPaint.color = borderColor
//        mBorderPaint.style = Paint.Style.STROKE
//        mBorderPaint.strokeWidth = mBorderWidth
//    }
//
//    override fun updateDiskCacheKey(messageDigest: MessageDigest) = Unit
//
//    override fun transform(
//        pool: BitmapPool,
//        toTransform: Bitmap,
//        outWidth: Int,
//        outHeight: Int
//    ): Bitmap {
//        val bitmap = super.transform(pool, toTransform, outWidth, outHeight)
//        return borderAndLabel(bitmap, outWidth, outHeight)
//    }
//
//    private fun borderAndLabel(bitmap: Bitmap, outWidth: Int, outHeight: Int): Bitmap {
//        val canvas = Canvas(bitmap)
//        val rPoint = min(outWidth, outHeight) / 2F
//        val borderRadius = rPoint - mBorderWidth / 2
//        canvas.drawCircle(rPoint, rPoint, borderRadius, mBorderPaint)
//        if (!labelText.isNullOrEmpty()) {
//            mBorderPaint.reset()
//            mBorderPaint.isAntiAlias = true
//            mBorderPaint.color = labelBackground
//            mBorderPaint.style = Paint.Style.FILL
//            val rectF = RectF(
//                mBorderWidth,
//                mBorderWidth,
//                rPoint * 2 - mBorderWidth,
//                rPoint * 2 - mBorderWidth
//            )
//            canvas.drawArc(rectF, 20F, 140F, false, mBorderPaint)
//            mBorderPaint.reset()
//            mBorderPaint.isAntiAlias = true
//            mBorderPaint.color = labelTextColor
//            mBorderPaint.textSize = labelTextSize
//            val rect = Rect()
//            mBorderPaint.getTextBounds(labelText!!, 0, labelText!!.length, rect)
//            canvas.drawText(
//                labelText!!,
//                (rPoint * 2 - rect.right) / 2F,
//                (3.5F * rPoint - rect.bottom) / 2F,
//                mBorderPaint
//            )
//        }
//        return bitmap
//    }
    private val VERSION: Int = 1
    private val ID = "com.sharker.glide.MaskTransform.$VERSION"
    private val ID_BYTES = ID.toByteArray(CHARSET)
    private val mask = ContextCompat.getDrawable(context, R.drawable.ic_admin)
    private val sMaskingPaint by lazy {
        Paint().apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OVER)
        }
    }

    override fun updateDiskCacheKey(messageDigest: MessageDigest) {
        messageDigest.update(ID_BYTES)
    }

    override fun equals(other: Any?): Boolean {
        return other is CircleWithBorder
    }

    override fun hashCode(): Int {
        return ID.hashCode()
    }

    override fun transform(
        pool: BitmapPool,
        toTransform: Bitmap,
        outWidth: Int,
        outHeight: Int
    ): Bitmap {
        val destMinEdge: Int = min(outWidth, outHeight)
        val result: Bitmap = pool[destMinEdge, destMinEdge, Bitmap.Config.ARGB_8888]
        Canvas(result).run {
            mask?.setBounds(0, 0, destMinEdge, destMinEdge)
            mask?.draw(this)
            drawBitmap(toTransform, 0f, 0f, sMaskingPaint)
        }
        return result
    }
}