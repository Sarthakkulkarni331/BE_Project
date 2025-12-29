package com.guru.healthinessscanner_app;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class SavedProductAdapter extends RecyclerView.Adapter<SavedProductAdapter.ViewHolder> {

    private Context context;
    private ArrayList<ProductModel> productList;

    public SavedProductAdapter(Context context, ArrayList<ProductModel> productList) {
        this.context = context;
        this.productList = productList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, brand;
        ImageView productImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.productName);
            brand = itemView.findViewById(R.id.productBrand);
            productImage = itemView.findViewById(R.id.productImage);
        }
    }

    @NonNull
    @Override
    public SavedProductAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SavedProductAdapter.ViewHolder holder, int position) {
        ProductModel model = productList.get(position);
        holder.name.setText(model.productName);
        holder.brand.setText(model.brand);

        // Load image from URL
        Glide.with(context)
                .load(model.imageUrl)
                .placeholder(R.drawable.user_icon)
                .into(holder.productImage);

        holder.itemView.setOnClickListener(v -> {
            // Pass barcode or other info to ProductDetails or HealthScoreActivity if needed
            Intent intent = new Intent(context, ProductDetailsActivity.class);
            intent.putExtra("barcode_result", model.barcode);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }
}
