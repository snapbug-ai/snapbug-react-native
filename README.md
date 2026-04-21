# Snapbug React Native SDK

[![npm version](https://img.shields.io/npm/v/snapbug-react-native.svg)](https://www.npmjs.com/package/snapbug-react-native)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![React Native](https://img.shields.io/badge/React%20Native-%3E%3D0.73.0-61dafb.svg)](https://reactnative.dev/)

Debug inspection SDK for React Native apps. Inspect network requests, analytics events, crashes, and more in real time with the [Snapbug Desktop](https://snapbug.ai) app.

## Features

- **Network Inspector** -- Automatic `fetch` interception with request/response logging
- **Analytics** -- Forward analytics events from any provider (Firebase, Amplitude, etc.) for inspection
- **Crash Reporter** -- Capture uncaught JS exceptions and send them to Snapbug Desktop

## Installation

```bash
npm install snapbug-react-native
# or
yarn add snapbug-react-native
```

### iOS

```bash
cd ios && pod install
```

### Android

No additional steps -- the native module auto-links via React Native CLI.

## Quick Start

Initialize the SDK as early as possible in your app (e.g., `App.tsx`):

```typescript
import {
  Snapbug,
  SnapbugNetwork,
  SnapbugAnalytics,
  SnapbugCrashReporter,
  patchFetch,
} from 'snapbug-react-native';

Snapbug.start({
  plugins: [
    new SnapbugNetwork(),
    new SnapbugAnalytics(),
    new SnapbugCrashReporter({ catchFatalErrors: true }),
  ],
});

// Patch global fetch to automatically log all HTTP traffic
patchFetch();
```

## Network Plugin

The network plugin intercepts HTTP requests made via `fetch` and logs them to Snapbug Desktop.

### Automatic interception

```typescript
import { patchFetch, unpatchFetch } from 'snapbug-react-native';

// Start intercepting
patchFetch();

// All fetch calls are now logged automatically
const response = await fetch('https://api.example.com/data');

// Stop intercepting (restores original fetch)
unpatchFetch();
```

### Manual logging

For non-fetch HTTP clients, log requests and responses manually:

```typescript
import { Snapbug, SnapbugNetwork } from 'snapbug-react-native';

const network = Snapbug.getPlugin(SnapbugNetwork);
const callId = network.generateCallId();

network.logRequest({
  callId,
  url: 'https://api.example.com/data',
  method: 'GET',
  headers: { Authorization: 'Bearer ...' },
});

network.logResponse({
  callId,
  durationMs: 120,
  statusCode: 200,
  contentType: 'application/json',
  body: '{"ok":true}',
  headers: { 'content-type': 'application/json' },
});
```

## Analytics Plugin

Forward analytics events from any provider to inspect them in Snapbug Desktop.

```typescript
import { Snapbug } from 'snapbug-react-native';

// The first argument is a table identifier (e.g., your analytics provider name)
Snapbug.analytics('firebase').logEvents([
  {
    eventName: 'purchase',
    properties: { amount: '9.99', currency: 'USD' },
  },
  {
    eventName: 'screen_view',
    properties: { screen: 'ProductDetail' },
  },
]);
```

## Crash Reporter Plugin

Captures uncaught JS exceptions and reports them to Snapbug Desktop.

```typescript
import { SnapbugCrashReporter } from 'snapbug-react-native';

// Automatic capture (set catchFatalErrors: true during init)
new SnapbugCrashReporter({ catchFatalErrors: true });

// Manual reporting
SnapbugCrashReporter.reportError(new Error('Something went wrong'));
SnapbugCrashReporter.reportError('Custom error message', 'optional stack trace');
```

## Android Setup

The React Native module depends on the native Snapbug Android SDK. Add the dependency to your app's `android/app/build.gradle`:

```groovy
dependencies {
    implementation 'io.snapbug.sdk:snapbug-android:1.4.0'
}
```

Initialize the native SDK in your `Application` class:

```kotlin
import io.snapbug.sdk.Snapbug

class MainApplication : Application(), ReactApplication {
    override fun onCreate() {
        super.onCreate()
        Snapbug.start(this)
        // ...
    }
}
```

## iOS Setup

1. Build the KMP XCFramework:

```bash
cd SnapbugAndroid && ./gradlew :snapbug:assembleXCFramework
cd SnapbugAndroid && ./gradlew :debug-feedback:assembleXCFramework
```

2. Copy the framework to `ios/Frameworks/`:

```bash
cp -R SnapbugAndroid/debug-feedback/build/XCFrameworks/release/SnapbugDebugFeedback.xcframework \
  node_modules/snapbug-react-native/ios/Frameworks/
```

3. Install pods:

```bash
cd ios && pod install
```

The podspec (`snapbug-react-native.podspec`) vendors the XCFramework automatically.

## API Reference

### `Snapbug`

| Method | Description |
|--------|-------------|
| `Snapbug.start(config)` | Initialize the SDK with plugins |
| `Snapbug.stop()` | Stop the SDK and clean up resources |
| `Snapbug.analytics(tableId)` | Get an `AnalyticsBuilder` for the given table |
| `Snapbug.getPlugin(PluginClass)` | Retrieve a registered plugin instance by class |
| `Snapbug.sendMessage(plugin, method, body)` | Send a raw message to Snapbug Desktop |
| `Snapbug.updateServerHost(host)` | Update the Desktop server host and reconnect |

### Plugins

| Class | Plugin ID | Description |
|-------|-----------|-------------|
| `SnapbugNetwork` | `network` | HTTP request/response logging |
| `SnapbugAnalytics` | `Analytics` | Analytics event forwarding |
| `SnapbugCrashReporter` | `CrashReporter` | JS exception capture |

## Requirements

| Dependency | Version |
|------------|---------|
| React | >= 18.0.0 |
| React Native | >= 0.73.0 |
| Android minSdk | 24 |
| iOS | >= 15.0 |
| Node.js | >= 22.11.0 |

## How It Works

The SDK communicates with the Snapbug Desktop app over a local WebSocket connection (port 9023). When your app runs on a device or emulator, Snapbug Desktop receives plugin messages in real time for inspection.

```
React Native App  ──WebSocket:9023──>  Snapbug Desktop
                  ──HTTP:9024───────>  (file uploads)
```

## License

```
Copyright 2024 Snapbug

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
