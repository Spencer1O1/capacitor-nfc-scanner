#import <Capacitor/Capacitor.h>

CAP_PLUGIN(NfcScannerPlugin, "NfcScanner",
  CAP_PLUGIN_METHOD(startScan, CAPPluginReturnPromise);
  CAP_PLUGIN_METHOD(stopScan, CAPPluginReturnPromise);
)