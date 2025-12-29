package com.guru.healthinessscanner_app;

public class ProductItem {
    public String name, description, imageName;
    public double sugar, fat, salt, energy;

    public ProductItem(String name, String description, String imageName,
                       double sugar, double fat, double salt, double energy) {
        this.name = name;
        this.description = description;
        this.imageName = imageName;
        this.sugar = sugar;
        this.fat = fat;
        this.salt = salt;
        this.energy = energy;
    }
}
