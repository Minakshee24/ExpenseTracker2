package com.example.expensetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import android.view.View;

public class AddTransactionActivity extends AppCompatActivity {
    EditText amount, note, date;
    Button save;
    DBHelper db;
    String selectedCategory = " ";
    String id = "";
    Spinner spinnerAccount;
    String selectedAccount = "Cashbook";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);

        amount = findViewById(R.id.amount);
        note = findViewById(R.id.note);
        date = findViewById(R.id.date);
        save = findViewById(R.id.save);

        db = new DBHelper(this);

        spinnerAccount = findViewById(R.id.spinnerAccount);

        String[] accounts = {"Cashbook", "Personal", "Office"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                accounts
        );

        spinnerAccount.setAdapter(adapter);

        spinnerAccount.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedAccount = accounts[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        if (getIntent().hasExtra("id")) {
            id = getIntent().getStringExtra("id");
            amount.setText(getIntent().getStringExtra("amount"));
            note.setText(getIntent().getStringExtra("note"));
            selectedCategory = getIntent().getStringExtra("category");
            date.setText(getIntent().getStringExtra("date"));
        }
        date.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();

            new DatePickerDialog(this, (view, year, month, day) -> {
                String selectedDate = day + "/" + (month + 1) + "/" + year;
                date.setText(selectedDate);
            },
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        GridLayout grid = findViewById(R.id.grid);

        for (int i = 0; i < grid.getChildCount(); i++) {

            LinearLayout item = (LinearLayout) grid.getChildAt(i);
//            TextView txt = item.findViewById(R.id.text);
            TextView txt = (TextView) item.getChildAt(1);
            item.setOnClickListener(v -> {

                for (int j = 0; j < grid.getChildCount(); j++) {
                    LinearLayout other = (LinearLayout) grid.getChildAt(j);
                    other.setBackgroundResource(R.drawable.bg_normal);
                }

                item.setBackgroundResource(R.drawable.bg_selected);

                selectedCategory = txt.getText().toString();

                Toast.makeText(this,
                        "Selected: " + selectedCategory,
                        Toast.LENGTH_SHORT).show();
            });
        }

        save.setOnClickListener(v -> {

            Toast.makeText(this, "Trying to save...", Toast.LENGTH_SHORT).show();

            String amt = amount.getText().toString();
            String dt = date.getText().toString();
            String nt = note.getText().toString();

            Toast.makeText(this,
                    "Saving: " + amt + " | " + selectedCategory + " | " + dt,
                    Toast.LENGTH_LONG).show();

            if (amt.isEmpty()) {
                Toast.makeText(this, "Enter amount", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dt.isEmpty()) {
                Toast.makeText(this, "Select date", Toast.LENGTH_SHORT).show();
                return;
            }

            if (id.equals("")) {

                boolean result = db.insertData(amt, selectedCategory, dt, nt);

                if (result) {
                    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error saving", Toast.LENGTH_SHORT).show();
                }

            } else {

                db.updateData(id, amt, selectedCategory, dt, nt);
                Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
            }

            finish();
        });
    }
}