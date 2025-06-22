package com.s23010538.myapplicationsens;



import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.net.Uri;

public class MainActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor lightSensor;
    private Switch autoBrightnessSwitch;
    private boolean isAutoMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI
        autoBrightnessSwitch = findViewById(R.id.autoBrightnessSwitch);

        // Check if WRITE_SETTINGS permission is granted
        if (!Settings.System.canWrite(this)) {
            Toast.makeText(this, "Enable WRITE_SETTINGS permission for auto-brightness", Toast.LENGTH_LONG).show();
            // Open system settings to grant permission (Android 6.0+)
            Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        }

        // Initialize light sensor
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        }

        // Set switch listener
        autoBrightnessSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isAutoMode = isChecked;
            if (isAutoMode) {
                if (lightSensor != null) {
                    sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
                    Toast.makeText(this, "Auto brightness ON", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Light sensor not available!", Toast.LENGTH_SHORT).show();
                    autoBrightnessSwitch.setChecked(false);
                }
            } else {
                sensorManager.unregisterListener(this);
                Toast.makeText(this, "Auto brightness OFF", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (isAutoMode && event.sensor.getType() == Sensor.TYPE_LIGHT) {
            float lux = event.values[0];
            // Adjust brightness (0-255) based on light level
            int brightness = (int) (lux / 1000 * 255); // Simple scaling
            brightness = Math.max(10, Math.min(brightness, 255)); // Clamp between 10-255

            // Set system brightness
            if (Settings.System.canWrite(this)) {
                Settings.System.putInt(
                        getContentResolver(),
                        Settings.System.SCREEN_BRIGHTNESS,
                        brightness
                );
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onPause() {
        super.onPause();
        if (isAutoMode) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isAutoMode && lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }
}
