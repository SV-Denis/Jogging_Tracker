package com.example.joggingtracker;

public class TimeFormat
{
    public static String formatTime(long millis) {
        long seconds = millis / 1000;
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long remainingSeconds = seconds % 60;

        // Use String.format to ensure leading zeros (e.g., 5 becomes 05)
        return String.format("%02d:%02d:%02d", hours, minutes, remainingSeconds);
    }
}
