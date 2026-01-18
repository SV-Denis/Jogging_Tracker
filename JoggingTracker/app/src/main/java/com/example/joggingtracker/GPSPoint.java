package com.example.joggingtracker;

public class GPSPoint {
    private long timestamp;
    private double latitude;
    private double longitude;
    public GPSPoint(double latitude, double longitude) {
        this.timestamp = System.currentTimeMillis();;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    public double getLatitude() {
        return latitude;
    }
    public long getTimestamp() {
        return timestamp;
    }
    public double getLongitude() {
        return longitude;
    }
}
