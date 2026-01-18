package com.example.joggingtracker;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AdminActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView textDbContent;
    private Spinner spinnerTables;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Security Check: Verify user role before inflating the UI
        int userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId != 999) {
            Toast.makeText(this, "Access Denied: Admin role required.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_admin);

        dbHelper = new DatabaseHelper(this);
        textDbContent = findViewById(R.id.text_db_content);
        spinnerTables = findViewById(R.id.spinner_tables);
        Button btnBack = findViewById(R.id.btn_admin_back);

        // Setup the dropdown with table names
        String[] tables = {"users", "landmarks", "known_landmarks", "run_history", "statistics"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, tables);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTables.setAdapter(adapter);

        // Handle selection
        spinnerTables.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedTable = tables[position];
                String data = dbHelper.getTableData(selectedTable);
                textDbContent.setText(data);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnBack.setOnClickListener(v -> finish());
    }
}
