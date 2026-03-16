package com.foodsaver.data.remote;

public class NotificationRequest {
    public String target;
    public boolean topic;
    public String title;
    public String body;
    public String type;
    public String commerceId;
    public long createdAt;

    public NotificationRequest() {
    }

    public NotificationRequest(String target, boolean topic, String title, String body, String type, String commerceId) {
        this.target = target;
        this.topic = topic;
        this.title = title;
        this.body = body;
        this.type = type;
        this.commerceId = commerceId;
        this.createdAt = System.currentTimeMillis();
    }
}
