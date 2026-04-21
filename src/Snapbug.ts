import { NativeEventEmitter, NativeModules } from 'react-native';
import type { EmitterSubscription } from 'react-native';
import NativeSnapbug from './NativeSnapbug';
import { SnapbugPlugin } from './SnapbugPlugin';
import { AnalyticsBuilder } from './plugins/analytics/SnapbugAnalytics';

interface SnapbugConfig {
  plugins?: SnapbugPlugin[];
}

interface SnapbugEvent {
  type: 'message' | 'connected';
  plugin?: string;
  method?: string;
  body?: string;
}

/**
 * Main entry point for the Snapbug React Native SDK.
 *
 * Usage:
 * ```typescript
 * import { Snapbug, SnapbugNetwork, SnapbugAnalytics, SnapbugCrashReporter } from 'snapbug-react-native';
 *
 * Snapbug.start({
 *   plugins: [
 *     new SnapbugNetwork(),
 *     new SnapbugAnalytics(),
 *     new SnapbugCrashReporter({ catchFatalErrors: true }),
 *   ],
 * });
 * ```
 */
export class Snapbug {
  private static plugins: SnapbugPlugin[] = [];
  private static eventSubscription: EmitterSubscription | null = null;
  private static initialized = false;

  /** Starts the Snapbug SDK with the given plugins. */
  static start(config: SnapbugConfig = {}): void {
    this.plugins = config.plugins ?? [];
    this.initialized = true;

    if (NativeModules.SnapbugReactNative) {
      const eventEmitter = new NativeEventEmitter(
        NativeModules.SnapbugReactNative
      );

      this.eventSubscription?.remove();
      this.eventSubscription = eventEmitter.addListener(
        'onSnapbugEvent',
        (event: SnapbugEvent) => this.onEvent(event)
      );
    } else {
      console.warn('[Snapbug] Native module not found. Bridge events disabled.');
    }
  }

  /** Stops the SDK and cleans up resources. */
  static stop(): void {
    this.eventSubscription?.remove();
    this.eventSubscription = null;
    this.plugins = [];
    this.initialized = false;
  }

  /** Sends a plugin message to the Snapbug Desktop server. */
  static sendMessage(plugin: string, method: string, body: string): void {
    NativeSnapbug?.sendMessage(plugin, method, body);
  }

  /** Updates the server host and triggers reconnection. */
  static updateServerHost(host: string): void {
    NativeSnapbug?.updateServerHost(host);
  }

  /** Returns the AnalyticsBuilder for the given analytics table. */
  static analytics(analyticsTableId: string): AnalyticsBuilder {
    return new AnalyticsBuilder(analyticsTableId);
  }

  /** Returns a plugin instance by type. */
  static getPlugin<T extends SnapbugPlugin>(
    PluginClass: new (...args: any[]) => T
  ): T | undefined {
    return this.plugins.find((p) => p instanceof PluginClass) as T | undefined;
  }

  private static onEvent(event: SnapbugEvent): void {
    switch (event.type) {
      case 'connected':
        for (const plugin of this.plugins) {
          plugin.onConnected();
        }
        break;

      case 'message':
        if (event.plugin && event.method && event.body) {
          for (const plugin of this.plugins) {
            if (plugin.pluginId === event.plugin) {
              plugin.onMessageReceived(event.method, event.body);
            }
          }
        }
        break;
    }
  }
}
