package com.foodsaver.ui.model;

public class RestaurantUiModel {
    public final String commerceId;
    public final String merchantId;
    public final String name;
    public final String description;
    public final String address;
    public final double rating;
    public final String imageUrl;
    public final String category;

    public RestaurantUiModel(
        String commerceId,
        String merchantId,
        String name,
        String description,
        String address,
        double rating,
        String imageUrl,
        String category
    ) {
        this.commerceId = commerceId;
        this.merchantId = merchantId;
        this.name = name;
        this.description = description;
        this.address = address;
        this.rating = rating;
        this.imageUrl = imageUrl;
        this.category = category;
    }

    public RestaurantUiModel(String name, double rating, String imageUrl, String category) {
        this("", "", name, "", "", rating, imageUrl, category);
    }
}
