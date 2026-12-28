package com.novax.mini;

import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import rikka.shizuku.Shizuku;
import rikka.shizuku.ShizukuRemoteProcess;

public class MainActivity extends AppCompatActivity {

    Switch switchSensitivity, switchGrafikMc;
    TextView tvShizukuStatus;
    private static final int SHIZUKU_PERMISSION_REQUEST_CODE = 100;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        switchSensitivity = findViewById(R.id.switchSensitivity);
        switchGrafikMc = findViewById(R.id.switchGrafikMc);
        tvShizukuStatus = findViewById(R.id.tvShizukuStatus);

        updateShizukuStatus();

        if (!isShizukuReady()) {
            requestShizukuPermission();
        }

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                updateShizukuStatus();
                handler.postDelayed(this, 2000);
            }
        }, 2000);

        switchSensitivity.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!isShizukuReady()) {
                    switchSensitivity.setChecked(false);
                    showShizukuNotActive();
                    return;
                }
                boolean ok = applySensitivityDefinition(true);
                if (ok) {
                    Toast.makeText(this, "Sensi Setting ON - Screen smooth 100x active!", Toast.LENGTH_SHORT).show();
                } else {
                    switchSensitivity.setChecked(false);
                }
            } else {
                if (isShizukuReady()) applySensitivityDefinition(false);
                Toast.makeText(this, "Sensi Setting OFF - Normal screen", Toast.LENGTH_SHORT).show();
            }
        });

        switchGrafikMc.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!isShizukuReady()) {
                    switchGrafikMc.setChecked(false);
                    showShizukuNotActive();
                    return;
                }
                boolean ok = applyGrafikMc(true);
                if (ok) {
                    Toast.makeText(this, "GRAFIK MC ON (Extreme Level)", Toast.LENGTH_SHORT).show();
                } else {
                    switchGrafikMc.setChecked(false);
                }
            } else {
                if (isShizukuReady()) applyGrafikMc(false);
                Toast.makeText(this, "GRAFIK MC OFF", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }

    private void updateShizukuStatus() {
        runOnUiThread(() -> {
            if (isShizukuReady()) {
                tvShizukuStatus.setText("Shizuku Status: ACTIVE ✓ (Ready to use)");
                tvShizukuStatus.setTextColor(0xFF3FB950);
            } else {
                tvShizukuStatus.setText("Shizuku Status: NOT ACTIVE ✗ (Enable via Wireless Debugging)");
                tvShizukuStatus.setTextColor(0xFFF85149);
            }
        });
    }

    private void showShizukuNotActive() {
        Toast.makeText(this,
            "Shizuku is not active! Open Shizuku app and enable via Wireless Debugging.",
            Toast.LENGTH_LONG).show();
        requestShizukuPermission();
    }

    private void requestShizukuPermission() {
        try {
            if (Shizuku.isPreV11() || Shizuku.getVersion() < 11) return;
            if (!Shizuku.pingBinder()) return;
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST_CODE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean isShizukuReady() {
        try {
            return Shizuku.pingBinder()
                && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean runShizukuCommand(String command) {
        if (!isShizukuReady()) {
            showShizukuNotActive();
            return false;
        }
        try {
            java.lang.reflect.Method method = Shizuku.class.getDeclaredMethod(
                "newProcess",
                String[].class,
                String[].class,
                String.class
            );
            method.setAccessible(true);

            ShizukuRemoteProcess process = (ShizukuRemoteProcess) method.invoke(
                null,
                new String[]{"sh", "-c", command},
                null,
                null
            );
            process.waitFor();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Execution failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private boolean applySensitivityDefinition(boolean enable) {
        if (enable) {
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

    private boolean applyGrafikMc(boolean enable) {
        if (enable) {
            // LEVEL EKSTREM (level 2 dari TweakScripts)
            String features = "forceNearestFiltering:disableAnisotropicFiltering:forceTextureLodOffset4";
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
