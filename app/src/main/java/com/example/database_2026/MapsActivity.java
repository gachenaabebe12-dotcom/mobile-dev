package com.example.database_2026;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import android.annotation.SuppressLint;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PointOfInterest;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback, LocationListener, GoogleMap.OnPoiClickListener {

    private GoogleMap mMap;
    private TextView text;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        text = findViewById(R.id.textv);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @SuppressLint("MissingPermission")
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        UiSettings uiSettings = mMap.getUiSettings();

        LatLng jimma = new LatLng(7.6736450324877294, 36.83693743308046);
        mMap.addMarker(new MarkerOptions().position(jimma).title("Marker in Jimma"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(jimma, 12f));
        mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
        mMap.setTrafficEnabled(true);
        mMap.setMyLocationEnabled(true);
        mMap.setIndoorEnabled(true);
        mMap.setOnPoiClickListener(this);

        uiSettings.setIndoorLevelPickerEnabled(true);
        uiSettings.setCompassEnabled(true);
        uiSettings.setZoomControlsEnabled(true);
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        if (text != null) {
            text.setText(getString(R.string.location_format, location.getLatitude(), location.getLongitude()));
        }
    }

    @SuppressWarnings("unused")
    public void searchLocation(View view) {
        searchForLocation("jimma");
    }

    public void searchForLocation(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            Toast.makeText(this, R.string.please_enter_location, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Geocoder geocoder = new Geocoder(this);
            @SuppressWarnings("deprecation")
            List<Address> addressList = geocoder.getFromLocationName(searchText, 1);

            if (addressList == null || addressList.isEmpty()) {
                Toast.makeText(this, R.string.location_not_found, Toast.LENGTH_SHORT).show();
                return;
            }

            Address address = addressList.get(0);
            LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());
            if (mMap != null) {
                mMap.addMarker(new MarkerOptions().position(latLng).title(searchText));
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 12f));
            }
            String coords = String.format(Locale.getDefault(), "%f %f", address.getLatitude(), address.getLongitude());
            Toast.makeText(getApplicationContext(), coords, Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Log.e("MapsActivity", "Error finding location", e);
            Toast.makeText(this, R.string.unable_to_find_location, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPoiClick(@NonNull PointOfInterest poi) {
        String poiInfo = String.format(Locale.getDefault(),
                "Clicked: %s\nPlace ID: %s\nLatitude: %f Longitude: %f",
                poi.name, poi.placeId, poi.latLng.latitude, poi.latLng.longitude);
        Toast.makeText(getApplicationContext(), poiInfo, Toast.LENGTH_SHORT).show();
        if (text != null) {
            text.setText(String.format(Locale.getDefault(), "%f", poi.latLng.latitude));
        }
    }
}