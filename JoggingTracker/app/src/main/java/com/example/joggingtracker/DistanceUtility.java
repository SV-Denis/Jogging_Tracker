package com.example.joggingtracker;

public final class DistanceUtility {
     public static double calculateDistance(GPSPoint point1, GPSPoint point2) {
        //TODO: Add haversine formula
        int earthRadius = 6371;
        double p1lat = Math.toRadians(point1.getLatitude());
        double p2lat = Math.toRadians(point2.getLatitude());
        double p1Long =  Math.toRadians(point1.getLongitude());
        double p2Long =  Math.toRadians(point2.getLongitude());
        double dlat = p2lat - p1lat;
        double dLong = p2Long - p1Long;
        double part1 = Math.sin(dlat / 2) * Math.sin(dlat / 2);
        double part2 = Math.cos(p1lat) * Math.cos(p2lat);
        double part3 = Math.sin(dLong / 2) * Math.sin(dLong / 2);
        double a = part1 + part2 * part3;
        double c = 2  * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }
}
