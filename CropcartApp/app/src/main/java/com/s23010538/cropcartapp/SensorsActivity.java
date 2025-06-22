package com.s23010538.cropcartapp;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SensorsActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor lightSensor;
    private TextView lightValueTextView;
    private TextView lightStatusTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensors);

        lightValueTextView = findViewById(R.id.lightValueTextView);
        lightStatusTextView = findViewById(R.id.lightStatusTextView);

        // Get the SensorManager
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        // Check if the device has a light sensor
        if (sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) != null) {
            lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
            lightStatusTextView.setText("Light sensor available");
        } else {
            lightStatusTextView.setText("No light sensor available");
            Toast.makeText(this, "This device doesn't have a light sensor!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Register the sensor listener when the app is in the foreground
        if (lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Unregister the sensor listener to save battery when the app is in the background
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            float lightValue = event.values[0];
            lightValueTextView.setText("Light Intensity: " + lightValue + " lx");

            // Optional: Add some interpretation of the light level
            String lightCondition;
            if (lightValue < 10) {
                lightCondition = "Very dark";
            } else if (lightValue < 50) {
                lightCondition = "Dark";
            } else if (lightValue < 500) {
                lightCondition = "Normal indoor light";
            } else if (lightValue < 2000) {
                lightCondition = "Bright indoor light";
            } else if (lightValue < 10000) {
                lightCondition = "Overcast daylight";
            } else {
                lightCondition = "Direct sunlight";
            }
            lightStatusTextView.setText("Condition: " + lightCondition);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed for light sensor, but required by interface
    }
}
