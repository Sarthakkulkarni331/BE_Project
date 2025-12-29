// Your existing package and imports...
package com.guru.healthinessscanner_app;

import android.graphics.drawable.Drawable;
import android.widget.Button;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;

public class ProductDetailsActivity extends AppCompatActivity {

    TextView productName, brandName, nutrition;
    ImageView productImage;

    String barcodeValue;
    View scanAgainButton;
    View backToHomeButton;

    Button btnHealthScore;
    String nutritionJsonString = "";
    private String currentCategory = "unknown";
    private String extractedProductName = ""; // ✅ Save for passing to HealthScoreActivity

    private double safeParse(JSONObject json, String key) {
        try {
            return Double.parseDouble(json.optString(key, "-1"));
        } catch (Exception e) {
            return -1;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        productName = findViewById(R.id.productNameTextView);
        brandName = findViewById(R.id.productBrandTextView);
        nutrition = findViewById(R.id.productNutritionTextView);
        productImage = findViewById(R.id.productImageView);
        scanAgainButton = findViewById(R.id.scanAgainButton);
        backToHomeButton = findViewById(R.id.backToHomeButton);
        btnHealthScore = findViewById(R.id.checkHealthButton);

        barcodeValue = getIntent().getStringExtra("barcode_result");

        scanAgainButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailsActivity.this, ScannerActivity.class);
            startActivity(intent);
            finish();
        });

        backToHomeButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailsActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        if (barcodeValue != null) {
            fetchProductDetails(barcodeValue);
        } else {
            Toast.makeText(this, "No barcode found!", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnHealthScore.setOnClickListener(v -> {
            if (nutritionJsonString.isEmpty()) {
                Toast.makeText(this, "Nutrition data not available", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                JSONObject nutritionJson = new JSONObject(nutritionJsonString);
                double sugar = nutritionJson.optDouble("sugars_100g", -1);
                double fat = nutritionJson.optDouble("fat_100g", -1);
                double salt = nutritionJson.optDouble("salt_100g", -1);
                double energy = nutritionJson.optDouble("energy_100g", -1);

                Log.d("Nutrition_Parsed", "Sugar: " + sugar + ", Fat: " + fat + ", Salt: " + salt + ", Energy: " + energy);

                if (sugar == -1 || fat == -1 || salt == -1 || energy == -1) {
                    Toast.makeText(this, "Missing nutrition values", Toast.LENGTH_SHORT).show();
                    return;
                }

                sendToMLModel(sugar, fat, salt, energy);

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error parsing nutrition info", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchProductDetails(String barcode) {
        String url = "https://world.openfoodfacts.org/api/v0/product/" + barcode + ".json";
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getInt("status") == 1) {
                            JSONObject product = response.getJSONObject("product");

                            String name = product.optString("product_name", "N/A");
                            String brand = product.optString("brands", "N/A");
                            String imageUrl = product.optString("image_url", "");
                            JSONObject nutrimentsObj = product.getJSONObject("nutriments");

                            nutritionJsonString = nutrimentsObj.toString();
                            nutrition.setText("Nutrition: " + nutritionJsonString);

                            productName.setText("Name: " + name);
                            brandName.setText("Brand: " + brand);
                            extractedProductName = name;  // ✅ Store for intent

                            if (!imageUrl.isEmpty()) {
                                Glide.with(this).load(imageUrl).into(productImage);
                            }

                            JSONArray categoriesArray = product.optJSONArray("categories_tags");
                            String category = "Unknown";

                            if (categoriesArray != null && categoriesArray.length() > 0) {
                                String rawCategory = categoriesArray.optString(0);
                                if (rawCategory.startsWith("en:")) {
                                    category = rawCategory.substring(3).trim();
                                }
                            }

                            currentCategory = category;
                            saveToFirebase(barcode, name, brand, imageUrl, category);
                        } else {
                            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to fetch data", Toast.LENGTH_SHORT).show();
                });

        queue.add(request);
    }

    private void saveToFirebase(String barcode, String name, String brand, String imageUrl, String category) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseDatabase.getInstance().getReference("users")
                .child(userId)
                .child("scanned_products")
                .child(barcode)
                .setValue(new ProductModel(barcode, name, brand, imageUrl, category));
    }

    private void sendToMLModel(double sugar, double fat, double salt, double energy) {
        String url = "https://healthiness-ml-api.onrender.com/predict";
        JSONObject requestBody = new JSONObject();

        try {
            requestBody.put("sugar", sugar);
            requestBody.put("fat", fat);
            requestBody.put("salt", salt);
            requestBody.put("energy", energy);
        } catch (Exception e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, requestBody,
                response -> {
                    try {
                        double score = response.getDouble("health_score");
                        Log.d("ML_API_RESPONSE", "Health Score: " + score);

                        // ✅ Launch HealthScoreActivity with score AND product name
                        Intent intent = new Intent(ProductDetailsActivity.this, HealthScoreActivity.class);
                        intent.putExtra("health_score", score);
                        intent.putExtra("product_name", extractedProductName); // ✅ Send product name
                        startActivity(intent);

                        if (score < 50) {
                            showAlternativeSuggestions(currentCategory);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error reading response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Health score API failed", Toast.LENGTH_SHORT).show();
                });

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    private void showAlternativeSuggestions(String category) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Better Alternatives");

        ScrollView scrollView = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        scrollView.addView(container);

        try {
            InputStream is = getAssets().open("alternatives.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String jsonStr = new String(buffer, "UTF-8");

            JSONArray alternativesArray = new JSONArray(jsonStr);
            for (int i = 0; i < alternativesArray.length(); i++) {
                JSONObject obj = alternativesArray.getJSONObject(i);
                if (obj.getString("category").equalsIgnoreCase(category)) {
                    View suggestionView = getLayoutInflater().inflate(R.layout.suggestions_section, null);
                    TextView title = suggestionView.findViewById(R.id.suggestionTitle);
                    TextView desc = suggestionView.findViewById(R.id.suggestionDescription);
                    ImageView image = suggestionView.findViewById(R.id.suggestionImage);

                    title.setText(obj.getString("name"));
                    desc.setText(obj.getString("description"));

                    InputStream imgStream = getAssets().open(obj.getString("image"));
                    Drawable drawable = Drawable.createFromStream(imgStream, null);
                    image.setImageDrawable(drawable);

                    container.addView(suggestionView);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading suggestions", Toast.LENGTH_SHORT).show();
        }

        builder.setView(scrollView);
        builder.setPositiveButton("Close", null);
        builder.show();
    }
}
