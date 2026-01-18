package com.example.joggingtracker;

import java.util.List;

/**
 * Pure Java class to handle the logic of a jogging session.
 * This class is independent of Android UI and handles business logic,
 * making it easier to test and follow clean coding principles.
 */
public class RunTracker {

    /**
     * Interface to communicate events back to the UI (Activity).
     * This is a standard Java Observer pattern.
     */
    public interface RunTrackerListener {
        void onLandmarkDiscovered(Landmark landmark);
        void onDistanceUpdated(double totalDistance);
    }

    private final Run currentRun;
    private final List<Landmark> allLandmarks;
    private final RunTrackerListener listener;
    private final int userId;

    private static final double PROXIMITY_THRESHOLD_KM = 0.05; // 50 meters

    public RunTracker(int userId, List<Landmark> landmarks, RunTrackerListener listener) {
        this.userId = userId;
        this.allLandmarks = landmarks;
        this.listener = listener;
        this.currentRun = new Run(userId);
    }

    /**
     * Processes a new GPS coordinate.
     * Updates the run distance and checks for nearby landmarks.
     */
    public void addCheckpoint(double lat, double lon) {
        GPSPoint newPoint = new GPSPoint(lat, lon);
        currentRun.addGPSPoint(newPoint);

        // Notify listener about distance change
        if (listener != null) {
            listener.onDistanceUpdated(currentRun.getDistance());
        }

        // Check for landmarks
        checkForLandmarks(lat, lon);
    }

    private void checkForLandmarks(double currentLat, double currentLon) {
        if (allLandmarks == null) return;

        GPSPoint currentPosition = new GPSPoint(currentLat, currentLon);

        for (Landmark landmark : allLandmarks) {
            GPSPoint landmarkPosition = new GPSPoint(landmark.getLat(), landmark.getLon());
            double distance = DistanceUtility.calculateDistance(currentPosition, landmarkPosition);

            if (distance < PROXIMITY_THRESHOLD_KM) {
                if (listener != null) {
                    listener.onLandmarkDiscovered(landmark);
                }
            }
        }
    }

    public Run getCurrentRun() {
        return currentRun;
    }
}
