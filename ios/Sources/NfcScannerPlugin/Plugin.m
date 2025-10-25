#import <Capacitor/Capacitor.h>

CAP_PLUGIN(NfcToolsPlugin, "NfcTools",
  CAP_PLUGIN_METHOD(startScan, CAPPluginReturnPromise);
  CAP_PLUGIN_METHOD(stopScan, CAPPluginReturnPromise);
)