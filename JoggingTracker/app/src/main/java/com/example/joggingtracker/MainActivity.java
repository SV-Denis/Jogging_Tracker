package com.example.joggingtracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;
    EditText inputUsername, inputPassword;
    Button btnRegister;
    Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        inputUsername = findViewById(R.id.input_username);
        inputPassword = findViewById(R.id.input_password);
        btnRegister = findViewById(R.id.btn_register);
        btnLogin = findViewById(R.id.btn_login);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String username = inputUsername.getText().toString();
                final String password = inputPassword.getText().toString();

                if(username.isEmpty() || password.isEmpty()){
                    Toast.makeText(MainActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Requirement 3: Use a Thread for DB validation and insertion
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        final boolean exists = dbHelper.checkUsername(username);
                        
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (exists) {
                                    Toast.makeText(MainActivity.this, "Username already exists", Toast.LENGTH_SHORT).show();
                                } else {
                                    registerUser(username, password);
                                }
                            }
                        });
                    }
                }).start();
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String user = inputUsername.getText().toString();
                final String pass = inputPassword.getText().toString();
                
                // Requirement 3: Use a Thread for login validation
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        final int userId = dbHelper.checkUser(user, pass);
                        
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if(userId != -1) {
                                    Toast.makeText(MainActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                                    intent.putExtra("USER_ID", userId);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    Toast.makeText(MainActivity.this, "Invalid Credentials", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    }
                }).start();
            }
        });
    }

    private void registerUser(String username, String password) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    User newUser = new User(0, username, password, username + "@example.com");
                    dbHelper.addUser(newUser);
                    
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, "User Saved!", Toast.LENGTH_SHORT).show();
                            inputUsername.setText("");
                            inputPassword.setText("");
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }
        }).start();
    }
}
