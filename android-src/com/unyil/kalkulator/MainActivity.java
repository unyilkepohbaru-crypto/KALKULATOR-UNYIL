package com.unyil.kalkulator;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(android.os.Bundle savedInstanceState) {
        registerPlugin(PrinterBridgePlugin.class);
        super.onCreate(savedInstanceState);
    }
}
