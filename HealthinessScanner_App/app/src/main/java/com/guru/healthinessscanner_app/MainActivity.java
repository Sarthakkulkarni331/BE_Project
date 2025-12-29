package com.guru.healthinessscanner_app;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    ImageView bakeryButton;
    ImageView biscuitsButton;
    ImageView chocolatesButton;
    ImageView Drinks;



    private TextView userNameTextView;
    private Button logoutButton, viewSavedProductsButton;
    private FirebaseAuth mAuth;





    @SuppressLint({"MissingInflatedId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        logoutButton = findViewById(R.id.button2);
        viewSavedProductsButton = findViewById(R.id.viewSavedProductsButton);
        userNameTextView = findViewById(R.id.welcome_text); // This line was missing

        bakeryButton = findViewById(R.id.category1_image);
        biscuitsButton = findViewById(R.id.category2_image);
        chocolatesButton = findViewById(R.id.category3_image);
        Drinks = findViewById(R.id.category4_image);

        // Fetch user details
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String email = user.getEmail();
            userNameTextView.setText("Welcome, " + email);
        } else {
            Toast.makeText(this, "User not found!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, loginActivity.class));
            finish();
        }


        bakeryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CategoryProductsActivity.class);
                intent.putExtra("category_name", "Bakery"); // This must match the JSON key
                startActivity(intent);
            }
        });

        biscuitsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CategoryProductsActivity.class);
                intent.putExtra("category_name", "Biscuits"); // This must match the JSON key
                startActivity(intent);
            }
        });

        chocolatesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CategoryProductsActivity.class);
                intent.putExtra("category_name", "Chocolates"); // This must match the JSON key
                startActivity(intent);
            }
        });

        Drinks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CategoryProductsActivity.class);
                intent.putExtra("category_name", "Drinks"); // This must match the JSON key
                startActivity(intent);
            }
        });


        viewSavedProductsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SavedProductsActivity.class));
            }
        });
        // Logout Button
        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, loginActivity.class));
            finish();
        });

        Button scanButton = findViewById(R.id.scan_button);
        scanButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ScannerActivity.class);
            startActivityForResult(intent, 1);
        });

    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            String barcode = data.getStringExtra("barcode_result");
            Toast.makeText(this, "Scanned: " + barcode, Toast.LENGTH_SHORT).show();
        }
    }

}
