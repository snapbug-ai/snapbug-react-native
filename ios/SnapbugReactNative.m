#import <React/RCTBridgeModule.h>
#import <React/RCTEventEmitter.h>

@interface RCT_EXTERN_MODULE(SnapbugReactNative, RCTEventEmitter)

RCT_EXTERN_METHOD(sendMessage:(NSString *)plugin method:(NSString *)method body:(NSString *)body)
RCT_EXTERN_METHOD(updateServerHost:(NSString *)host)
RCT_EXTERN_METHOD(getServerAddress:(RCTPromiseResolveBlock)resolve rejecter:(RCTPromiseRejectBlock)reject)
RCT_EXTERN_METHOD(isInitialized:(RCTPromiseResolveBlock)resolve rejecter:(RCTPromiseRejectBlock)reject)

@end
