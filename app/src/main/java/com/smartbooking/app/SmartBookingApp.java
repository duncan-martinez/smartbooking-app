package com.smartbooking.app;

import android.app.Application;

import com.smartbooking.app.api.ApiClient;

public class SmartBookingApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ApiClient.init(this);
    }
}
