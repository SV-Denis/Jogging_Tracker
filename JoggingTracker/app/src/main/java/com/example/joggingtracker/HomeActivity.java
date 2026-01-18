package com.example.joggingtracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Main hub for the user after logging in.
 */
public class HomeActivity extends AppCompatActivity {
    Button btn_run;
    Button btn_stats;
    Button btn_logout;
    Button btn_admin; // New Admin button

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        final int userId = getIntent().getIntExtra("USER_ID", -1);

        btn_run = findViewById(R.id.btn_run);
        btn_stats = findViewById(R.id.btn_statistics);
        btn_logout = findViewById(R.id.btn_logout);
        btn_admin = findViewById(R.id.btn_admin);

        // ACCESS CONTROL: Only show the Admin button if the user ID is 999
        if (userId == 999) {
            btn_admin.setVisibility(View.VISIBLE);
            btn_admin.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, AdminActivity.class);
                intent.putExtra("USER_ID", userId); // Pass the ID for verification
                startActivity(intent);
            });
        }

        // Navigate to Statistics
        btn_stats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, StatisticsActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            }
        });

        // Navigate to Run tracking
        btn_run.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, RunActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            }
        });

        // Logout logic
        btn_logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }
}
