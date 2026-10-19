package com.lb.asupplayer.subtitle

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.util.AttributeSet
import android.widget.TextView

/**
 * TextView that draws a crisp outline around glyphs: a stroke pass first, then the normal fill on top.
 * The color filter forces the outline color even over spans like `<font color>`.
 */
class OutlinedTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : TextView(context, attrs, defStyleAttr) {

    /** Visible outline thickness outside the glyph, in pixels. */
    var outlineWidth: Float = 2f * resources.displayMetrics.density
        set(value) {
            field = value
            invalidate()
        }

    var outlineColor: Int = Color.BLACK
        set(value) {
            field = value
            outlineFilter = PorterDuffColorFilter(value, PorterDuff.Mode.SRC_IN)
            invalidate()
        }

    private var outlineFilter = PorterDuffColorFilter(outlineColor, PorterDuff.Mode.SRC_IN)

    override fun onDraw(canvas: Canvas) {
        if (outlineWidth <= 0f) {
            super.onDraw(canvas)
            return
        }

        val paint = paint
        val oldStyle = paint.style
        val oldStrokeWidth = paint.strokeWidth
        val oldStrokeJoin = paint.strokeJoin
        val oldColorFilter = paint.colorFilter

        // The stroke is centered on the glyph contour, so double it to get outlineWidth outside.
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = outlineWidth * 2f
        paint.strokeJoin = Paint.Join.ROUND
        paint.colorFilter = outlineFilter
        super.onDraw(canvas)

        paint.style = oldStyle
        paint.strokeWidth = oldStrokeWidth
        paint.strokeJoin = oldStrokeJoin
        paint.colorFilter = oldColorFilter
        super.onDraw(canvas)
    }
}
