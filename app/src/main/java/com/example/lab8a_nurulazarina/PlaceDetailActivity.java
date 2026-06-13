package com.example.lab8a_nurulazarina;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

public class PlaceDetailActivity extends AppCompatActivity {

    TextView txtName, txtAddress, txtPhone, txtRating, txtWebsite;
    ImageView imgPlace;
    Button btnClose;

    String address = "";
    String phone = "";
    String website = "";
    double lat = 0;
    double lng = 0;

    private static final String API_KEY =
            "AIzaSyDr64tr-Y3YopYDi7PmbUou96Q0o3wSYlI";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        imgPlace = findViewById(R.id.imgPlace);
        txtName = findViewById(R.id.txtName);
        txtAddress = findViewById(R.id.txtAddress);
        txtPhone = findViewById(R.id.txtPhone);
        txtRating = findViewById(R.id.txtRating);
        txtWebsite = findViewById(R.id.txtWebsite);
        btnClose = findViewById(R.id.btnClose);

        String placeId = getIntent().getStringExtra("place_id");

        btnClose.setOnClickListener(v -> finish());

        txtAddress.setOnClickListener(v -> {
            Uri uri = Uri.parse("google.navigation:q=" + lat + "," + lng);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.setPackage("com.google.android.apps.maps");
            startActivity(intent);
        });

        txtPhone.setOnClickListener(v -> {
            if (!phone.equals("") && !phone.equals("No phone")) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone));
                startActivity(intent);
            }
        });

        txtWebsite.setOnClickListener(v -> {
            if (!website.equals("") && !website.equals("No website")) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(website));
                startActivity(intent);
            }
        });

        getPlaceDetails(placeId);
    }

    private void getPlaceDetails(String placeId) {

        String url =
                "https://maps.googleapis.com/maps/api/place/details/json?"
                        + "place_id=" + placeId
                        + "&fields=name,formatted_address,formatted_phone_number,rating,website,photo,geometry"
                        + "&key=" + API_KEY;

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request =
                new JsonObjectRequest(
                        Request.Method.GET,
                        url,
                        null,
                        response -> {
                            try {
                                org.json.JSONObject result =
                                        response.getJSONObject("result");

                                String name = result.optString("name", "No name");
                                address = result.optString("formatted_address", "No address");
                                phone = result.optString("formatted_phone_number", "No phone");
                                website = result.optString("website", "No website");
                                String rating = result.optString("rating", "NaN");

                                org.json.JSONObject location =
                                        result.getJSONObject("geometry")
                                                .getJSONObject("location");

                                lat = location.getDouble("lat");
                                lng = location.getDouble("lng");

                                txtName.setText(name);
                                txtAddress.setText(address);
                                txtPhone.setText(phone);
                                txtRating.setText("Rating: " + rating);
                                txtWebsite.setText(website);

                                if (result.has("photos")) {
                                    org.json.JSONArray photos =
                                            result.getJSONArray("photos");

                                    String photoRef =
                                            photos.getJSONObject(0)
                                                    .getString("photo_reference");

                                    String photoUrl =
                                            "https://maps.googleapis.com/maps/api/place/photo?"
                                                    + "maxwidth=600"
                                                    + "&photo_reference=" + photoRef
                                                    + "&key=" + API_KEY;

                                    Glide.with(this)
                                            .load(photoUrl)
                                            .into(imgPlace);
                                }

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        },
                        error -> error.printStackTrace());

        queue.add(request);
    }
}