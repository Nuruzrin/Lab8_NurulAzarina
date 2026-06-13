package com.example.lab8a_nurulazarina;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Button btnMosque, btnSchool, btnHospital;
    private FusedLocationProviderClient client;
    private LatLng currentLatLng;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 44;

    private static final String API_KEY =
            "AIzaSyDr64tr-Y3YopYDi7PmbUou96Q0o3wSYlI";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        client = LocationServices.getFusedLocationProviderClient(this);

        btnMosque = findViewById(R.id.btnMosque);
        btnSchool = findViewById(R.id.btnSchool);
        btnHospital = findViewById(R.id.btnHospital);

        btnMosque.setOnClickListener(v -> searchNearby("mosque"));
        btnSchool.setOnClickListener(v -> searchNearby("school"));
        btnHospital.setOnClickListener(v -> searchNearby("hospital"));

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        mMap.setOnMarkerClickListener(marker -> {
            String placeId = (String) marker.getTag();

            if (placeId != null) {
                Intent intent = new Intent(MapsActivity.this, PlaceDetailActivity.class);
                intent.putExtra("place_id", placeId);
                startActivity(intent);
            }

            return false;
        });

        mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);

        LatLng uitm = new LatLng(3.0738, 101.5183);
        LatLng klcc = new LatLng(3.1579, 101.7116);
        LatLng klia = new LatLng(2.7456, 101.7072);

        mMap.addMarker(new MarkerOptions().position(uitm).title("UiTM"));
        mMap.addMarker(new MarkerOptions().position(klcc).title("KLCC"));
        mMap.addMarker(new MarkerOptions().position(klia).title("KLIA"));

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(uitm, 10));

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);

            return;
        }

        mMap.setMyLocationEnabled(true);
        getCurrentLocation();
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        client.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        currentLatLng = new LatLng(
                                location.getLatitude(),
                                location.getLongitude());

                        mMap.addMarker(
                                new MarkerOptions()
                                        .position(currentLatLng)
                                        .title("You are here"));

                        mMap.animateCamera(
                                CameraUpdateFactory
                                        .newLatLngZoom(currentLatLng, 15));
                    }
                });
    }

    private void searchNearby(String type) {

        if (currentLatLng == null) {
            return;
        }

        String url =
                "https://maps.googleapis.com/maps/api/place/nearbysearch/json?"
                        + "location="
                        + currentLatLng.latitude
                        + ","
                        + currentLatLng.longitude
                        + "&radius=5000"
                        + "&type="
                        + type
                        + "&key="
                        + API_KEY;

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request =
                new JsonObjectRequest(
                        Request.Method.GET,
                        url,
                        null,
                        response -> {
                            try {
                                mMap.clear();

                                mMap.addMarker(
                                        new MarkerOptions()
                                                .position(currentLatLng)
                                                .title("You are here"));

                                org.json.JSONArray results =
                                        response.getJSONArray("results");

                                for (int i = 0; i < results.length(); i++) {

                                    org.json.JSONObject place =
                                            results.getJSONObject(i);

                                    org.json.JSONObject location =
                                            place.getJSONObject("geometry")
                                                    .getJSONObject("location");

                                    String placeId =
                                            place.getString("place_id");

                                    String name =
                                            place.getString("name");

                                    LatLng latLng =
                                            new LatLng(
                                                    location.getDouble("lat"),
                                                    location.getDouble("lng"));

                                    Marker marker =
                                            mMap.addMarker(
                                                    new MarkerOptions()
                                                            .position(latLng)
                                                            .title(name));

                                    marker.setTag(placeId);
                                }

                                mMap.animateCamera(
                                        CameraUpdateFactory
                                                .newLatLngZoom(currentLatLng, 13));

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        },
                        error -> error.printStackTrace());

        queue.add(request);
    }

    public void onMapSearch(View view) {
        EditText locationSearch = findViewById(R.id.editText);
        String location = locationSearch.getText().toString();

        List<Address> addressList;

        if (location != null && !location.equals("")) {
            Geocoder geocoder = new Geocoder(this);

            try {
                addressList = geocoder.getFromLocationName(location, 1);

                if (addressList != null && !addressList.isEmpty()) {
                    Address address = addressList.get(0);

                    LatLng latLng = new LatLng(
                            address.getLatitude(),
                            address.getLongitude());

                    mMap.addMarker(
                            new MarkerOptions()
                                    .position(latLng)
                                    .title(location));

                    mMap.animateCamera(
                            CameraUpdateFactory
                                    .newLatLngZoom(latLng, 15));
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}