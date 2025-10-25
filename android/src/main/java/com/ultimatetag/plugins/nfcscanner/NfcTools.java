package com.ultimatetag.plugins.nfctools;

import android.nfc.tech.Ndef;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.Charset;

public class NfcTools {

    public static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    public static JSONArray parseNdef(Ndef ndef) {
        JSONArray recordsArray = new JSONArray();
        try {
            ndef.connect();
            NdefMessage message = ndef.getNdefMessage();
            if (message != null) {
                for (NdefRecord record : message.getRecords()) {
                    JSONObject recordObj = new JSONObject();
                    recordObj.put("type", new String(record.getType(), Charset.forName("UTF-8")));
                    recordObj.put("id", new String(record.getId(), Charset.forName("UTF-8")));
                    recordObj.put("payload", new String(record.getPayload(), Charset.forName("UTF-8")));
                    recordsArray.put(recordObj);
                }
            }
            ndef.close();
        } catch (Exception e) {
            // Handle error if needed
        }
        return recordsArray;
    }

    public static boolean writeNdef(Ndef ndef, String text) {
        try {
            ndef.connect();
            NdefRecord record = NdefRecord.createTextRecord("en", text);
            NdefMessage message = new NdefMessage(new NdefRecord[]{record});
            ndef.writeNdefMessage(message);
            ndef.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
