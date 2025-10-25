package com.ultimatetag.plugins.nfctools;

import android.app.PendingIntent;
import android.content.Intent;
import android.content.IntentFilter;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.Ndef;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.JSObject;

import org.json.JSONArray;

@CapacitorPlugin(name = "NfcTools")
public class NfcToolsPlugin extends Plugin {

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
        disableForegroundDispatch();
        isScanning = false;
        call.resolve();
    }

    @PluginMethod
    public void writeTag(PluginCall call) {
        String text = call.getString("text");
        if (text == null || text.isEmpty()) {
            call.reject("Text is required");
            return;
        }

        Intent intent = getActivity().getIntent();
        Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
        if (tag == null) {
            call.reject("No tag found");
            return;
        }

        Ndef ndef = Ndef.get(tag);
        if (ndef == null) {
            call.reject("Tag does not support NDEF");
            return;
        }

        boolean success = NfcTools.writeNdef(ndef, text);
        if (success) {
            call.resolve();
        } else {
            call.reject("Failed to write to tag");
        }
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
                String tagId = NfcTools.bytesToHex(tag.getId());
                result.put("id", tagId);

                // Try to read NDEF records
                Ndef ndef = Ndef.get(tag);
                if (ndef != null) {
                    JSONArray recordsArray = NfcTools.parseNdef(ndef);
                    result.put("ndefRecords", recordsArray);
                }
                notifyListeners("onTagScanned", result);
            }
        }
    }
}
