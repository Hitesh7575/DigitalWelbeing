package com.example.digitwellbeing

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button

class MyAccessibilityService : AccessibilityService() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var currentPackage: String? = null
    private var isHandlerStarted = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        Log.d("ACCESS_SERVICE", "Event: ${event?.packageName}")

        val pkg = event?.packageName?.toString() ?: return

        currentPackage = pkg

        // 🔥 Start handler here (ONLY ONCE)
        if (!isHandlerStarted) {
            isHandlerStarted = true
            handler.post(runnable)
        }

        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event?.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {

            currentPackage = event.packageName?.toString()
        }
    }

    override fun onInterrupt() {
        TODO("Not yet implemented")
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("ACCESS_SERVICE", "Service Connected ✅")
        handler.post(runnable)
    }

    private val handler = Handler(Looper.getMainLooper())

    private val runnable = object : Runnable {
        override fun run() {

            currentPackage?.let { packageName ->

                if (packageName == this@MyAccessibilityService.packageName) return

                val pref = getSharedPreferences("app_limits", MODE_PRIVATE)
                val endTime = pref.getLong(packageName, 0)

                if (endTime > 0 && System.currentTimeMillis() > endTime) {
                    showOverlay()
                }
            }

            handler.postDelayed(this, 1000) // every 1 sec
        }
    }


    private fun showOverlay() {
        Log.d("BLOCK_CHECK", "LIMIT EXCEEDED 🚫")

        if (overlayView != null) return

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val inflater = LayoutInflater.from(this)
        overlayView = inflater.inflate(R.layout.overlay_block, null)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            0,
            PixelFormat.TRANSLUCENT
        )

        windowManager?.addView(overlayView, params)

        overlayView?.findViewById<Button>(R.id.btnClose)?.setOnClickListener {
            removeOverlay()
        }
    }

    private fun removeOverlay() {
        if (overlayView != null) {
            windowManager?.removeView(overlayView)
            overlayView = null
        }
    }
}