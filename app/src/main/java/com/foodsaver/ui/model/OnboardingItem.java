package com.foodsaver.ui.model;

public class OnboardingItem {
    public final String title;
    public final String description;
    public final String mainEmoji;
    public final String float1;
    public final String float2;
    public final String float3;

    public OnboardingItem(String title, String description, String mainEmoji, String float1, String float2, String float3) {
        this.title = title;
        this.description = description;
        this.mainEmoji = mainEmoji;
        this.float1 = float1;
        this.float2 = float2;
        this.float3 = float3;
    }
}
