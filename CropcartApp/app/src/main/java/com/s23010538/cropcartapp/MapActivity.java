package com.s23010538.cropcartapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.maps.android.PolyUtil;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private EditText etOrigin, etDestination;
    private Button btnTrack;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private Polyline currentPolyline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Initialize views
        etOrigin = findViewById(R.id.etOrigin);
        etDestination = findViewById(R.id.etDestination);
        btnTrack = findViewById(R.id.btnTrack);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Set default Sri Lankan locations
        etOrigin.setText("Colombo");
        etDestination.setText("Kandy");

        // Initialize map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // Set click listener for track button
        btnTrack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String origin = etOrigin.getText().toString();
                String destination = etDestination.getText().toString();

                if (origin.isEmpty() || destination.isEmpty()) {
                    Toast.makeText(MapActivity.this, "Please enter both locations", Toast.LENGTH_SHORT).show();
                    return;
                }

                getRoute(origin, destination);
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Add a marker in Colombo and move the camera
        LatLng colombo = new LatLng(6.9271, 79.8612);
        mMap.addMarker(new MarkerOptions().position(colombo).title("Marker in Colombo"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(colombo, 10));

        enableMyLocation();
    }

    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            getLastKnownLocation();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void getLastKnownLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            if (location != null) {
                                LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                                mMap.addMarker(new MarkerOptions().position(currentLatLng).title("Current Location"));
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));
                            }
                        }
                    });
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void getRoute(String origin, String destination) {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show();
            return;
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://maps.googleapis.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        DirectionsService service = retrofit.create(DirectionsService.class);
        Call<DirectionsResponse> call = service.getDirections(
                origin,
                destination,
                "driving",
                getString(R.string.my_api_key)
        );

        call.enqueue(new Callback<DirectionsResponse>() {
            @Override
            public void onResponse(Call<DirectionsResponse> call, Response<DirectionsResponse> response) {
                if (!response.isSuccessful()) {
                    Toast.makeText(MapActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                    return;
                }

                DirectionsResponse directionsResponse = response.body();
                if (directionsResponse == null || directionsResponse.routes == null || directionsResponse.routes.isEmpty()) {
                    Toast.makeText(MapActivity.this, "No routes found", Toast.LENGTH_SHORT).show();
                    return;
                }

                String encodedPath = directionsResponse.routes.get(0).overview_polyline.points;
                List<LatLng> path = PolyUtil.decode(encodedPath);

                if (path.isEmpty()) {
                    Toast.makeText(MapActivity.this, "Path points are empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Clear previous polyline if exists
                if (currentPolyline != null) {
                    currentPolyline.remove();
                }

                // Draw new polyline
                currentPolyline = mMap.addPolyline(new PolylineOptions()
                        .addAll(path)
                        .width(10)
                        .color(ContextCompat.getColor(MapActivity.this, R.color.colorPrimary)));

                // Clear previous markers and add new ones
                mMap.clear();
                LatLng originLatLng = path.get(0);
                LatLng destLatLng = path.get(path.size() - 1);

                mMap.addMarker(new MarkerOptions().position(originLatLng).title("Origin: " + origin));
                mMap.addMarker(new MarkerOptions().position(destLatLng).title("Destination: " + destination));

                // Zoom to show the entire route
                LatLngBounds.Builder builder = new LatLngBounds.Builder();
                for (LatLng point : path) {
                    builder.include(point);
                }
                LatLngBounds bounds = builder.build();

                try {
                    mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100));
                } catch (Exception e) {
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(originLatLng, 10));
                }
            }

            @Override
            public void onFailure(Call<DirectionsResponse> call, Throwable t) {
                Toast.makeText(MapActivity.this, "Failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("MapActivity", "Directions API call failed", t);
            }
        });
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    public interface DirectionsService {
        @GET("maps/api/directions/json")
        Call<DirectionsResponse> getDirections(
                @Query("origin") String origin,
                @Query("destination") String destination,
                @Query("mode") String mode,
                @Query("key") String apiKey
        );
    }

    public static class DirectionsResponse {
        public List<Route> routes;
    }

    public static class Route {
        public OverviewPolyline overview_polyline;
    }

    public static class OverviewPolyline {
        public String points;
    }
}