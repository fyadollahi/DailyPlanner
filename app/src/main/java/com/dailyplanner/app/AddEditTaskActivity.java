
package com.dailyplanner.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.database.sqlite.SQLiteException;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Locale;

public class AddEditTaskActivity extends AppCompatActivity {

    private Button btnSelectDate;
    private Button btnSelectTime;

    private String selectedDate = "";
    private String selectedTime = "";

    private final Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_add_edit_task);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return insets;
                });

        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSelectTime = findViewById(R.id.btnSelectTime);

        btnSelectDate.setOnClickListener(v -> showDatePicker());

        btnSelectTime.setOnClickListener(v -> showTimePicker());
        Button btnSaveTask = findViewById(R.id.btnSaveTask);

        btnSaveTask.setEnabled(true);

        btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void showDatePicker() {

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog =
                new DatePickerDialog(this,
                        (view, y, m, d) -> {

                            calendar.set(y, m, d);

                            selectedDate = String.format(
                                    Locale.US,
                                    "%04d-%02d-%02d",
                                    y, m + 1, d
                            );

                            btnSelectDate.setText(selectedDate);

                        }, year, month, day);

        datePickerDialog.show();
    }

    private void showTimePicker() {

        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog =
                new TimePickerDialog(this,
                        (view, h, m) -> {

                            calendar.set(Calendar.HOUR_OF_DAY, h);
                            calendar.set(Calendar.MINUTE, m);

                            selectedTime = String.format(
                                    Locale.US,
                                    "%02d:%02d",
                                    h, m
                            );

                            btnSelectTime.setText(selectedTime);

                        }, hour, minute, true);

        timePickerDialog.show();
    }

    private void saveTask() {

        EditText edtTitle = findViewById(R.id.edtTitle);
        EditText edtDescription = findViewById(R.id.edtDescription);

        String title = edtTitle.getText().toString().trim();

        String description =
                edtDescription.getText().toString().trim();

        if (title.isEmpty()) {

            edtTitle.setError("Please enter a title");

            edtTitle.requestFocus();

            return;
        }

        if (selectedDate.isEmpty()) {

            Toast.makeText(this,
                    "Please select a date",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        if (selectedTime.isEmpty()) {

            Toast.makeText(this,
                    "Please select a time",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        try (DatabaseHelper dbHelper = new DatabaseHelper(this)) {

            long result = dbHelper.addTask(
                    title,
                    description,
                    selectedDate,
                    selectedTime
            );

            if (result != -1) {

                Toast.makeText(this,
                        "Activity saved successfully",
                        Toast.LENGTH_SHORT).show();

                finish();

            } else {

                Toast.makeText(this,
                        "Failed to save activity",
                        Toast.LENGTH_SHORT).show();
            }

        } catch (SQLiteException e) {

            Toast.makeText(this,
                    "Database error",
                    Toast.LENGTH_SHORT).show();

            android.util.Log.e("DailyPlanner",
                    "Unable to save activity", e);
        }
    }

}
