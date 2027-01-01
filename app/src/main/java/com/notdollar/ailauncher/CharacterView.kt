package com.notdollar.ailauncher

import android.content.Context
import android.graphics.*
import android.net.Uri
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import android.widget.VideoView
import kotlin.math.min

class CharacterView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {
    private var video: VideoView? = null
    private var placeholder: OrbView? = null
    fun start() {
        if (childCount > 0) { video?.start(); return }
        val id = resources.getIdentifier("character_loop", "raw", context.packageName)
        if (id != 0) {
            try {
                video = VideoView(context).also { v ->
                    addView(v, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
                    v.setVideoURI(Uri.parse("android.resource://${context.packageName}/$id"))
                    v.setOnPreparedListener { mp -> mp.isLooping = true; mp.setVolume(0f, 0f); v.start() }
                    v.setOnErrorListener { _, _, _ -> showOrb(); true }
                    v.start()
                }
            } catch (_: Exception) { showOrb() }
        } else showOrb()
    }
    private fun showOrb() {
        removeAllViews(); video = null
        placeholder = OrbView(context).also { addView(it, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)) }
    }
    override fun onAttachedToWindow() { super.onAttachedToWindow(); if (childCount > 0) video?.start() }
    override fun onDetachedFromWindow() { video?.pause(); super.onDetachedFromWindow() }

    private class OrbView(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var phase = 0f
        private val runner = object : Runnable { override fun run() { phase += .045f; invalidate(); postDelayed(this, 32) } }
        override fun onAttachedToWindow() { super.onAttachedToWindow(); post(runner) }
        override fun onDetachedFromWindow() { removeCallbacks(runner); super.onDetachedFromWindow() }
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val size = min(width, height).toFloat(); val cx = width / 2f; val cy = height / 2f
            val pulse = .91f + .08f * (1f + kotlin.math.sin(phase)) / 2f
            val radius = size * .28f * pulse
            paint.shader = RadialGradient(cx, cy, radius * 1.8f, intArrayOf(0x8857D8FF.toInt(), 0x443E68FF, Color.TRANSPARENT), floatArrayOf(0f, .55f, 1f), Shader.TileMode.CLAMP)
            canvas.drawCircle(cx, cy, radius * 1.8f, paint)
            paint.shader = RadialGradient(cx - radius * .25f, cy - radius * .3f, radius * 1.5f, intArrayOf(0xFFE5FCFF.toInt(), 0xFF74DDFE.toInt(), 0xFF706DFF.toInt()), null, Shader.TileMode.CLAMP)
            canvas.drawCircle(cx, cy, radius, paint); paint.shader = null
        }
    }
}
