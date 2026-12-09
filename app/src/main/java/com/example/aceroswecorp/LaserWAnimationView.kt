package com.example.aceroswecorp

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import android.view.animation.PathInterpolator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class LaserWAnimationView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val wPath = Path().apply {
        moveTo(14f, 26f)
        lineTo(30f, 26f)
        lineTo(42f, 74f)
        lineTo(58f, 36f)
        lineTo(64f, 36f)
        lineTo(80f, 74f)
        lineTo(92f, 26f)
        lineTo(106f, 26f)
        lineTo(87f, 94f)
        lineTo(73f, 94f)
        lineTo(61f, 62f)
        lineTo(49f, 94f)
        lineTo(35f, 94f)
        close()
    }
    private val pathMeasure = PathMeasure(wPath, false)
    private val partialPath = Path()
    private val pathPosition = FloatArray(2)
    private val sparks = mutableListOf<Spark>()
    private var animator: ValueAnimator? = null
    private var elapsedMillis = 0f
    private var previousElapsedMillis = 0f

    var onTimelineProgress: ((Long) -> Unit)? = null

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = AMBER
    }
    private val fillGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(45, 255, 152, 0)
    }
    private val laserGlowPaint = strokePaint(Color.argb(55, 255, 152, 0), 11f)
    private val laserHighlightPaint = strokePaint(Color.argb(130, 255, 183, 77), 6.5f)
    private val laserPaint = strokePaint(AMBER, 3.6f)
    private val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val laserInterpolator = PathInterpolator(0.4f, 0f, 0.2f, 1f)

    fun startAnimation() {
        animator?.cancel()
        sparks.clear()
        elapsedMillis = 0f
        previousElapsedMillis = 0f

        animator = ValueAnimator.ofFloat(0f, TOTAL_DURATION_MILLIS.toFloat()).apply {
            duration = TOTAL_DURATION_MILLIS
            interpolator = LinearInterpolator()
            addUpdateListener { valueAnimator ->
                elapsedMillis = valueAnimator.animatedValue as Float
                updateSparks(elapsedMillis)
                onTimelineProgress?.invoke(elapsedMillis.toLong())
                invalidate()
            }
            start()
        }
    }

    fun cancelAnimation() {
        animator?.cancel()
        animator = null
        sparks.clear()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val stageSize = min(width, height).toFloat()
        if (stageSize <= 0f) return

        val logoSize = stageSize * LOGO_SIZE_RATIO
        val scale = logoSize / SVG_SIZE
        canvas.save()
        canvas.translate((width - logoSize) / 2f, (height - logoSize) / 2f)
        canvas.scale(scale, scale)

        drawSolidW(canvas)
        drawLaser(canvas)
        drawSparks(canvas)
        canvas.restore()
    }

    private fun drawSolidW(canvas: Canvas) {
        val progress = (
            (elapsedMillis - FILL_START_MILLIS) / FILL_DURATION_MILLIS
            ).coerceIn(0f, 1f)
        if (progress <= 0f) return

        val scale = when {
            progress < 0.6f -> 0.96f + 0.07f * progress / 0.6f
            else -> 1.03f - 0.03f * (progress - 0.6f) / 0.4f
        }
        fillPaint.alpha = (progress * 255).toInt()
        fillGlowPaint.alpha = (progress * 45).toInt()

        canvas.save()
        canvas.scale(scale, scale, SVG_SIZE / 2f, SVG_SIZE / 2f)
        canvas.drawPath(wPath, fillGlowPaint)
        canvas.drawPath(wPath, fillPaint)
        canvas.restore()
    }

    private fun drawLaser(canvas: Canvas) {
        val rawProgress = (elapsedMillis / LASER_DURATION_MILLIS).coerceIn(0f, 1f)
        if (rawProgress <= 0f) return

        partialPath.reset()
        val progress = laserInterpolator.getInterpolation(rawProgress)
        pathMeasure.getSegment(0f, pathMeasure.length * progress, partialPath, true)
        canvas.drawPath(partialPath, laserGlowPaint)
        canvas.drawPath(partialPath, laserHighlightPaint)
        canvas.drawPath(partialPath, laserPaint)
    }

    private fun drawSparks(canvas: Canvas) {
        sparks.forEach { spark ->
            sparkPaint.color = if (spark.life > 0.5f) BRIGHT_AMBER else AMBER
            sparkPaint.alpha = (spark.life * 255).toInt().coerceIn(0, 255)
            canvas.drawCircle(spark.x, spark.y, spark.size, sparkPaint)
        }
    }

    private fun updateSparks(currentMillis: Float) {
        val frameDelta = if (previousElapsedMillis == 0f) {
            1f
        } else {
            ((currentMillis - previousElapsedMillis) / FRAME_DURATION_MILLIS)
                .coerceIn(0f, MAX_FRAME_DELTA)
        }
        previousElapsedMillis = currentMillis

        if (currentMillis <= LASER_DURATION_MILLIS) {
            val progress = laserInterpolator.getInterpolation(
                (currentMillis / LASER_DURATION_MILLIS).coerceIn(0f, 1f)
            )
            pathMeasure.getPosTan(pathMeasure.length * progress, pathPosition, null)
            repeat(SPARKS_PER_FRAME) {
                sparks += createSpark(pathPosition[0], pathPosition[1])
            }
        }

        val iterator = sparks.iterator()
        while (iterator.hasNext()) {
            val spark = iterator.next()
            spark.x += spark.velocityX * frameDelta
            spark.y += spark.velocityY * frameDelta
            spark.velocityY += GRAVITY_PER_FRAME * frameDelta
            spark.life -= spark.decayPerFrame * frameDelta
            if (spark.life <= 0f) iterator.remove()
        }
    }

    private fun createSpark(x: Float, y: Float): Spark {
        val angle = (Random.nextFloat() - 0.5f) * PI.toFloat() * 1.4f - PI.toFloat() / 2f
        val speed = MIN_SPARK_SPEED + Random.nextFloat() * SPARK_SPEED_RANGE
        return Spark(
            x = x,
            y = y,
            velocityX = cos(angle) * speed,
            velocityY = sin(angle) * speed,
            life = 1f,
            decayPerFrame = MIN_SPARK_DECAY + Random.nextFloat() * SPARK_DECAY_RANGE,
            size = MIN_SPARK_SIZE + Random.nextFloat() * SPARK_SIZE_RANGE
        )
    }

    private fun strokePaint(color: Int, width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = width
        this.color = color
    }

    private data class Spark(
        var x: Float,
        var y: Float,
        var velocityX: Float,
        var velocityY: Float,
        var life: Float,
        val decayPerFrame: Float,
        val size: Float
    )

    private companion object {
        const val SVG_SIZE = 120f
        const val LOGO_SIZE_RATIO = 150f / 190f
        const val TOTAL_DURATION_MILLIS = 2500L
        const val LASER_DURATION_MILLIS = 1200f
        const val FILL_START_MILLIS = 1200f
        const val FILL_DURATION_MILLIS = 550f
        const val FRAME_DURATION_MILLIS = 1000f / 60f
        const val MAX_FRAME_DELTA = 3f
        const val SPARKS_PER_FRAME = 3
        const val GRAVITY_PER_FRAME = 0.14f
        const val MIN_SPARK_SPEED = 1.2f
        const val SPARK_SPEED_RANGE = 3.4f
        const val MIN_SPARK_DECAY = 0.035f
        const val SPARK_DECAY_RANGE = 0.03f
        const val MIN_SPARK_SIZE = 1.5f
        const val SPARK_SIZE_RANGE = 2.2f
        val AMBER = Color.rgb(255, 152, 0)
        val BRIGHT_AMBER = Color.rgb(255, 224, 130)
    }
}
