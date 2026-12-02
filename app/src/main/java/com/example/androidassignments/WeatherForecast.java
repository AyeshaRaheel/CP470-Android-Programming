package com.example.androidassignments;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.util.Xml;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.xmlpull.v1.XmlPullParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class WeatherForecast extends AppCompatActivity {

    private static final String ACTIVITY_NAME = "WeatherForecast";

    private ImageView weatherImage;
    private TextView currentTempText;
    private TextView minTempText;
    private TextView maxTempText;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_weather_forecast);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        weatherImage = findViewById(R.id.weatherImage);
        currentTempText = findViewById(R.id.currentTemp);
        minTempText = findViewById(R.id.minTemp);
        maxTempText = findViewById(R.id.maxTemp);
        progressBar = findViewById(R.id.progressBar);

        progressBar.setVisibility(View.VISIBLE);

        String city = getIntent().getStringExtra("city");
        if (city == null) {
            city = "Ottawa";
        }
        setTitle(city);

        String url = "http://api.openweathermap.org/data/2.5/weather?q=" + Uri.encode(city) + ",ca&APPID=79cecf493cb6e52d25bb7b7050ff723c&mode=xml&units=metric";
        Log.i(ACTIVITY_NAME, "URL: " + url);
        new ForecastQuery().execute(url);
    }

    public boolean fileExistance(String fname) {
        File file = getBaseContext().getFileStreamPath(fname);
        return file.exists();
    }

    private class ForecastQuery extends AsyncTask<String, Integer, String> {

        private String minTemp;
        private String maxTemp;
        private String currentTemp;
        private Bitmap picture;

        @Override
        protected String doInBackground(String... args) {
            try {
                URL url = new URL(args[0]);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setReadTimeout(10000);
                conn.setConnectTimeout(15000);
                conn.setRequestMethod("GET");
                conn.setDoInput(true);
                conn.connect();
                InputStream in = conn.getInputStream();

                XmlPullParser parser = Xml.newPullParser();
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
                parser.setInput(in, null);
                parser.nextTag();

                String iconName = null;

                while (parser.next() != XmlPullParser.END_DOCUMENT) {
                    if (parser.getEventType() != XmlPullParser.START_TAG) {
                        continue;
                    }
                    String name = parser.getName();
                    if (name.equals("temperature")) {
                        currentTemp = parser.getAttributeValue(null, "value");
                        publishProgress(25);
                        minTemp = parser.getAttributeValue(null, "min");
                        publishProgress(50);
                        maxTemp = parser.getAttributeValue(null, "max");
                        publishProgress(75);
                    } else if (name.equals("weather")) {
                        iconName = parser.getAttributeValue(null, "icon");
                    }
                }
                in.close();

                Log.i(ACTIVITY_NAME, "Current: " + currentTemp + " Min: " + minTemp + " Max: " + maxTemp + " Icon: " + iconName);

                if (iconName != null) {
                    String fileName = iconName + ".png";
                    Log.i(ACTIVITY_NAME, "Looking for file: " + fileName);

                    if (fileExistance(fileName)) {
                        Log.i(ACTIVITY_NAME, "Found " + fileName + " locally");
                        FileInputStream fis = null;
                        try {
                            fis = openFileInput(fileName);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }
                        picture = BitmapFactory.decodeStream(fis);
                    } else {
                        Log.i(ACTIVITY_NAME, "Did not find " + fileName + " locally, downloading it");
                        String imageURL = "https://openweathermap.org/img/w/" + iconName + ".png";
                        picture = HTTPUtils.getImage(imageURL);
                        if (picture != null) {
                            FileOutputStream outputStream = openFileOutput(fileName, Context.MODE_PRIVATE);
                            picture.compress(Bitmap.CompressFormat.PNG, 80, outputStream);
                            outputStream.flush();
                            outputStream.close();
                        }
                    }
                    publishProgress(100);
                }
            } catch (Exception e) {
                Log.e(ACTIVITY_NAME, "Error: " + e.getMessage());
            }
            return "Done";
        }

        @Override
        protected void onProgressUpdate(Integer... value) {
            progressBar.setVisibility(View.VISIBLE);
            progressBar.setProgress(value[0]);
        }

        @Override
        protected void onPostExecute(String result) {
            if (currentTemp != null) {
                currentTempText.setText(getString(R.string.current_temp, currentTemp + "°C"));
                minTempText.setText(getString(R.string.min_temp, minTemp + "°C"));
                maxTempText.setText(getString(R.string.max_temp, maxTemp + "°C"));
            }
            if (picture != null) {
                weatherImage.setImageBitmap(picture);
            }
            progressBar.setVisibility(View.INVISIBLE);
        }
    }
}