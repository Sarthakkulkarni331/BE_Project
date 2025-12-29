package com.guru.healthinessscanner_app;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class HealthScoreActivity extends AppCompatActivity {

    TextView scoreValue, scoreCategory;
    TextView alternativesTitle, alternativesText;
    View backToMainBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_score);

        scoreValue = findViewById(R.id.scoreValue);
        scoreCategory = findViewById(R.id.scoreCategory);
        alternativesTitle = findViewById(R.id.alternativesTitle);
        alternativesText = findViewById(R.id.alternativesText);
        backToMainBtn = findViewById(R.id.backToMainBtn);

        // Receive health score and nutrition info from intent
        double score = getIntent().getDoubleExtra("health_score", -1.0);
        String productName = getIntent().getStringExtra("product_name");

        // If score not sent, calculate from nutrition values
        if (score == -1.0) {
            double sugar = getIntent().getDoubleExtra("sugar", 0.0);
            double fat = getIntent().getDoubleExtra("fat", 0.0);
            double salt = getIntent().getDoubleExtra("salt", 0.0);
            double energy = getIntent().getDoubleExtra("energy", 0.0);

            score = 100 - (sugar * 2 + fat * 1.5 + salt * 3 + energy * 0.05);
            if (score < 0) score = 0;
            if (score > 100) score = 100;
        }

        scoreValue.setText(String.format("%.2f", score));

        // Set score category text and color, decide if alternatives needed
        if (score >= 80) {
            scoreCategory.setText("Category: Excellent");
            scoreValue.setTextColor(Color.parseColor("#2E7D32")); // Dark Green
            hideAlternativesSection();
        } else if (score >= 60) {
            scoreCategory.setText("Category: Good");
            scoreValue.setTextColor(Color.parseColor("#388E3C")); // Green
            hideAlternativesSection();
        } else if (score >= 40) {
            scoreCategory.setText("Category: Average");
            scoreValue.setTextColor(Color.parseColor("#F9A825")); // Yellow
            fetchAlternatives(productName);
        } else {
            scoreCategory.setText("Category: Poor");
            scoreValue.setTextColor(Color.parseColor("#D32F2F")); // Red
            fetchAlternatives(productName);
        }

        backToMainBtn.setOnClickListener(v -> {
            Intent intent = new Intent(HealthScoreActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void hideAlternativesSection() {
        alternativesTitle.setVisibility(View.GONE);
        alternativesText.setVisibility(View.GONE);
    }

    private void fetchAlternatives(String productName) {
        alternativesTitle.setVisibility(View.VISIBLE);
        alternativesText.setVisibility(View.VISIBLE);
        alternativesText.setText("Loading alternatives...");

        if (productName == null || productName.isEmpty()) {
            alternativesText.setText("Product name not available.");
            return;
        }

        String url = "https://healthiness-ml-api.onrender.com/get_alternatives";  // Your actual API endpoint

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("product_name", productName);

            RequestQueue queue = Volley.newRequestQueue(this);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    jsonBody,
                    response -> {
                        try {
                            String alternatives = response.getString("alternatives");
                            alternativesText.setText(alternatives);
                        } catch (JSONException e) {
                            alternativesText.setText("Failed to parse alternatives.");
                        }
                    },
                    error -> {
                        alternativesText.setText("Error fetching alternatives.");
                    }
            );

            queue.add(request);

        } catch (JSONException e) {
            alternativesText.setText("Error forming request.");
        }
    }
}
