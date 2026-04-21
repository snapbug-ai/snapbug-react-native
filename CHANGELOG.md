# Changelog

All notable changes to the Snapbug React Native SDK will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.4.0] - 2025-01-20

### Added
- `SnapbugCrashReporter` plugin with automatic uncaught JS exception capture
- `catchFatalErrors` option to catch fatal errors via React Native's global error handler
- `SnapbugCrashReporter.reportError()` static method for manual error reporting
- `SnapbugAnalytics` plugin with `AnalyticsBuilder` for forwarding analytics events
- `Snapbug.analytics(tableId)` convenience method for building analytics events
- `Snapbug.getPlugin()` to retrieve registered plugin instances by class
- `Snapbug.updateServerHost()` to change the Desktop server address at runtime
- iOS support via vendored XCFramework (podspec)

### Changed
- Upgraded native Android SDK dependency to `io.snapbug.sdk:snapbug-android:1.4.0`
- Compile SDK bumped to 36, min SDK 24
- iOS minimum deployment target set to 15.0

## [1.0.0] - 2024-09-01

### Added
- Initial release of the Snapbug React Native SDK
- `Snapbug.start()` / `Snapbug.stop()` lifecycle management
- `SnapbugNetwork` plugin for HTTP request/response logging
- `patchFetch()` / `unpatchFetch()` for automatic global fetch interception
- Manual `logRequest()` / `logResponse()` methods on `SnapbugNetwork`
- TurboModule-based native bridge for Android
- WebSocket communication with Snapbug Desktop (port 9023)
- `SnapbugPlugin` base class for building custom plugins

[1.4.0]: https://github.com/nicemak/Snapbug/compare/v1.0.0...v1.4.0
[1.0.0]: https://github.com/nicemak/Snapbug/releases/tag/v1.0.0
