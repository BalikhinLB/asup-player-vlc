package com.lb.asupplayer.subtitle

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.CharacterStyle
import android.text.style.MetricAffectingSpan
import android.util.AttributeSet
import android.widget.TextView

/**
 * TextView that draws a crisp outline around glyphs. The outline is a separate [StaticLayout]
 * with its own stroke paint, drawn under the regular text; the TextView's own paint is untouched.
 */
class OutlinedTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : TextView(context, attrs, defStyleAttr) {

    /** Visible outline thickness outside the glyph, in pixels. */
    var outlineWidth: Float = 1.5f * resources.displayMetrics.density
        set(value) {
            field = value
            outlineLayout = null
            invalidate()
        }

    var outlineColor: Int = Color.BLACK
        set(value) {
            field = value
            outlineLayout = null
            invalidate()
        }

    private val outlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private var outlineLayout: StaticLayout? = null
    private var outlineSource: Layout? = null
    private var outlineText: CharSequence? = null
    private var outlineTextSize = 0f

    override fun onDraw(canvas: Canvas) {
        val layout = layout
        if (outlineWidth > 0f && layout != null && !text.isNullOrEmpty()) {
            canvas.save()
            canvas.translate(totalPaddingLeft.toFloat(), totalPaddingTop.toFloat())
            obtainOutlineLayout(layout).draw(canvas)
            canvas.restore()
        }
        super.onDraw(canvas)
    }

    private fun obtainOutlineLayout(source: Layout): StaticLayout {
        // BoringLayout instances can be reused for new text, so key on the text too.
        outlineLayout?.takeIf {
            outlineSource === source && outlineText === source.text &&
                outlineTextSize == paint.textSize && it.width == source.width
        }?.let { return it }

        outlinePaint.set(paint)
        outlinePaint.style = Paint.Style.STROKE
        // The stroke is centered on the glyph contour, so double it to get outlineWidth outside.
        outlinePaint.strokeWidth = outlineWidth * 2f
        outlinePaint.strokeJoin = Paint.Join.ROUND
        outlinePaint.color = outlineColor
        outlinePaint.clearShadowLayer()

        val text = source.text
        return StaticLayout.Builder.obtain(stripColorSpans(text), 0, text.length, outlinePaint, source.width)
            .setAlignment(source.alignment)
            .setLineSpacing(lineSpacingExtra, lineSpacingMultiplier)
            .setIncludePad(includeFontPadding)
            .setBreakStrategy(breakStrategy)
            .setHyphenationFrequency(hyphenationFrequency)
            .setTextDirection(textDirectionHeuristic)
            .build()
            .also {
                outlineLayout = it
                outlineSource = source
                outlineText = text
                outlineTextSize = paint.textSize
            }
    }

    /** Keeps spans that change glyph shapes (bold, italic) and drops ones that recolor text. */
    private fun stripColorSpans(text: CharSequence): CharSequence {
        if (text !is Spanned) return text
        val copy = SpannableString(text)
        copy.getSpans(0, copy.length, CharacterStyle::class.java)
            .filter { it !is MetricAffectingSpan }
            .forEach { copy.removeSpan(it) }
        return copy
    }
}
