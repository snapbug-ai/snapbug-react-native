import { SnapbugPlugin } from '../../SnapbugPlugin';
import { Snapbug } from '../../Snapbug';
import { Protocol } from '../../protocol';

/**
 * Snapbug analytics plugin for React Native.
 *
 * Logs analytics events to the Snapbug Desktop for inspection.
 *
 * Usage:
 * ```typescript
 * Snapbug.analytics('firebase').logEvents([
 *   { eventName: 'purchase', properties: { amount: '9.99' } },
 * ]);
 * ```
 */
export class SnapbugAnalytics extends SnapbugPlugin {
  readonly pluginId = Protocol.analyticsPlugin;
}

export interface AnalyticsEvent {
  eventName: string;
  properties?: Record<string, string>;
}

/** Builder for sending analytics events to a specific analytics table. */
export class AnalyticsBuilder {
  constructor(private readonly analyticsTableId: string) {}

  /** Logs analytics events to the Snapbug Desktop. */
  logEvents(events: AnalyticsEvent[]): void {
    const items = events.map((event) => ({
      analyticsTableId: this.analyticsTableId,
      eventName: event.eventName,
      properties: Object.entries(event.properties ?? {}).map(
        ([name, value]) => ({ name, value })
      ),
    }));

    Snapbug.sendMessage(
      Protocol.analyticsPlugin,
      Protocol.analyticsAddItems,
      JSON.stringify(items)
    );
  }
}
