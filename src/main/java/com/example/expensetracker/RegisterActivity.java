package com.example.expensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText email, password;
    Button btnSave;
    SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        btnSave = findViewById(R.id.btnSave);

        sp = getSharedPreferences("user", MODE_PRIVATE);

        btnSave.setOnClickListener(v -> {

            SharedPreferences.Editor ed = sp.edit();

            ed.putString("email", email.getText().toString());
            ed.putString("pass", password.getText().toString());
            ed.apply();

            Toast.makeText(this, "Registered!", Toast.LENGTH_SHORT).show();

            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}