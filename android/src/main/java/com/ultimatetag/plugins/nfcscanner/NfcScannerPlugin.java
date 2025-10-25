package com.ultimatetag.plugins.nfcscanner;

import android.app.PendingIntent;
import android.content.Intent;
import android.content.IntentFilter;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.Ndef;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;

import org.json.JSONArray;
import java.nio.charset.Charset;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.JSObject;

@CapacitorPlugin(name = "NfcScanner")
public class NfcScannerPlugin extends Plugin {

    private NfcAdapter nfcAdapter;
    private boolean isScanning = false;

    @Override
    public void load() {
        nfcAdapter = NfcAdapter.getDefaultAdapter(getContext());
    }

    @PluginMethod
    public void startScan(PluginCall call) {
        if (nfcAdapter == null || !nfcAdapter.isEnabled()) {
            call.reject("NFC is not available or not enabled");
            return;
        }

        isScanning = true;
        enableForegroundDispatch();
        call.resolve();
    }

    @PluginMethod
    public void stopScan(PluginCall call) {
        // if (nfcAdapter == null || !nfcAdapter.isEnabled()) {
        //     call.reject("NFC is not available or not enabled");
        //     return;
        // }

        disableForegroundDispatch();
        isScanning = false;
        call.resolve();
    }

    @SuppressWarnings("deprecation")
    private void enableForegroundDispatch() {
        Intent intent = new Intent(getContext(), getActivity().getClass()).addFlags(Intent.FLAG_RECEIVER_REPLACE_PENDING);
        PendingIntent pendingIntent = PendingIntent.getActivity(getContext(), 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);
        IntentFilter[] filters = new IntentFilter[] { new IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED) };
        String[][] techList = new String[][] {};

        nfcAdapter.enableForegroundDispatch(getActivity(), pendingIntent, filters, techList);
    }

    private void disableForegroundDispatch() {
        nfcAdapter.disableForegroundDispatch(getActivity());
    }

    @Override
    protected void handleOnNewIntent(Intent intent) {
        super.handleOnNewIntent(intent);

        if (isScanning && NfcAdapter.ACTION_TAG_DISCOVERED.equals(intent.getAction())) {
            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag != null) {
                JSObject result = new JSObject();

                // Get tag ID
                String tagId = NfcScanner.bytesToHex(tag.getId());
                result.put("id", tagId);

                // Try to read NDEF records
                Ndef ndef = Ndef.get(tag);
                if (ndef != null) {
                    try {
                        ndef.connect();
                        NdefMessage message = ndef.getNdefMessage();
                        if (message != null) {
                            JSONArray recordsArray = new JSONArray();
                            for (NdefRecord record : message.getRecords()) {
                                JSObject recordObj = new JSObject();

                                String type = new String(record.getType(), Charset.forName("UTF-8"));
                                String id = new String(record.getId(), Charset.forName("UTF-8"));
                                String payload = new String(record.getPayload(), Charset.forName("UTF-8"));

                                recordObj.put("type", type);
                                recordObj.put("id", id);
                                recordObj.put("payload", payload);

                                recordsArray.put(recordObj);
                            }
                            result.put("ndefRecords", recordsArray);
                        }
                        ndef.close();
                    } catch (Exception e) {
                        result.put("error", "Failed to read NDEF: " + e.getMessage());
                    }
                }
                notifyListeners("onTagScanned", result);
            }
        }
    }

    // @PluginMethod
    // public void echo(PluginCall call) {
    //     String value = call.getString("value");

    //     JSObject ret = new JSObject();
    //     ret.put("value", implementation.echo(value));
    //     call.resolve(ret);
    // }
}
