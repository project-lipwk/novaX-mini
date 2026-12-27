package com.novax.mini;

import android.os.Bundle;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.DataOutputStream;

public class MainActivity extends AppCompatActivity {

    Switch switchSensitivity, switchGrafikMc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        switchSensitivity = findViewById(R.id.switchSensitivity);
        switchGrafikMc = findViewById(R.id.switchGrafikMc);

        switchSensitivity.setOnCheckedChangeListener((buttonView, isChecked) -> {
            applySensitivityDefinition(isChecked);
            Toast.makeText(this, isChecked ? "Sensitivity Definition: ON" : "Sensitivity Definition: OFF", Toast.LENGTH_SHORT).show();
        });

        switchGrafikMc.setOnCheckedChangeListener((buttonView, isChecked) -> {
            applyGrafikMc(isChecked);
            Toast.makeText(this, isChecked ? "GRAFIK MC: ON" : "GRAFIK MC: OFF", Toast.LENGTH_SHORT).show();
        });
    }

    private void runRootCommand(String command) {
        try {
            Process process = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(process.getOutputStream());
            os.writeBytes(command + "\n");
            os.writeBytes("exit\n");
            os.flush();
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void applySensitivityDefinition(boolean enable) {
        if (enable) {
            runRootCommand("settings put secure touch_exploration_enabled 0");
            runRootCommand("settings put system pointer_speed 7");
            runRootCommand("setprop debug.input.responsiveness 1");
        } else {
            runRootCommand("settings put secure touch_exploration_enabled 1");
            runRootCommand("settings put system pointer_speed 0");
            runRootCommand("setprop debug.input.responsiveness 0");
        }
    }

    private void applyGrafikMc(boolean enable) {
        if (enable) {
            runRootCommand("setprop debug.hwui.renderer opengl");
            runRootCommand("setprop debug.angle.backend vulkan");
            runRootCommand("setprop persist.sys.angle.gl_backend vulkan");
            runRootCommand("setprop debug.hwui.nearest_filtering true");
            runRootCommand("setprop debug.game.texture_filter nearest");
            runRootCommand("settings put global game_texture_filter 0");
        } else {
            runRootCommand("setprop debug.hwui.renderer skiagl");
            runRootCommand("setprop debug.angle.backend default");
            runRootCommand("setprop persist.sys.angle.gl_backend default");
            runRootCommand("setprop debug.hwui.nearest_filtering false");
            runRootCommand("setprop debug.game.texture_filter linear");
        }
    }
}
