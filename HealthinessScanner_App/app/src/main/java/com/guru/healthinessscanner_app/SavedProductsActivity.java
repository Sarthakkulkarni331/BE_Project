package com.guru.healthinessscanner_app;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import java.util.ArrayList;
import com.guru.healthinessscanner_app.SavedProductAdapter;


public class SavedProductsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SavedProductAdapter productAdapter; // Change here
    private ArrayList<ProductModel> productList;
    private DatabaseReference userProductsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_products);

        recyclerView = findViewById(R.id.recyclerViewProducts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        productList = new ArrayList<>();
        productAdapter = new SavedProductAdapter(this, productList); // Change here
        recyclerView.setAdapter(productAdapter);

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        userProductsRef = FirebaseDatabase.getInstance().getReference("users")
                .child(userId)
                .child("scanned_products");

        loadProductsFromFirebase();
    }


    private void loadProductsFromFirebase() {
        userProductsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                productList.clear();
                for (DataSnapshot productSnap : snapshot.getChildren()) {
                    ProductModel model = productSnap.getValue(ProductModel.class);
                    productList.add(model);
                }
                productAdapter.notifyDataSetChanged();

                if (productList.isEmpty()) {
                    Toast.makeText(SavedProductsActivity.this, "No products found!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SavedProductsActivity.this, "Failed to load products", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
