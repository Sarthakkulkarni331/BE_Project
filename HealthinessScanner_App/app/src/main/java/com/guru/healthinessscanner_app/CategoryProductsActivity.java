package com.guru.healthinessscanner_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Scanner;

public class CategoryProductsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<ProductItem> productList = new ArrayList<>();
    ProductAdapter adapter;
    TextView categoryTitle;
    TextView noProductsTextView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_products);

        recyclerView = findViewById(R.id.recyclerViewCategoryProducts);
        categoryTitle = findViewById(R.id.categoryTitleTextView);

        noProductsTextView = findViewById(R.id.noProductsTextView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        String categoryName = getIntent().getStringExtra("category_name");
        categoryTitle.setText("Category: " + categoryName);

        loadProductsFromJson(categoryName);
    }

    private void loadProductsFromJson(String categoryName) {
        try {
            InputStream is = getAssets().open("products_by_category.json");
            Scanner scanner = new Scanner(is).useDelimiter("\\A");
            String jsonString = scanner.hasNext() ? scanner.next() : "";

            JSONObject root = new JSONObject(jsonString);
            JSONArray items = root.getJSONArray(categoryName); // ["Bakery"]

            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.getJSONObject(i);
                String name = item.getString("name");
                String image = item.getString("image");
                String description = item.getString("description");

                productList.add(new ProductItem("Choco Bar", "Sweet Chocolate", "choco_bar_image", 12.5, 8.0, 0.4, 250));
            }

            if (productList.isEmpty()) {
                recyclerView.setVisibility(RecyclerView.GONE);
                noProductsTextView.setVisibility(TextView.VISIBLE);
            } else {
                noProductsTextView.setVisibility(TextView.GONE);
                recyclerView.setVisibility(RecyclerView.VISIBLE);

                adapter = new ProductAdapter(this, productList); // ✅ Correct
                recyclerView.setAdapter(adapter);
            }


        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading products", Toast.LENGTH_SHORT).show();
        }
    }

    private void onProductClicked(ProductItem item) {
        // Dummy nutrition values (replace with actual if needed)
        double sugar = 5.0, fat = 2.5, salt = 0.3, energy = 180.0;

        Intent intent = new Intent(this, HealthScoreActivity.class);
        intent.putExtra("sugar", sugar);
        intent.putExtra("fat", fat);
        intent.putExtra("salt", salt);
        intent.putExtra("energy", energy);
        startActivity(intent);
    }
}
