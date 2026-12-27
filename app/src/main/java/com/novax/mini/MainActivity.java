package com.novax.mini;

import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import rikka.shizuku.Shizuku;
import rikka.shizuku.ShizukuRemoteProcess;

public class MainActivity extends AppCompatActivity {

    Switch switchSensitivity, switchGrafikMc;
    private static final int SHIZUKU_PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        switchSensitivity = findViewById(R.id.switchSensitivity);
        switchGrafikMc = findViewById(R.id.switchGrafikMc);

        requestShizukuPermission();

        switchSensitivity.setOnCheckedChangeListener((buttonView, isChecked) -> {
            applySensitivityDefinition(isChecked);
            Toast.makeText(this, isChecked ? "Sensi Setting: ON" : "Sensi Setting: OFF", Toast.LENGTH_SHORT).show();
        });

        switchGrafikMc.setOnCheckedChangeListener((buttonView, isChecked) -> {
            applyGrafikMc(isChecked);
            Toast.makeText(this, isChecked ? "GRAFIK MC: ON" : "GRAFIK MC: OFF", Toast.LENGTH_SHORT).show();
        });
    }

    private void requestShizukuPermission() {
        if (Shizuku.isPreV11() || Shizuku.getVersion() < 11) return;
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST_CODE);
        }
    }

    private boolean isShizukuReady() {
        return Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
    }

    private void runShizukuCommand(String command) {
        if (!isShizukuReady()) {
            Toast.makeText(this, "Izin Shizuku belum aktif!", Toast.LENGTH_SHORT).show();
            requestShizukuPermission();
            return;
        }
        try {
            ShizukuRemoteProcess process = Shizuku.newProcess(
                new String[]{"sh", "-c", command}, null, null
            );
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Script Sensi Setting (dari TweakScripts.getInjectSmoothScript + reset)
    private void applySensitivityDefinition(boolean enable) {
        if (enable) {
            String cmd = "settings put secure touch_slop 0\n" +
                         "settings put secure touch_blocking_period 0\n" +
                         "settings put secure long_press_timeout 150\n" +
                         "settings put secure multi_press_timeout 100\n" +
                         "settings put system pointer_speed 7";
            runShizukuCommand(cmd);
        } else {
            String cmd = "settings put secure touch_slop 8\n" +
                         "settings put secure touch_blocking_period 400\n" +
                         "settings put secure long_press_timeout 400\n" +
                         "settings put secure multi_press_timeout 300\n" +
                         "settings put system pointer_speed 0";
            runShizukuCommand(cmd);
        }
    }

    // Script GRAFIK MC (dari TweakScripts.getGrafikMCScript)
    private void applyGrafikMc(boolean enable) {
        if (enable) {
            String features = "forceNearestFiltering";
            String cmd = "settings put global angle_gl_driver_selection_pkgs com.dts.freefireth,com.dts.freefiremax\n" +
                         "settings put global angle_gl_driver_selection_values angle,angle\n" +
                         "setprop debug.angle.feature_overrides_enabled " + features + "\n" +
                         "am force-stop com.dts.freefireth\n" +
                         "am force-stop com.dts.freefiremax";
            runShizukuCommand(cmd);
        } else {
            String cmd = "settings delete global angle_gl_driver_selection_pkgs\n" +
                         "settings delete global angle_gl_driver_selection_values\n" +
                         "setprop debug.angle.feature_overrides_enabled \"\"";
            runShizukuCommand(cmd);
        }
    }
}
