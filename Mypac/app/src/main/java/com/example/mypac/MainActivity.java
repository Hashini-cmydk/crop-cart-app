package com.example.mypac;

import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback{

    private  GoogleMap myMap;
    List<Address> listGeocorder;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });
        SupportMapFragment mapFragment=(SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
        try
        {
            listGeocorder= new Geocoder(this).getFromLocationName("Open university, Nawala",1);

        }
        catch (Exception e)
        {
            e.printStackTrace();

        }
        double longitude = listGeocorder.get(0).getLongitude();
        double latitude= listGeocorder.get(0).getLatitude();
        String countryname=listGeocorder.get(0).getCountryName();
        String countrycode=listGeocorder.get(0).getCountryCode();

        Log.i("GOOGLE_MAP_TAG","Longitude Value is:"+ String.valueOf(longitude)+"Latitude Value is: "+String.valueOf(latitude)+"Country Name:"+String.valueOf(countryname));

    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
       // myMap=googleMap;
       // LatLng openuniversity=new LatLng(6.883125071843789, 79.88665278001663);
        //myMap.addMarker(new MarkerOptions().position(openuniversity).title("Marker open university"));
       // myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(openuniversity,18.0f));
        //myMap.getUiSettings().setZoomControlsEnabled(true);


    }
}