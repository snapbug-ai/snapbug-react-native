/** Protocol constants matching Protocol.kt in the KMP SDK. */
export const Protocol = {
  networkPlugin: 'network',
  analyticsPlugin: 'Analytics',
  crashReporterPlugin: 'CrashReporter',

  // Network methods (FromDevice)
  logNetworkCallRequest: 'logNetworkCallRequest',
  logNetworkCallResponse: 'logNetworkCallResponse',

  // Analytics methods (FromDevice)
  analyticsAddItems: 'AddItems',

  // CrashReporter methods (FromDevice)
  reportCrash: 'reportCrash',
} as const;
