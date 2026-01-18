package com.example.joggingtracker;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.List;

public class RunActivity extends AppCompatActivity implements RunTracker.RunTrackerListener {

    private DatabaseHelper dbHelper;
    private EditText inputLatitude, inputLongitude;
    private TextView viewDistance;
    private Chronometer viewTimer;
    private RunTracker tracker;
    private int currentUserId;

    private MapView map = null;
    private Polyline pathLine;
    private Marker currentMarker;
    private Marker selectedMarker;
    
    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this));
        setContentView(R.layout.activity_run);

        currentUserId = getIntent().getIntExtra("USER_ID", -1);
        dbHelper = new DatabaseHelper(this);
        List<Landmark> allLandmarks = dbHelper.getAllLandmarks();

        tracker = new RunTracker(currentUserId, allLandmarks, this);

        inputLatitude = findViewById(R.id.input_latitude);
        inputLongitude = findViewById(R.id.input_longitude);
        viewDistance = findViewById(R.id.output_distance);
        viewTimer = findViewById(R.id.view_timer);
        Button btnReturn = findViewById(R.id.btn_back);
        Button btnCheckpoint = findViewById(R.id.btn_checkpoint);

        setupMap(allLandmarks);

        viewTimer.setVisibility(View.INVISIBLE);

        btnCheckpoint.setOnClickListener(v -> handleCheckpoint());
        btnReturn.setOnClickListener(v -> saveAndExit());
    }

    private void setupMap(List<Landmark> landmarks) {
        map = findViewById(R.id.map);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);

        IMapController mapController = map.getController();
        mapController.setZoom(15.0);

        GeoPoint timisoaraCenter = new GeoPoint(45.7507, 21.2230);
        mapController.setCenter(timisoaraCenter);

        for (Landmark landmark : landmarks) {
            displayLandmarkOnMap(landmark);
        }

        pathLine = new Polyline();
        pathLine.getOutlinePaint().setColor(Color.RED);
        pathLine.getOutlinePaint().setStrokeWidth(5f);
        map.getOverlayManager().add(pathLine);

        MapEventsReceiver mReceive = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                inputLatitude.setText(String.format("%.6f", p.getLatitude()));
                inputLongitude.setText(String.format("%.6f", p.getLongitude()));
                updateSelectedMarker(p);
                return true;
            }
            @Override
            public boolean longPressHelper(GeoPoint p) { return false; }
        };

        map.getOverlays().add(0, new MapEventsOverlay(mReceive));
    }

    private void displayLandmarkOnMap(Landmark landmark) {
        Marker lMarker = new Marker(map);
        lMarker.setPosition(new GeoPoint(landmark.getLat(), landmark.getLon()));
        lMarker.setTitle(landmark.getName());

        if (dbHelper.isLandmarkKnown(currentUserId, landmark.getId())) {
            lMarker.setIcon(getResources().getDrawable(android.R.drawable.presence_online));
            lMarker.setSubDescription("Status: Collected");
        } else {
            lMarker.setIcon(getResources().getDrawable(android.R.drawable.presence_away));
            lMarker.setSubDescription("Status: Uncollected");
        }
        
        map.getOverlays().add(lMarker);
    }

    private void updateSelectedMarker(GeoPoint p) {
        if (selectedMarker == null) {
            selectedMarker = new Marker(map);
            selectedMarker.setTitle("Selected Point");
            selectedMarker.setIcon(getResources().getDrawable(android.R.drawable.ic_menu_myplaces));
            map.getOverlays().add(selectedMarker);
        }
        selectedMarker.setPosition(p);
        map.invalidate();
    }

    private void handleCheckpoint() {
        String latText = inputLatitude.getText().toString();
        String longText = inputLongitude.getText().toString();

        if (latText.isEmpty() || longText.isEmpty()) {
            Toast.makeText(this, "Please enter coordinates", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double lat = Double.parseDouble(latText);
            double lon = Double.parseDouble(longText);

            if (!isRunning) {
                isRunning = true;
                viewTimer.setBase(SystemClock.elapsedRealtime());
                viewTimer.start();
                viewTimer.setVisibility(View.VISIBLE);
            }

            tracker.addCheckpoint(lat, lon);
            updateMap(lat, lon);

            if (selectedMarker != null) {
                map.getOverlays().remove(selectedMarker);
                selectedMarker = null;
            }

            inputLatitude.setText("");
            inputLongitude.setText("");

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid coordinate format", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateMap(double lat, double lon) {
        GeoPoint newPoint = new GeoPoint(lat, lon);
        if (currentMarker == null) {
            currentMarker = new Marker(map);
            currentMarker.setTitle("Current Position");
            map.getOverlays().add(currentMarker);
        }
        currentMarker.setPosition(newPoint);
        pathLine.addPoint(newPoint);
        map.getController().animateTo(newPoint);
        map.invalidate();
    }

    private void saveAndExit() {
        // USE A PURE JAVA THREAD FOR DB OPERATIONS (Requirement 3)
        new Thread(new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    viewTimer.stop();
                    long elapsedMillis = SystemClock.elapsedRealtime() - viewTimer.getBase();
                    tracker.getCurrentRun().setDuration(elapsedMillis);
                }

                Run currentRun = tracker.getCurrentRun();
                boolean success = dbHelper.addRun(currentRun);
                if (success) {
                    dbHelper.updateUserStatistics(currentRun);
                }

                // Switch back to UI thread for navigation/toasts
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (success) {
                            Toast.makeText(RunActivity.this, "Run saved successfully!", Toast.LENGTH_SHORT).show();
                        }
                        // Return to the existing HomeActivity in the backstack
                        finish();
                    }
                });
            }
        }).start();
    }

    @Override
    public void onLandmarkDiscovered(Landmark landmark) {
        if (!dbHelper.isLandmarkKnown(currentUserId, landmark.getId())) {
            if (dbHelper.addKnownLandmark(currentUserId, landmark.getId())) {
                Toast.makeText(this, "⭐ Found: " + landmark.getName(), Toast.LENGTH_SHORT).show();
                
                map.getOverlays().removeIf(o -> o instanceof Marker && !o.equals(currentMarker) && !o.equals(selectedMarker));
                List<Landmark> allLandmarks = dbHelper.getAllLandmarks();
                for (Landmark l : allLandmarks) {
                    displayLandmarkOnMap(l);
                }
                map.invalidate();
            }
        }
    }

    @Override
    public void onDistanceUpdated(double totalDistance) {
        viewDistance.setText(String.format("Distance: %.2f km", totalDistance));
    }

    @Override protected void onResume() { super.onResume(); if (map != null) map.onResume(); }
    @Override protected void onPause() { super.onPause(); if (map != null) map.onPause(); }
}
