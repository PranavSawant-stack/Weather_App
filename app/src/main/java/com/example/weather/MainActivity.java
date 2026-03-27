
package com.example.weather;

import androidx.appcompat.app.AppCompatActivity;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutionException;

public class MainActivity extends AppCompatActivity {
    TextView CityName;
    Button search;
    TextView show;
    String url;

    class GetWeather extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... urls) {
            StringBuilder result = new StringBuilder();
            try {
                URL url = new URL(urls[0]);
                HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.connect();

                InputStream inputStream = urlConnection.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line).append("\n");
                }
                return result.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            if (result == null) {
                show.setText("Error fetching data.");
                return;
            }

            try {
                JSONObject jsonObject = new JSONObject(result);
                JSONObject main = jsonObject.getJSONObject("main");

                String weatherInfo = "Temperature: " + main.getString("temp") + "°C\n"
                        + "Feels Like: " + main.getString("feels_like") + "°C\n"
                        + "Max Temp: " + main.getString("temp_max") + "°C\n"
                        + "Min Temp: " + main.getString("temp_min") + "°C\n"
                        + "Pressure: " + main.getString("pressure") + " hPa\n"
                        + "Humidity: " + main.getString("humidity") + "%";

                show.setText(weatherInfo);
            } catch (Exception e) {
                e.printStackTrace();
                show.setText("Error parsing weather data.");
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        CityName = findViewById(R.id.CityName);
        search = findViewById(R.id.search);
        show = findViewById(R.id.weather);

        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String city = CityName.getText().toString().trim();
                if (city.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Enter City", Toast.LENGTH_SHORT).show();
                    return;
                }

                // ✅ API URL with the given API key
                url = "https://api.openweathermap.org/data/2.5/weather?q=" + city
                        + "&appid=e868c74f82dedc3e814fde19d6e05dbd&units=metric";

                try {
                    GetWeather task = new GetWeather();
                    String temp = task.execute(url).get();
                    if (temp == null) {
                        show.setText("Unable to find weather for " + city);
                    }
                } catch (ExecutionException | InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
