
package com.dailyplanner.app;

import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class TaskDetailsActivity extends AppCompatActivity {

    private long taskId;
    private Task currentTask;

    private TextView txtTitle;
    private TextView txtDescription;
    private TextView txtDate;
    private TextView txtTime;
    private TextView txtStatus;

    private Button btnChangeStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_task_details);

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

        taskId = getIntent().getLongExtra("task_id", -1);

        if (taskId == -1) {

            Toast.makeText(this,
                    "Invalid activity",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        txtTitle = findViewById(R.id.txtDetailsTitle);

        txtDescription = findViewById(
                R.id.txtDetailsDescription);

        txtDate = findViewById(R.id.txtDetailsDate);

        txtTime = findViewById(R.id.txtDetailsTime);

        txtStatus = findViewById(R.id.txtDetailsStatus);

        btnChangeStatus = findViewById(
                R.id.btnChangeStatus);

        btnChangeStatus.setOnClickListener(
                v -> changeStatus());

        findViewById(R.id.btnDeleteTask)
                .setOnClickListener(v -> showDeleteDialog());

        Button btnEditTask = findViewById(R.id.btnEditTask);

        btnEditTask.setEnabled(true);

        btnEditTask.setOnClickListener(v -> {

            android.content.Intent intent =
                    new android.content.Intent(
                            TaskDetailsActivity.this,
                            AddEditTaskActivity.class
                    );

            intent.putExtra("task_id", taskId);

            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {

        super.onResume();

        if (!isFinishing()) {
            loadTaskDetails();
        }
    }

    private void loadTaskDetails() {

        try (DatabaseHelper dbHelper =
                     new DatabaseHelper(this)) {

            currentTask = dbHelper.getTaskById(taskId);

            if (currentTask == null) {

                Toast.makeText(this,
                        "Activity not found",
                        Toast.LENGTH_SHORT).show();

                finish();
                return;
            }

            txtTitle.setText(currentTask.getTitle());

            String description = currentTask.getDescription();

            txtDescription.setText(
                    description == null || description.isEmpty()
                            ? "No description"
                            : description
            );

            txtDate.setText(
                    "Date: " + currentTask.getDate());

            txtTime.setText(
                    "Time: " + currentTask.getTime());

            if (currentTask.isCompleted()) {

                txtStatus.setText("Status: Completed");

                btnChangeStatus.setText("Mark as Pending");

            } else {

                txtStatus.setText("Status: Pending");

                btnChangeStatus.setText("Mark as Completed");
            }

        } catch (SQLiteException e) {

            Toast.makeText(this,
                    "Unable to load activity",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void changeStatus() {

        if (currentTask == null) {
            return;
        }

        boolean newStatus = !currentTask.isCompleted();

        try (DatabaseHelper dbHelper =
                     new DatabaseHelper(this)) {

            int result = dbHelper.updateTaskStatus(
                    taskId, newStatus);

            if (result > 0) {

                Toast.makeText(this,
                        "Activity status updated",
                        Toast.LENGTH_SHORT).show();

                loadTaskDetails();

            } else {

                Toast.makeText(this,
                        "Unable to update status",
                        Toast.LENGTH_SHORT).show();
            }

        } catch (SQLiteException e) {

            Toast.makeText(this,
                    "Database error",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteDialog() {

        new AlertDialog.Builder(this)

                .setTitle("Delete Activity")

                .setMessage(
                        "Are you sure you want to delete this activity?")

                .setNegativeButton("Cancel",
                        (dialog, which) -> dialog.dismiss())

                .setPositiveButton("Delete",
                        (dialog, which) -> deleteTask())

                .show();
    }

    private void deleteTask() {

        try (DatabaseHelper dbHelper =
                     new DatabaseHelper(this)) {

            int result = dbHelper.deleteTask(taskId);

            if (result > 0) {

                Toast.makeText(this,
                        "Activity deleted successfully",
                        Toast.LENGTH_SHORT).show();

                finish();

            } else {

                Toast.makeText(this,
                        "Unable to delete activity",
                        Toast.LENGTH_SHORT).show();
            }

        } catch (SQLiteException e) {

            Toast.makeText(this,
                    "Database error",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
