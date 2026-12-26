package com.unyil.kalkulator;

import android.content.Intent;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.provider.Settings;
import android.content.Context;
import android.os.Build;
import android.speech.tts.TextToSpeech;
import java.util.Locale;
import java.util.List;
import android.printservice.PrintServiceInfo;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "PrinterBridge")
public class PrinterBridgePlugin extends Plugin {
    private TextToSpeech textToSpeech;
    private String pendingSpeech;

    @PluginMethod
    public void speak(PluginCall call) {
        String text = call.getString("text", "");
        if (text.trim().isEmpty()) {
            call.reject("Teks suara kosong");
            return;
        }
        pendingSpeech = text;
        if (textToSpeech == null) {
            textToSpeech = new TextToSpeech(getContext(), status -> {
                if (status == TextToSpeech.SUCCESS) {
                    textToSpeech.setLanguage(new Locale("id", "ID"));
                    textToSpeech.setSpeechRate(0.92f);
                    if (pendingSpeech != null) {
                        textToSpeech.speak(pendingSpeech, TextToSpeech.QUEUE_FLUSH, null, "unyil-result");
                        pendingSpeech = null;
                    }
                }
            });
        } else {
            textToSpeech.setLanguage(new Locale("id", "ID"));
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "unyil-result");
        }
        JSObject result = new JSObject();
        result.put("queued", true);
        call.resolve(result);
    }

    @Override
    protected void handleOnDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
        }
    }

    @PluginMethod
    public void getPrinterStatus(PluginCall call) {
        JSObject result = new JSObject();
        try {
            PrintManager manager = (PrintManager) getContext().getSystemService(Context.PRINT_SERVICE);
            if (manager == null) {
                result.put("available", false);
                result.put("serviceCount", 0);
                result.put("message", "Layanan cetak Android tidak tersedia");
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                List<PrintServiceInfo> services = manager.getPrintServices(PrintManager.ENABLED_SERVICES);
                int count = services == null ? 0 : services.size();
                result.put("available", count > 0);
                result.put("serviceCount", count);
                result.put("message", count > 0
                    ? "Layanan cetak aktif. Pilih printer untuk memastikan siap mencetak."
                    : "Belum ada layanan cetak yang aktif di Android.");
            } else {
                result.put("available", true);
                result.put("serviceCount", -1);
                result.put("message", "Periksa layanan printer melalui Pengaturan Android.");
            }
            call.resolve(result);
        } catch (Exception e) {
            call.reject("Tidak dapat memeriksa layanan printer", e);
        }
    }

    @PluginMethod
    public void openPrintSettings(PluginCall call) {
        try {
            Intent intent = new Intent(Settings.ACTION_PRINT_SETTINGS);
            getActivity().startActivity(intent);
            JSObject result = new JSObject();
            result.put("opened", true);
            call.resolve(result);
        } catch (Exception e) {
            call.reject("Tidak dapat membuka pengaturan printer", e);
        }
    }

    @PluginMethod
    public void printReceipt(PluginCall call) {
        try {
            PrintManager printManager = (PrintManager) getContext().getSystemService(Context.PRINT_SERVICE);
            if (printManager == null) {
                call.reject("Layanan cetak Android tidak tersedia");
                return;
            }
            String jobName = "Struk Kalkulator Unyil";
            PrintDocumentAdapter adapter =
                getBridge().getWebView().createPrintDocumentAdapter(jobName);
            PrintAttributes attributes = new PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.UNKNOWN_PORTRAIT)
                .setResolution(new PrintAttributes.Resolution("unyil", "Printer", 300, 300))
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build();
            printManager.print(jobName, adapter, attributes);
            JSObject result = new JSObject();
            result.put("started", true);
            call.resolve(result);
        } catch (Exception e) {
            call.reject("Gagal membuka dialog cetak", e);
        }
    }
}