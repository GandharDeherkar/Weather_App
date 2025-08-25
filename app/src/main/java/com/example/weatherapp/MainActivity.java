package com.example.weatherapp;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    Button searchBtn;
    EditText cityET, coET;
    TextView dataTv;
    ProgressBar pr;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        searchBtn = findViewById(R.id.search);
        cityET = findViewById(R.id.cityname);
        dataTv = findViewById(R.id.data);
        pr = findViewById(R.id.progress);
        coET = findViewById(R.id.country);

        // ✅ Fix: Hide progress bar when app starts
        pr.setVisibility(View.GONE);

        searchBtn.setOnClickListener(v -> {
            pr.setVisibility(View.VISIBLE);
            String city = cityET.getText().toString().trim();
            String country = coET.getText().toString().trim().toUpperCase();

            if (!city.isEmpty() && !country.isEmpty()) {
                searchWeatherData(city, country);
            } else {
                Toast.makeText(this, "Please enter both city and country", Toast.LENGTH_SHORT).show();
                pr.setVisibility(View.GONE);
            }
        });
    }

    private void searchWeatherData(String cityName, String countryName) {
        new Thread(() -> {
            String apiKey = "88fd7decca6cb99d4ef2af211d232d38";
            String urlString = "https://api.openweathermap.org/data/2.5/weather?q=" + cityName + "," + countryName + "&appid=" + apiKey;
            try {
                URL url = new URL(urlString);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setConnectTimeout(5000);
                con.setReadTimeout(5000);

                BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();
                parseWeatherData(result.toString(), countryName);

            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    pr.setVisibility(View.GONE);
                });
            }
        }).start();
    }

    private void parseWeatherData(String result, String userCountry) {
        try {
            JSONObject jsonObject = new JSONObject(result);
            JSONObject sys = jsonObject.getJSONObject("sys");
            final String apiCountry = sys.getString("country");

            if (!apiCountry.equalsIgnoreCase(userCountry)) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "City not found in given country!", Toast.LENGTH_SHORT).show();
                    pr.setVisibility(View.GONE);
                });
                return;
            }

            JSONObject main = jsonObject.getJSONObject("main");
            final double temperature = main.getDouble("temp") - 273.15; // convert to Celsius
            JSONArray weatherArray = jsonObject.getJSONArray("weather");
            final String description = weatherArray.getJSONObject(0).getString("description");

            runOnUiThread(() -> {
                dataTv.setText("Temperature: " + String.format("%.2f", temperature) + " °C\nCondition: " + description);
                pr.setVisibility(View.GONE);
            });

        } catch (Exception e) {
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this, "Parsing Error!", Toast.LENGTH_SHORT).show();
                pr.setVisibility(View.GONE);
            });
        }
    }
}
