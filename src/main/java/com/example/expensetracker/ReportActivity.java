package com.example.expensetracker;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.*;

import java.util.ArrayList;
import java.util.Calendar;

public class ReportActivity extends AppCompatActivity {

    PieChart pieChart;
    Spinner spinner;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        pieChart = findViewById(R.id.pieChart);
        spinner = findViewById(R.id.spinnerFilter);

        db = new DBHelper(this);

        String[] options = {"All", "Weekly", "Monthly", "Yearly"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                options
        );

        spinner.setAdapter(adapter);

        loadChart("All");

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String filter = parent.getItemAtPosition(position).toString();
                loadChart(filter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadChart(String filter) {

        ArrayList<PieEntry> entries = new ArrayList<>();
        Cursor c = db.getAllData();

        java.util.HashMap<String, Float> categoryMap = new java.util.HashMap<>();

        Calendar now = Calendar.getInstance();

        while (c.moveToNext()) {

            try {
                float amt = Float.parseFloat(c.getString(1));
                String category = c.getString(2);
                String dateStr = c.getString(3);

                if (category == null || category.equals("")) {
                    category = "Other";
                }

                boolean include = true;

                if (!filter.equals("All") && dateStr != null && !dateStr.isEmpty()) {

                    String[] parts = dateStr.split("/");
                    int day = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]) - 1;
                    int year = Integer.parseInt(parts[2]);

                    Calendar recordDate = Calendar.getInstance();
                    recordDate.set(year, month, day);

                    switch (filter) {

                        case "Weekly":
                            include = now.get(Calendar.WEEK_OF_YEAR) ==
                                    recordDate.get(Calendar.WEEK_OF_YEAR)
                                    && now.get(Calendar.YEAR) == recordDate.get(Calendar.YEAR);
                            break;

                        case "Monthly":
                            include = now.get(Calendar.MONTH) ==
                                    recordDate.get(Calendar.MONTH)
                                    && now.get(Calendar.YEAR) == recordDate.get(Calendar.YEAR);
                            break;

                        case "Yearly":
                            include = now.get(Calendar.YEAR) ==
                                    recordDate.get(Calendar.YEAR);
                            break;
                    }
                }

                if (include) {
                    if (categoryMap.containsKey(category)) {
                        categoryMap.put(category, categoryMap.get(category) + amt);
                    } else {
                        categoryMap.put(category, amt);
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        for (String key : categoryMap.keySet()) {
            entries.add(new PieEntry(categoryMap.get(key), key));
        }

        if (entries.size() == 0) {
            pieChart.clear();
            Toast.makeText(this, "No data found", Toast.LENGTH_SHORT).show();
            return;
        }

        PieDataSet set = new PieDataSet(entries, filter + " Report");

        set.setColors(new int[]{
                android.graphics.Color.RED,
                android.graphics.Color.BLUE,
                android.graphics.Color.GREEN,
                android.graphics.Color.YELLOW,
                android.graphics.Color.MAGENTA,
                android.graphics.Color.CYAN
        });

        PieData data = new PieData(set);
        data.setValueTextSize(14f);

        pieChart.setData(data);

        pieChart.setUsePercentValues(true);
        pieChart.setCenterText(filter + " Report");
        pieChart.setCenterTextSize(16f);

        pieChart.getDescription().setEnabled(false);

        pieChart.invalidate();
    }
}