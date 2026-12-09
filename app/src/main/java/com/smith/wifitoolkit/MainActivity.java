package com.smith.wifitoolkit;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {
    private EditText ifaceInput;
    private TextView output;
    private ScrollView scroll;
    private Process runningProcess;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);

        TextView title = new TextView(this);
        title.setText("WiFi Dongle Toolkit");
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        ifaceInput = new EditText(this);
        ifaceInput.setText("wlan2");
        ifaceInput.setHint("Interface dongle");
        ifaceInput.setSingleLine(true);
        root.addView(ifaceInput);

        addButton(root, "Cek status dongle", v -> runCommand(
                "uname -r; echo; lsusb; echo; iw dev; echo; ip link show " + iface()));
        addButton(root, "Nyalakan monitor mode", v -> runCommand(
                "ip link set " + iface() + " down && iw dev " + iface() +
                " set type monitor && ip link set " + iface() + " up && iw dev " + iface() + " info"));
        addButton(root, "Matikan monitor mode", v -> runCommand(
                "ip link set " + iface() + " down && iw dev " + iface() +
                " set type managed && ip link set " + iface() + " up && iw dev " + iface() + " info"));
        addButton(root, "Scan jaringan", v -> runCommand(
                "iw dev " + iface() + " scan | grep -E 'BSS |SSID:|signal:|primary channel'"));
        addButton(root, "Jalankan airodump-ng", v -> runCommand(
                "/data/data/com.termux/files/usr/bin/airodump-ng " + iface()));
        addButton(root, "Tes injection (jaringan sendiri)", v -> runCommand(
                "/data/data/com.termux/files/usr/bin/aireplay-ng -9 " + iface()));
        addButton(root, "Siapkan dongle untuk dicabut", v -> runCommand(
                "ip link set " + iface() + " down; echo 'Selesai. Tunggu beberapa detik sebelum memasang lagi.'"));
        addButton(root, "Stop proses", v -> stopProcess());
        addButton(root, "Bersihkan output", v -> output.setText(""));

        output = new TextView(this);
        output.setTypeface(Typeface.MONOSPACE);
        output.setTextSize(13);
        output.setMovementMethod(new ScrollingMovementMethod());
        output.setText("Siap. Pastikan dongle terpasang, lalu tekan Cek status dongle.\n");

        scroll = new ScrollView(this);
        scroll.addView(output);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
    }

    private void addButton(LinearLayout parent, String label,
                           android.view.View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setOnClickListener(listener);
        parent.addView(button);
    }

    private String iface() {
        String value = ifaceInput.getText().toString().trim();
        if (!value.matches("[A-Za-z0-9_.-]+")) {
            return "wlan2";
        }
        return value;
    }

    private void append(String text) {
        runOnUiThread(() -> {
            output.append(text);
            scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
        });
    }

    private void stopProcess() {
        if (runningProcess != null) {
            runningProcess.destroy();
            append("\n[Proses dihentikan]\n");
        }
    }

    private void runCommand(String command) {
        stopProcess();
        append("\n$ su -c \"" + command + "\"\n");
        new Thread(() -> {
            try {
                ProcessBuilder builder = new ProcessBuilder("su", "-c", command);
                builder.redirectErrorStream(true);
                runningProcess = builder.start();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(runningProcess.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        append(line + "\n");
                    }
                }
                int exitCode = runningProcess.waitFor();
                append("[Selesai: exit " + exitCode + "]\n");
            } catch (Exception e) {
                append("[Error: " + e.getMessage() + "]\n");
            } finally {
                runningProcess = null;
            }
        }).start();
    }
}
