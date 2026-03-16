package com.foodsaver.ui.model;

public class DraftReservationItem {
    public final String panierId;
    public final String panierTitle;
    public final String commerceId;
    public final String commerceName;
    public final String merchantId;
    public final double unitPrice;
    public final int quantity;
    public final String imageUrl;

    public DraftReservationItem(String panierId, String panierTitle, String commerceId, String commerceName, String merchantId, double unitPrice, int quantity, String imageUrl) {
        this.panierId = panierId;
        this.panierTitle = panierTitle;
        this.commerceId = commerceId;
        this.commerceName = commerceName;
        this.merchantId = merchantId;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
    }
}
