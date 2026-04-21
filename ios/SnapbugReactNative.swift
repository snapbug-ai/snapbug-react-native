import Foundation
import SnapbugDebugFeedback

@objc(SnapbugReactNative)
class SnapbugReactNative: RCTEventEmitter {

    private var hasListeners = false
    private var messageListenerRegistered = false

    override static func requiresMainQueueSetup() -> Bool {
        return false
    }

    override func supportedEvents() -> [String]! {
        return ["onSnapbugEvent"]
    }

    override func startObserving() {
        hasListeners = true
        registerBridgeListeners()
    }

    override func stopObserving() {
        hasListeners = false
    }

    // MARK: - Public API

    @objc
    func sendMessage(_ plugin: String, method: String, body: String) {
        snapbugInstance?.sendPluginMessage(plugin: plugin, method: method, body: body)
    }

    @objc
    func updateServerHost(_ host: String) {
        snapbugInstance?.updateServerHost(host: host)
    }

    @objc(getServerAddress:rejecter:)
    func getServerAddress(_ resolve: RCTPromiseResolveBlock, rejecter reject: RCTPromiseRejectBlock) {
        resolve(snapbugInstance?.serverAddress)
    }

    @objc(isInitialized:rejecter:)
    func isInitialized(_ resolve: RCTPromiseResolveBlock, rejecter reject: RCTPromiseRejectBlock) {
        resolve(snapbugInstance != nil)
    }

    // MARK: - Bridge Listeners

    private func registerBridgeListeners() {
        guard !messageListenerRegistered else { return }
        guard let snapbug = snapbugInstance else { return }

        snapbug.addBridgeMessageListener(listener: SnapbugBridgeMessageListenerWrapper { [weak self] plugin, method, body in
            guard self?.hasListeners == true else { return }
            self?.sendEvent(withName: "onSnapbugEvent", body: [
                "type": "message",
                "plugin": plugin,
                "method": method,
                "body": body,
            ])
        })

        snapbug.addBridgeConnectionListener(listener: SnapbugBridgeConnectionListenerWrapper { [weak self] in
            guard self?.hasListeners == true else { return }
            self?.sendEvent(withName: "onSnapbugEvent", body: [
                "type": "connected",
            ])
        })

        messageListenerRegistered = true
    }

    // MARK: - Helpers

    private var snapbugInstance: Snapbug? {
        return Snapbug.companion.instance
    }
}

// MARK: - Bridge Listener Wrappers

private class SnapbugBridgeMessageListenerWrapper: NSObject, SnapbugBridgeMessageListener {
    private let handler: (String, String, String) -> Void

    init(handler: @escaping (String, String, String) -> Void) {
        self.handler = handler
    }

    func onMessageReceived(plugin: String, method: String, body: String) {
        handler(plugin, method, body)
    }
}

private class SnapbugBridgeConnectionListenerWrapper: NSObject, SnapbugBridgeConnectionListener {
    private let handler: () -> Void

    init(handler: @escaping () -> Void) {
        self.handler = handler
    }

    func onConnected() {
        handler()
    }
}
