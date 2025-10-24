package com.ultimatetag.plugins.nfcscanner;

import com.getcapacitor.Logger;

public class NfcScanner {

    public String echo(String value) {
        Logger.info("Echo", value);
        return value;
    }
}
