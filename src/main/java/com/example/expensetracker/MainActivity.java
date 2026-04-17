package com.example.expensetracker;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    DBHelper db;
    ListView listView;
    Button btnAdd;

    ArrayList<String> list;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        db = new DBHelper(this);

        listView = findViewById(R.id.listView);
        btnAdd = findViewById(R.id.btnAdd);

        loadData();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {

            if (item.getItemId() == R.id.menu_home) {
                return true;
            }

            if (item.getItemId() == R.id.menu_report) {
                startActivity(new Intent(MainActivity.this, ReportActivity.class));
                return true;
            }

            return false;
        });

        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddTransactionActivity.class))
        );

        listView.setOnItemLongClickListener((parent, view, position, id) -> {

            Cursor c = db.getAllData();

            if (c != null && c.moveToPosition(position)) {

                String itemId = c.getString(0);

                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Delete")
                        .setMessage("Are you sure you want to delete?")
                        .setPositiveButton("Yes", (dialog, which) -> {

                            db.deleteData(itemId);
                            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                            loadData();

                        })
                        .setNegativeButton("No", null)
                        .show();
            }

            return true;
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {

            Cursor cursor = db.getAllData();

            if (cursor != null && cursor.moveToPosition(position)) {

                Intent intent = new Intent(MainActivity.this, AddTransactionActivity.class);

                intent.putExtra("id", cursor.getString(0));
                intent.putExtra("amount", cursor.getString(1));
                intent.putExtra("category", cursor.getString(2));
                intent.putExtra("date", cursor.getString(3));
                intent.putExtra("note", cursor.getString(4));

                startActivity(intent);
            }
        });
    }

    private void loadData() {

        list = new ArrayList<>();
        Cursor c = db.getAllData();

        if (c.getCount() == 0) {
            Toast.makeText(this, "No data found", Toast.LENGTH_SHORT).show();
        }

        while (c.moveToNext()) {

            String amount = c.getString(1);
            String category = c.getString(2);
            String date = c.getString(3);

            if (category == null || category.equals("")) {
                category = "Unknown";
            }

            list.add("₹" + amount + " | " + category + " | " + date);
        }

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                list
        );

        listView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {

        if (item.getItemId() == R.id.menu_logout) {

            getSharedPreferences("user", MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();

            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();

            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();

            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}