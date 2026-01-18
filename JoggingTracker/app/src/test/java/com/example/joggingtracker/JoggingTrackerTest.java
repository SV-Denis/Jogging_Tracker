package com.example.joggingtracker;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests to satisfy Requirement 2.
 * These run on the PC to verify logic works without needing the emulator.
 */
public class JoggingTrackerTest {

    @Test
    public void testNewRunConstructor() {
        // This constructor is for STARTING a new run session
        Run run = new Run(5);
        assertEquals(5, run.getUserId());
        assertEquals(0.0, run.getDistance(), 0.001);
        assertEquals(0, run.getDuration());
        assertNotNull(run.getDate());
    }

    @Test
    public void testDatabaseRunConstructor() {
        // This constructor is for LOADING a run from the database
        Run run = new Run(101, 5, 3600, 5.5, "2023-10-27 10:00:00");
        assertEquals(101, run.getId());
        assertEquals(5, run.getUserId());
        assertEquals(3600, run.getDuration());
        assertEquals(5.5, run.getDistance(), 0.001);
        assertEquals("2023-10-27 10:00:00", run.getDate());
    }

    @Test
    public void testGPSPointConstructor() {
        GPSPoint point = new GPSPoint(45.0, 21.0);
        assertEquals(45.0, point.getLatitude(), 0.001);
        assertEquals(21.0, point.getLongitude(), 0.001);
    }

    @Test
    public void testLandmarkConstructor() {
        Landmark landmark = new Landmark(1, "Park", 45.7, 21.2);
        assertEquals("Park", landmark.getName());
        assertEquals(1, landmark.getId());
    }

    @Test
    public void testDistanceFunctionality() {
        // Point A and B are the same location
        GPSPoint p1 = new GPSPoint(45.0, 21.0);
        GPSPoint p2 = new GPSPoint(45.0, 21.0);
        double dist = DistanceUtility.calculateDistance(p1, p2);
        
        // Distance between identical points should be 0
        assertEquals(0.0, dist, 0.001);
    }
}
