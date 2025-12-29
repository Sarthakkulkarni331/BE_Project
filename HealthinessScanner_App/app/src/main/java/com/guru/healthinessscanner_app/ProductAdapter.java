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

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private Context context;
    private ArrayList<ProductItem> productList;

    public ProductAdapter(Context context, ArrayList<ProductItem> productList) {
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
    public ProductAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductAdapter.ViewHolder holder, int position) {
        ProductItem model = productList.get(position);
        holder.name.setText(model.name);
        holder.brand.setText(model.description); // Using description as brand substitute

        int imageResId = context.getResources().getIdentifier(model.imageName, "drawable", context.getPackageName());

        Glide.with(context)
                .load(imageResId)
                .placeholder(R.drawable.user_icon)
                .into(holder.productImage);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, HealthScoreActivity.class);
            intent.putExtra("sugar", model.sugar);
            intent.putExtra("fat", model.fat);
            intent.putExtra("salt", model.salt);
            intent.putExtra("energy", model.energy);
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return productList.size();
    }
}
