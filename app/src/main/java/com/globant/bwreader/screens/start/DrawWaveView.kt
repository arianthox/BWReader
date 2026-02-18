package com.globant.bwreader.screens.start

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color.GREEN
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Paint.DITHER_FLAG
import android.graphics.PorterDuff.Mode.CLEAR
import android.graphics.PorterDuffXfermode
import android.graphics.PorterDuff.Mode.SRC
import android.util.AttributeSet
import android.view.View

class DrawWaveView : View {
    private var path = Path()
    private var paint = Paint(DITHER_FLAG)
    private lateinit var cacheBitmap: Bitmap
    private var cacheCanvas = Canvas()
    private var bmpPaint = Paint()
    private var maxPoint = 0
    private var currentPoint = 0
    private var maxValue = 0
    private var minValue = 0
    private var posX = 0f
    private var posY = 0f
    private var prex = 0f
    private var prey = 0f
    private var mBottom = 0
    private var mHeight = 0
    private var mLeft = 0
    private var mWidth = 0
    private var mPixPerHeight = 0f
    private var mPixPerWidth = 0f
    private var isReady = false

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)

    fun setValue(maxPoint: Int, maxValue: Int, minValue: Int) {
        this.maxPoint = maxPoint
        this.maxValue = maxValue
        this.minValue = minValue
    }

    private fun initView() {
        mBottom = bottom
        mWidth = width
        mLeft = left
        mHeight = height

        mPixPerHeight = mHeight.toFloat() / (maxValue - minValue)
        mPixPerWidth = mWidth.toFloat() / maxPoint

        cacheBitmap = Bitmap.createBitmap(mWidth, mHeight, Bitmap.Config.ARGB_8888)
        cacheCanvas.setBitmap(cacheBitmap)

        paint.color = GREEN
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        paint.isAntiAlias = true
        paint.isDither = true
        currentPoint = 0
    }

    private fun clear() {
        val clearPaint = Paint()
        clearPaint.xfermode = PorterDuffXfermode(CLEAR)
        cacheCanvas.drawPaint(clearPaint)
        clearPaint.xfermode = PorterDuffXfermode(SRC)
        currentPoint = 0
        path.reset()

        invalidate()
    }

    fun updateData(data: Int) {
        if (isReady) {
            posY = translateData2Y(data)
            posX = translatePoint2X(currentPoint)
            when (currentPoint) {
                0 -> {
                    path.moveTo(posX, posY)
                    currentPoint++
                    prex = posX
                    prey = posY
                }
                maxPoint -> {
                    cacheCanvas.drawPath(path, paint)
                    currentPoint = 0
                }
                else -> {
                    path.quadTo(prex, prey, posX, posY)
                    currentPoint++
                    prex = posX
                    prey = posY
                }
            }
            invalidate()
            if (currentPoint == 0) {
                clear()
            }
        }
    }

    /**
     * y = top + height - (data -minValue) * height/(2*maxValue)
     * @param data
     * @return
     */
    private fun translateData2Y(data: Int): Float {
        return mBottom.toFloat() - (data - minValue) * mPixPerHeight
    }

    /**
     * x = mLeft + mWidth/
     * @param point
     * @return
     */
    private fun translatePoint2X(point: Int): Float {
        return mLeft.toFloat() + point * mPixPerWidth
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawBitmap(cacheBitmap, 0f, 0f, bmpPaint)
        canvas.drawPath(path, paint)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        isReady = false
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isReady = false
    }

    override fun onLayout(
        changed: Boolean, left: Int, top: Int, right: Int, bottom: Int
    ) {
        super.onLayout(changed, left, top, right, bottom)
        if (!isReady) {
            initView()
            isReady = true
        }
    }
}