package io.snapbug.sdk.reactnative

import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.modules.core.DeviceEventManagerModule
import io.snapbug.sdk.Snapbug
import io.snapbug.sdk.bridge.SnapbugBridgeConnectionListener
import io.snapbug.sdk.bridge.SnapbugBridgeMessageListener

class SnapbugReactNativeModule(
    private val reactContext: ReactApplicationContext
) : ReactContextBaseJavaModule(reactContext) {

    override fun getName(): String = "SnapbugReactNative"

    private var listenerCount = 0

    private val messageListener = SnapbugBridgeMessageListener { plugin, method, body ->
        val params = Arguments.createMap().apply {
            putString("type", "message")
            putString("plugin", plugin)
            putString("method", method)
            putString("body", body)
        }
        sendEvent("onSnapbugEvent", params)
    }

    private val connectionListener = SnapbugBridgeConnectionListener {
        val params = Arguments.createMap().apply {
            putString("type", "connected")
        }
        sendEvent("onSnapbugEvent", params)
    }

    @ReactMethod
    fun sendMessage(plugin: String, method: String, body: String) {
        try {
            Snapbug.instance?.sendPluginMessage(plugin, method, body)
        } catch (_: IllegalStateException) {
            // Snapbug not initialized
        }
    }

    @ReactMethod
    fun updateServerHost(host: String) {
        try {
            Snapbug.instance?.updateServerHost(host)
        } catch (_: IllegalStateException) {
            // Snapbug not initialized
        }
    }

    @ReactMethod(isBlockingSynchronousMethod = true)
    fun getServerAddress(): String? {
        return try {
            Snapbug.instance?.serverAddress
        } catch (_: IllegalStateException) {
            null
        }
    }

    @ReactMethod(isBlockingSynchronousMethod = true)
    fun isInitialized(): Boolean {
        return try {
            Snapbug.instance != null
        } catch (_: IllegalStateException) {
            false
        }
    }

    @ReactMethod
    fun addListener(eventName: String) {
        if (listenerCount == 0) {
            registerBridgeListeners()
        }
        listenerCount++
    }

    @ReactMethod
    fun removeListeners(count: Int) {
        listenerCount -= count
        if (listenerCount <= 0) {
            listenerCount = 0
            unregisterBridgeListeners()
        }
    }

    private fun registerBridgeListeners() {
        try {
            Snapbug.instance?.addBridgeMessageListener(messageListener)
            Snapbug.instance?.addBridgeConnectionListener(connectionListener)
        } catch (_: IllegalStateException) {
            // Snapbug not initialized
        }
    }

    private fun unregisterBridgeListeners() {
        try {
            Snapbug.instance?.removeBridgeMessageListener(messageListener)
            Snapbug.instance?.removeBridgeConnectionListener(connectionListener)
        } catch (_: IllegalStateException) {
            // Snapbug not initialized
        }
    }

    private fun sendEvent(eventName: String, params: com.facebook.react.bridge.WritableMap) {
        reactContext
            .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            .emit(eventName, params)
    }
}
