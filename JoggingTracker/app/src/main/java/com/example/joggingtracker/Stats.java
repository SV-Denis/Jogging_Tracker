package com.example.joggingtracker;

public class Stats implements Updateable {
    private int userId;
    private double totalDistance;
    private long totalTime;
    private double longestRun;
    public Stats(int userId, double totalDistance, long totalTime,  double longestRun) {
        setTotalDistance(totalDistance);
        setUserId(userId);
        setTotalTime(totalTime);
        setLongestRun(longestRun);
    }
    public void setUserId(int userId) {
        this.userId = userId;
    }
    public void setTotalTime(long totalTime) {
        if (totalTime >= 0)
        {
            this.totalTime = totalTime;
        }
        else
        {
            System.out.println("Invalid time");
        }
    }
    public void setTotalDistance(double totalDistance) {
        if (totalDistance >= 0)
        {
            this.totalDistance = totalDistance;
        }
        else
        {
            System.out.println("Invalid distance");
        }
    }
    public void setLongestRun(double longestRun) {
        if (longestRun >= 0)
        {
            this.longestRun = longestRun;
        }
        else
            {
            System.out.println("Invalid run");
            }
    }
    public int getUserId() {
        return userId;
    }
    public long getTotalTime() {
        return totalTime;
    }
    public double getTotalDistance() {
        return totalDistance;
    }
    public double getLongestRun() {
        return longestRun;
    }
    //TODO: implement logic
    public void updateStats(Run run) {
        setTotalTime(totalTime + run.getDuration());
        setTotalDistance(totalDistance + run.getDistance());
        if(longestRun == 0)
        {
            setLongestRun(run.getDistance());
        } else if (longestRun < run.getDistance()) {
            setLongestRun(run.getDistance());
        }
    }
}

