package com.snapbugrnexample

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.facebook.react.PackageList
import com.facebook.react.ReactApplication
import com.facebook.react.ReactHost
import com.facebook.react.ReactNativeApplicationEntryPoint.loadReactNative
import com.facebook.react.defaults.DefaultReactHost.getDefaultReactHost
import io.snapbug.sdk.SnapbugContext
import io.snapbug.sdk.plugins.analytics.SnapbugAnalytics
import io.snapbug.sdk.plugins.crashreporter.SnapbugCrashReporter
import io.snapbug.sdk.plugins.device.SnapbugDevice
import io.snapbug.sdk.network.core.SnapbugNetwork
import io.snapbug.sdk.plugins.debugfeedback.SnapbugDebugFeedback
import io.snapbug.sdk.debugfeedback.SnapbugDebugFeedbackSdk
import io.snapbug.sdk.debugfeedback.DebugFeedbackConfig
import io.snapbug.sdk.startSnapbug

class MainApplication : Application(), ReactApplication {

    override val reactHost: ReactHost by lazy {
        getDefaultReactHost(
            context = applicationContext,
            packageList = PackageList(this).packages,
        )
    }

    override fun onCreate() {
        super.onCreate()
        loadReactNative(this)

        // Initialize Snapbug SDK
        startSnapbug(SnapbugContext(this)) {
            install(SnapbugAnalytics)
            install(SnapbugNetwork)
            install(SnapbugCrashReporter) {
                catchFatalErrors = true
            }
            install(SnapbugDevice)
            install(SnapbugDebugFeedback)
        }

        // Start the debug feedback FAB overlay.
        // Uses onActivityResumed so the FAB starts reliably on:
        // - cold start (first launch)
        // - warm start (process alive, icon tap brings activity to foreground)
        // - return from overlay permission settings screen
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            private var sdkInitialized = false

            override fun onActivityResumed(activity: Activity) {
                if (activity !is MainActivity) return

                if (!sdkInitialized) {
                    sdkInitialized = true
                    SnapbugDebugFeedbackSdk.init(
                        activity,
                        DebugFeedbackConfig(
                            enabled = true,
                            screenNameProvider = { "ReactNative" },
                            collectTimeline = true,
                            appVersion = "1.0.0",
                        )
                    )
                }
                // Always try to start — SDK internally checks permission
                // and deduplicates if already running
                SnapbugDebugFeedbackSdk.startOverlay(activity)
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }
}
