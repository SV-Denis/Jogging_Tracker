package com.example.joggingtracker;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Date;

public class Run implements Savable {
    private int id;
    private int userId;
    private String date;
    private long duration;
    private double distance;
    private List<GPSPoint> path;

    public Run(int userId) {
        this.userId = userId;
        this.duration = 0;
        this.distance = 0;
        this.path = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        this.date = sdf.format(new Date());
    }

    public Run(int id, int userId, long duration, double distance, String date) {
        this.id = id;
        this.userId = userId;
        this.duration = duration;
        this.distance = distance;
        this.date = date;
        this.path = new ArrayList<>();
    }

    public int getId() { return id;}
    public int getUserId() { return userId;}
    public long getDuration() { return duration; }
    public double getDistance() { return distance; }
    public String getDate() { return date; }
    public List<GPSPoint> getPath() { return path; }

    public void setDate(String date) { this.date = date; }

    public void setDuration(long duration) {
        if (duration >= 0) {
            this.duration = duration;
        } else {
            System.out.println("Invalid duration");
        }
    }

    public void setDistance(double distance) {
        if (distance >= 0) {
            this.distance = distance;
        } else {
            System.out.println("Invalid distance");
        }
    }

    public void addGPSPoint(GPSPoint newPoint) {
        if (path.size() > 0) {
            GPSPoint lastPoint = path.get(path.size() - 1);
            double segmentDist = DistanceUtility.calculateDistance(lastPoint, newPoint);
            this.distance = this.distance + segmentDist;
            duration = newPoint.getTimestamp() - path.get(0).getTimestamp();
        }
        path.add(newPoint);
    }

    public String toCSV() {
        return String.format("%d,%.2f", duration, distance);
    }
}
