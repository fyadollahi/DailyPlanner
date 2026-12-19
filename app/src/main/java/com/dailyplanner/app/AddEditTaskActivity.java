
package com.dailyplanner.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Locale;

public class AddEditTaskActivity extends AppCompatActivity {

    private EditText edtTitle;
    private EditText edtDescription;

    private Button btnSelectDate;
    private Button btnSelectTime;
    private Button btnSaveTask;

    private String selectedDate = "";
    private String selectedTime = "";

    private long taskId = -1;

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

        edtTitle = findViewById(R.id.edtTitle);

        edtDescription = findViewById(
                R.id.edtDescription);

        btnSelectDate = findViewById(
                R.id.btnSelectDate);

        btnSelectTime = findViewById(
                R.id.btnSelectTime);

        btnSaveTask = findViewById(
                R.id.btnSaveTask);

        TextView txtFormTitle = findViewById(
                R.id.txtFormTitle);

        taskId = getIntent()
                .getLongExtra("task_id", -1);

        btnSaveTask.setEnabled(true);

        btnSelectDate.setOnClickListener(
                v -> showDatePicker());

        btnSelectTime.setOnClickListener(
                v -> showTimePicker());

        btnSaveTask.setOnClickListener(
                v -> saveTask());

        // Determine whether this is Add Mode or Edit Mode
        if (taskId != -1) {

            txtFormTitle.setText("Edit Activity");

            btnSaveTask.setText("Save Changes");

            if (savedInstanceState == null) {
                loadExistingTask();
            }

        } else {

            txtFormTitle.setText("New Activity");

            btnSaveTask.setText("Save Activity");
        }

        // Restore form after screen recreation
        if (savedInstanceState != null) {

            selectedDate = savedInstanceState
                    .getString("selected_date", "");

            selectedTime = savedInstanceState
                    .getString("selected_time", "");

            edtTitle.setText(savedInstanceState
                    .getString("title", ""));

            edtDescription.setText(savedInstanceState
                    .getString("description", ""));

            updatePickerValues();
        }
    }

    private void loadExistingTask() {

        try (DatabaseHelper dbHelper =
                     new DatabaseHelper(this)) {

            Task task = dbHelper.getTaskById(taskId);

            if (task == null) {

                Toast.makeText(this,
                        "Activity not found",
                        Toast.LENGTH_SHORT).show();

                finish();
                return;
            }

            edtTitle.setText(task.getTitle());

            edtDescription.setText(
                    task.getDescription());

            selectedDate = task.getDate();

            selectedTime = task.getTime();

            updatePickerValues();

        } catch (SQLiteException e) {

            Toast.makeText(this,
                    "Unable to load activity",
                    Toast.LENGTH_SHORT).show();

            finish();
        }
    }

    private void updatePickerValues() {

        if (!selectedDate.isEmpty()) {

            btnSelectDate.setText(selectedDate);

            String[] dateParts = selectedDate.split("-");

            calendar.set(
                    Integer.parseInt(dateParts[0]),
                    Integer.parseInt(dateParts[1]) - 1,
                    Integer.parseInt(dateParts[2])
            );
        }

        if (!selectedTime.isEmpty()) {

            btnSelectTime.setText(selectedTime);

            String[] timeParts = selectedTime.split(":");

            calendar.set(
                    Calendar.HOUR_OF_DAY,
                    Integer.parseInt(timeParts[0]));

            calendar.set(
                    Calendar.MINUTE,
                    Integer.parseInt(timeParts[1]));
        }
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

                            btnSelectDate.setText(
                                    selectedDate);

                        }, year, month, day);

        datePickerDialog.show();
    }

    private void showTimePicker() {

        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog =
                new TimePickerDialog(this,
                        (view, h, m) -> {

                            calendar.set(
                                    Calendar.HOUR_OF_DAY, h);

                            calendar.set(
                                    Calendar.MINUTE, m);

                            selectedTime = String.format(
                                    Locale.US,
                                    "%02d:%02d",
                                    h, m
                            );

                            btnSelectTime.setText(
                                    selectedTime);

                        }, hour, minute, true);

        timePickerDialog.show();
    }

    private void saveTask() {

        String title = edtTitle
                .getText().toString().trim();

        String description = edtDescription
                .getText().toString().trim();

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

        try (DatabaseHelper dbHelper =
                     new DatabaseHelper(this)) {

            boolean success;

            // Add Mode
            if (taskId == -1) {

                long result = dbHelper.addTask(
                        title,
                        description,
                        selectedDate,
                        selectedTime
                );

                success = result != -1;

            } else {

                // Edit Mode
                int result = dbHelper.updateTask(
                        taskId,
                        title,
                        description,
                        selectedDate,
                        selectedTime
                );

                success = result > 0;
            }

            if (success) {

                String message = taskId == -1
                        ? "Activity saved successfully"
                        : "Activity updated successfully";

                Toast.makeText(this,
                        message,
                        Toast.LENGTH_SHORT).show();

                finish();

            } else {

                Toast.makeText(this,
                        "Unable to save activity",
                        Toast.LENGTH_SHORT).show();
            }

        } catch (SQLiteException e) {

            Toast.makeText(this,
                    "Database error",
                    Toast.LENGTH_SHORT).show();

            android.util.Log.e(
                    "DailyPlanner",
                    "Unable to save activity", e);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        super.onSaveInstanceState(outState);

        outState.putString("selected_date", selectedDate);

        outState.putString("selected_time", selectedTime);

        outState.putString("title",
                edtTitle.getText().toString());

        outState.putString("description",
                edtDescription.getText().toString());
    }
}
