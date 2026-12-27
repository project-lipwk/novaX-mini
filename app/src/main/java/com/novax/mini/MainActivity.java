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
            if (isChecked) {
                boolean ok = applySensitivityDefinition(true);
                if (ok) {
                    Toast.makeText(this, "Sensi Setting ON - Layar licin 100x aktif!", Toast.LENGTH_SHORT).show();
                } else {
                    switchSensitivity.setChecked(false);
                }
            } else {
                applySensitivityDefinition(false);
                Toast.makeText(this, "Sensi Setting OFF - Layar normal", Toast.LENGTH_SHORT).show();
            }
        });

        switchGrafikMc.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                boolean ok = applyGrafikMc(true);
                if (ok) {
                    Toast.makeText(this, "GRAFIK MC ON", Toast.LENGTH_SHORT).show();
                } else {
                    switchGrafikMc.setChecked(false);
                }
            } else {
                applyGrafikMc(false);
                Toast.makeText(this, "GRAFIK MC OFF", Toast.LENGTH_SHORT).show();
            }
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

    private boolean runShizukuCommand(String command) {
        if (!isShizukuReady()) {
            Toast.makeText(this, "Izin Shizuku belum aktif! Aktifkan dulu.", Toast.LENGTH_SHORT).show();
            requestShizukuPermission();
            return false;
        }
        try {
            ShizukuRemoteProcess process = Shizuku.newProcess(
                new String[]{"sh", "-c", command}, null, null
            );
            process.waitFor();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===== Sensi Setting: layar licin 100x via Shizuku =====
    private boolean applySensitivityDefinition(boolean enable) {
        if (enable) {
            // Tweak "licin 100x": nol toleransi geser, nol jeda sentuh, pointer max, animasi 0
            String cmd =
                "settings put secure touch_slop 0\n" +
                "settings put secure touch_blocking_period 0\n" +
                "settings put secure long_press_timeout 150\n" +
                "settings put secure multi_press_timeout 100\n" +
                "settings put system pointer_speed 7\n" +
                "settings put global window_animation_scale 0\n" +
                "settings put global transition_animation_scale 0\n" +
                "settings put global animator_duration_scale 0";
            return runShizukuCommand(cmd);
        } else {
            String cmd =
                "settings put secure touch_slop 8\n" +
                "settings put secure touch_blocking_period 400\n" +
                "settings put secure long_press_timeout 400\n" +
                "settings put secure multi_press_timeout 300\n" +
                "settings put system pointer_speed 0\n" +
                "settings put global window_animation_scale 1\n" +
                "settings put global transition_animation_scale 1\n" +
                "settings put global animator_duration_scale 1";
            return runShizukuCommand(cmd);
        }
    }

    // ===== GRAFIK MC: ANGLE + forceNearestFiltering =====
    private boolean applyGrafikMc(boolean enable) {
        if (enable) {
            String features = "forceNearestFiltering";
            String cmd =
                "settings put global angle_gl_driver_selection_pkgs com.dts.freefireth,com.dts.freefiremax\n" +
                "settings put global angle_gl_driver_selection_values angle,angle\n" +
                "setprop debug.angle.feature_overrides_enabled " + features + "\n" +
                "am force-stop com.dts.freefireth\n" +
                "am force-stop com.dts.freefiremax";
            return runShizukuCommand(cmd);
        } else {
            String cmd =
                "settings delete global angle_gl_driver_selection_pkgs\n" +
                "settings delete global angle_gl_driver_selection_values\n" +
                "setprop debug.angle.feature_overrides_enabled \"\"";
            return runShizukuCommand(cmd);
        }
    }
}
