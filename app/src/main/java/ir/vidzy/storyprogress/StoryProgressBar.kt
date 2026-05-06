package ir.vidzy.storyprogress

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.annotation.FloatRange
import ir.kidzyland.story.R

class StoryProgressBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0
) : View(context, attrs, defStyleAttr, defStyleRes) {

    companion object {
        private const val DEFAULT_STROKE_WIDTH: Float = 3F
        private const val DEFAULT_STROKE_COLOR: Int = 0xFFE6E9EE.toInt()      // خاکستری روشن
        private const val DEFAULT_PROGRESS_COLOR: Int = 0xFF366DFF.toInt()    // آبی پایه
    }

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var progressShader: Shader? = null

    private var strokeWidth: Float = 0F
    private var strokeColor: Int = 0
    private var progressColor: Int = 0
    private var stripeColor: Int = 0
    private var shaderColor: Int = 0xFF6690FF.toInt()

    private var progress: Float = 0F

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.VidzyProgressBar)

        strokeWidth = a.getDimension(
            R.styleable.VidzyProgressBar_pb_stroke_width,
            Utils.dp2px(context, DEFAULT_STROKE_WIDTH)
        )
        strokeColor = a.getColor(R.styleable.VidzyProgressBar_pb_stroke_color, DEFAULT_STROKE_COLOR)
        progressColor =
            a.getColor(R.styleable.VidzyProgressBar_pb_progress_color, DEFAULT_PROGRESS_COLOR)
        progress = a.getFloat(R.styleable.VidzyProgressBar_pb_progress, 0F).coerceIn(0f, 1f)

        a.recycle()

        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeWidth = strokeWidth
        strokePaint.color = strokeColor
        strokePaint.isAntiAlias = true

        // progressPaint will get a shader in onSizeChanged
        progressPaint.style = Paint.Style.FILL
        progressPaint.isAntiAlias = true

        // stripe color a bit darker than base progress color
        stripeColor = darkenColor(shaderColor, 1.0f)
    }

    private fun applyAlpha(color: Int, alphaFactor: Float): Int {
        val alpha = (Color.alpha(color) * alphaFactor).toInt().coerceIn(0, 255)
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // recreate shader whenever size changes (height matters for stripe look)
        createProgressShader(w, h)
    }

    private fun createProgressShader(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return

        // tile size based on height so stripes look proportional
        val tile = (h * 1.5f).toInt().coerceAtLeast(Utils.dp2px(context, 12f).toInt())

        val bmp = Bitmap.createBitmap(tile, tile, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // base background = progressColor
        canvas.drawColor(progressColor)

        // draw diagonal stripes by rotating canvas and drawing vertical bars
        val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stripeColor
            style = Paint.Style.FILL
        }

        canvas.save()
        canvas.rotate(-45f, tile / 2f, tile / 2f)

        val stripeWidth = tile / 3f
        var x = -tile.toFloat()
        while (x < tile * 2) {
            canvas.drawRect(x, -tile.toFloat(), x + stripeWidth, tile * 2f, stripePaint)
            x += stripeWidth * 2
        }
        canvas.restore()

        progressShader = BitmapShader(bmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        progressPaint.shader = progressShader
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val radius = height / 2f
        drawBackground(canvas, radius)
        drawProgress(canvas, radius)
        drawStroke(canvas, radius)
    }

    private fun drawBackground(canvas: Canvas, radius: Float) {
        val left = paddingStart + strokeWidth
        val top = strokeWidth
        val right = width - paddingEnd - strokeWidth
        val bottom = height - strokeWidth

        val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = 0xFFE0E0E0.toInt()
        }

        val rect = RectF(left, top, right, bottom)
        canvas.drawRoundRect(rect, radius, radius, backgroundPaint)
    }

    private fun drawStroke(canvas: Canvas, radius: Float) {
        val left = paddingStart + strokeWidth / 2f
        val top = strokeWidth / 2f
        val right = width - paddingEnd - strokeWidth / 2f
        val bottom = height - strokeWidth / 2f

        canvas.drawRoundRect(left, top, right, bottom, radius, radius, strokePaint)
    }

    //ltr
    private fun drawProgress(canvas: Canvas, radius: Float) {
        if (progress <= 0f) return

        val top = strokeWidth
        val bottom = height - strokeWidth

        val availableWidth = width - paddingStart - paddingEnd - strokeWidth * 2f

        val left = paddingStart + strokeWidth
        val right = left + availableWidth * progress

        val drawRight = if (right - left < radius * 2) left + radius * 2 else right

        val rect = RectF(left, top, drawRight, bottom)
        canvas.drawRoundRect(rect, radius, radius, progressPaint)
    }

    /*
   rtl
    private fun drawProgress(canvas: Canvas, radius: Float) {
        if (progress <= 0f) return

        val top = strokeWidth
        val bottom = height - strokeWidth
        val availableWidth = width - paddingStart - paddingEnd - strokeWidth * 2f
        val right = width - paddingEnd - strokeWidth
        val left = right - availableWidth * progress

        val drawLeft = if (right - left < radius * 2) right - radius * 2 else left

        val rect = RectF(drawLeft, top, right, bottom)
        canvas.drawRoundRect(rect, radius, radius, progressPaint)
    }*/

    fun getProgress(): Float = progress

    fun setProgress(@FloatRange(from = 0.0, to = 1.0) progress: Float) {
        this.progress = progress.coerceIn(0f, 1f)
        invalidate()
    }

    fun setSmoothProgress(@FloatRange(from = 0.0, to = 1.0) target: Float, duration: Long = 1000) {
        val valueAnimator =
            ValueAnimator.ofFloat(this.progress, target.coerceIn(0f, 1f)).setDuration(duration)
        valueAnimator.addUpdateListener { animation ->
            setProgress(animation.animatedValue as Float)
        }
        valueAnimator.start()
    }

    private fun darkenColor(color: Int, factor: Float): Int {
        val a = Color.alpha(color)
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.argb(a, r, g, b)
    }
}

/** Usage

<ir.vidzy.vidzyprogress.StoryProgressBar
android:id="@+id/progressBar"
android:layout_width="match_parent"
android:layout_height="20dp"
app:pb_stroke_width="3dp"
app:pb_stroke_color="#FFDAE1FE"
app:pb_progress_color="#FF6087DB"
app:pb_progress="0.5" />

fun getProgress(): Float
fun setProgress(@FloatRange(from = 0.0, to = 1.0) progress: Float)
fun setSmoothProgress(@FloatRange(from = 0.0, to = 1.0) progress: Float, duration: Long = 1000)

 */
