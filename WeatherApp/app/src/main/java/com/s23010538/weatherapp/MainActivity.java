package com.s23010538.weatherapp;



import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_CODE = 100;
    private TextView cityTextView, tempTextView, conditionTextView, humidityTextView, windTextView, dateTextView;
    private ImageView weatherIcon;
    private ProgressBar progressBar;
    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        cityTextView = findViewById(R.id.cityTextView);
        tempTextView = findViewById(R.id.tempTextView);
        conditionTextView = findViewById(R.id.conditionTextView);
        humidityTextView = findViewById(R.id.humidityTextView);
        windTextView = findViewById(R.id.windTextView);
        dateTextView = findViewById(R.id.dateTextView);
        weatherIcon = findViewById(R.id.weatherIcon);
        progressBar = findViewById(R.id.progressBar);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Check for location permission
        if (checkLocationPermission()) {
            getCurrentLocation();
        } else {
            requestLocationPermission();
        }
    }

    private boolean checkLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        progressBar.setVisibility(View.VISIBLE);
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            double latitude = location.getLatitude();
                            double longitude = location.getLongitude();
                            fetchWeatherData(latitude, longitude);
                        } else {
                            Toast.makeText(MainActivity.this, "Unable to get location", Toast.LENGTH_SHORT).show();
                            progressBar.setVisibility(View.GONE);
                        }
                    }
                });
    }

    private void fetchWeatherData(double latitude, double longitude) {
        String apiKey = "e0f7c41187104d5d80265021251906"; // Replace with your OpenWeatherMap API key
        String url = "https://api.openweathermap.org/data/2.5/weather?lat=" + latitude + "&lon=" + longitude + "&appid=" + apiKey + "&units=metric";

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            // Parse JSON response
                            String cityName = response.getString("name");
                            JSONObject main = response.getJSONObject("main");
                            double temp = main.getDouble("temp");
                            int humidity = main.getInt("humidity");

                            JSONObject windObj = response.getJSONObject("wind");
                            double windSpeed = windObj.getDouble("speed");

                            JSONArray weatherArray = response.getJSONArray("weather");
                            JSONObject weatherObj = ((org.json.JSONArray) weatherArray).getJSONObject(0);
                            String condition = weatherObj.getString("main");
                            String iconCode = weatherObj.getString("icon");

                            // Update UI
                            cityTextView.setText(cityName);
                            tempTextView.setText(String.format(Locale.getDefault(), "%.1f°C", temp));
                            conditionTextView.setText(condition);
                            humidityTextView.setText(String.format(Locale.getDefault(), "%d%%", humidity));
                            windTextView.setText(String.format(Locale.getDefault(), "%.1f km/h", windSpeed));

                            // Set current date
                            SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault());
                            dateTextView.setText(sdf.format(new Date()));

                            // Set weather icon
                            setWeatherIcon(iconCode);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(MainActivity.this, "Error parsing weather data", Toast.LENGTH_SHORT).show();
                        }
                        progressBar.setVisibility(View.GONE);
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(MainActivity.this, "Error fetching weather data", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
            }
        });

        queue.add(request);
    }

    private void setWeatherIcon(String iconCode) {
        switch (iconCode) {
            case "01d": // clear sky day
                weatherIcon.setImageResource(R.drawable.sunny);
                break;
            case "01n": // clear sky night
                weatherIcon.setImageResource(R.drawable.clear_night);
                break;
            case "02d": // few clouds day
            case "02n": // few clouds night
                weatherIcon.setImageResource(R.drawable.partly_cloudy);
                break;
            case "03d": // scattered clouds day
            case "03n": // scattered clouds night
            case "04d": // broken clouds day
            case "04n": // broken clouds night
                weatherIcon.setImageResource(R.drawable.cloudy);
                break;
            case "09d": // shower rain day
            case "09n": // shower rain night
            case "10d": // rain day
            case "10n": // rain night
                weatherIcon.setImageResource(R.drawable.rainy);
                break;
            case "11d": // thunderstorm day
            case "11n": // thunderstorm night
                weatherIcon.setImageResource(R.drawable.storm);
                break;
            case "13d": // snow day
            case "13n": // snow night
                weatherIcon.setImageResource(R.drawable.snow);
                break;
            case "50d": // mist day
            case "50n": // mist night
                weatherIcon.setImageResource(R.drawable.mist);
                break;
            default:
                weatherIcon.setImageResource(R.drawable.sunny);
        }
    }
}