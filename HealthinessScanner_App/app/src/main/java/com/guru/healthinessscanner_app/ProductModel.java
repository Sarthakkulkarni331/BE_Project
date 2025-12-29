    package com.guru.healthinessscanner_app;

    public class ProductModel {
        public String productName;
        public String brand;
        public String barcode;
        public String imageUrl;

        public String category;

        public ProductModel() {
        }

        public ProductModel(String barcode, String productName,  String brand, String imageUrl, String category) {
            this.productName = productName;
            this.brand = brand;
            this.barcode = barcode;
            this.imageUrl = imageUrl;
            this.category = category;
        }

        // Getters & Setters if needed
    }
