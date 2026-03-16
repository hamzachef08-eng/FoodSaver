package com.foodsaver.domain.model;

public class MerchantStats {
    public int soldBaskets;
    public double revenue;
    public int reservationsCount;
    public int pendingReservations;
    public double avgOrderValue;

    public MerchantStats(int soldBaskets, double revenue, int reservationsCount, int pendingReservations, double avgOrderValue) {
        this.soldBaskets = soldBaskets;
        this.revenue = revenue;
        this.reservationsCount = reservationsCount;
        this.pendingReservations = pendingReservations;
        this.avgOrderValue = avgOrderValue;
    }
}
