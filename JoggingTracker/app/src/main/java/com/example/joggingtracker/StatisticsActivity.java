package com.example.joggingtracker;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class StatisticsActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;
    Button btn_return;
    Stats userStats;
    TextView totalDistance;
    TextView totalDuration;
    TextView longestRun;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        int userId = getIntent().getIntExtra("USER_ID", -1);

        dbHelper = new DatabaseHelper(this);
        userStats = dbHelper.getUserStats(userId);

        if (userStats == null) {
            userStats = new Stats(userId, 0.0, 0, 0.0);
        }

        totalDistance = findViewById(R.id.stat_total_distance);
        totalDuration = findViewById(R.id.stat_total_duration);
        longestRun = findViewById(R.id.stat_longest_run);

        totalDistance.setText(String.format("%.2f km", userStats.getTotalDistance()));
        totalDuration.setText(TimeFormat.formatTime(userStats.getTotalTime()));
        longestRun.setText(String.format("%.2f km", userStats.getLongestRun()));

        btn_return = findViewById(R.id.btn_back);
        btn_return.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Simply finish this activity to return to HomeActivity sitting in the backstack
                finish();
            }
        });
    }
}
