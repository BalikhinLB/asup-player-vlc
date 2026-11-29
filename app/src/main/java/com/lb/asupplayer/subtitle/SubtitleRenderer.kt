package com.lb.asupplayer.subtitle

import android.text.Html
import android.widget.TextView
import androidx.core.view.isVisible

class SubtitleRenderer(private val view: TextView) {

    var activeTrack: SubtitleTrack? = null
        set(value) {
            if (field !== value) renderedStartMs = null
            field = value
        }
    var isHidden: Boolean = false
    private var renderedStartMs: Long? = null

    val visibleStartMs: Long?
        get() = renderedStartMs.takeIf { !isHidden && view.isVisible }

    fun onTimeChanged(timeMs: Long) {
        val entry = if (isHidden) null else activeTrack?.getActiveEntry(timeMs)
        renderedStartMs = entry?.startMs
        if (entry != null) {
            val text = SubtitleText.normalize(entry.text)
            view.text = Html.fromHtml(text.replace("\n", "<br>"), Html.FROM_HTML_MODE_LEGACY)
            view.isVisible = true
        } else {
            view.isVisible = false
        }
    }

    fun reset() {
        activeTrack = null
        isHidden = false
        view.isVisible = false
    }
}
