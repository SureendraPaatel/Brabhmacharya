package com.security.screen
import android.app.Activity
import android.view.WindowManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScreenSecurityManager @Inject constructor() {
    
    /**
     * Prevent screenshots and screen recording
     */
    fun enableScreenshotProtection(activity: Activity, enable: Boolean = true) {
        if (enable) {
            activity.window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
    
    /**
     * Hide app content in recent apps screen
     */
    fun hideInRecents(activity: Activity, hide: Boolean = true) {
        if (hide) {
            activity.window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}