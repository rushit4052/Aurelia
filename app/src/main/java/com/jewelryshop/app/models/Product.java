package com.jewelryshop.app.models;

import android.content.Context;

public class Product {
    private int id;
    private String name;
    private String category;
    private String imageName;
    private double weight;
    private double pricePerGram;
    private double finalPrice;
    private String description;
    private int stock;
    private int isFeatured;
    private int isNewArrival;

    public Product() {}

    public Product(int id, String name, String category, String imageName,
                   double weight, double pricePerGram, double finalPrice,
                   String description, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.imageName = imageName;
        this.weight = weight;
        this.pricePerGram = pricePerGram;
        this.finalPrice = finalPrice;
        this.description = description;
        this.stock = stock;
    }

    public Product(int id, String name, String category, String imageName,
                   double weight, double pricePerGram, double finalPrice,
                   String description, int stock, int isFeatured, int isNewArrival) {
        this(id, name, category, imageName, weight, pricePerGram, finalPrice, description, stock);
        this.isFeatured = isFeatured;
        this.isNewArrival = isNewArrival;
    }

    public int getImageResourceId(Context context) {
        return context.getResources().getIdentifier(
                imageName, "drawable", context.getPackageName());
    }

    public String getStockStatus() {
        if (stock <= 0) return "Out of Stock";
        if (stock <= 3) return "Low Stock";
        return "In Stock";
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImageName() { return imageName; }
    public void setImageName(String imageName) { this.imageName = imageName; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public double getPricePerGram() { return pricePerGram; }
    public void setPricePerGram(double pricePerGram) { this.pricePerGram = pricePerGram; }

    public double getFinalPrice() { return finalPrice; }
    public void setFinalPrice(double finalPrice) { this.finalPrice = finalPrice; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getIsFeatured() { return isFeatured; }
    public void setIsFeatured(int isFeatured) { this.isFeatured = isFeatured; }

    public int getIsNewArrival() { return isNewArrival; }
    public void setIsNewArrival(int isNewArrival) { this.isNewArrival = isNewArrival; }
}
