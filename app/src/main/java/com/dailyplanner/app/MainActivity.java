
package com.dailyplanner.app;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewTasks;
    private TextView txtEmptyState;

    private TaskAdapter taskAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_main);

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

        recyclerViewTasks = findViewById(
                R.id.recyclerViewTasks);

        txtEmptyState = findViewById(
                R.id.txtEmptyState);

        recyclerViewTasks.setLayoutManager(
                new LinearLayoutManager(this));


        taskAdapter = new TaskAdapter();

        recyclerViewTasks.setAdapter(taskAdapter);

        findViewById(R.id.btnAddTask)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            MainActivity.this,
                            AddEditTaskActivity.class);

                    startActivity(intent);
                });
    }

    @Override
    protected void onResume() {

        super.onResume();

        loadTasks();
    }

    private void loadTasks() {

        try (DatabaseHelper dbHelper =
                     new DatabaseHelper(this)) {

            ArrayList<Task> tasks =
                    dbHelper.getAllTasks();

            taskAdapter.setTasks(tasks);

            int totalCount = tasks.size();

            int completedCount = 0;

            for (Task task : tasks) {

                if (task.isCompleted()) {
                    completedCount++;
                }
            }

            TextView txtTotalCount =
                    findViewById(R.id.txtTotalCount);

            TextView txtCompletedCount =
                    findViewById(R.id.txtCompletedCount);

            txtTotalCount.setText(
                    String.valueOf(totalCount));

            txtCompletedCount.setText(
                    String.valueOf(completedCount));


            if (tasks.isEmpty()) {

                recyclerViewTasks.setVisibility(
                        View.GONE);

                txtEmptyState.setVisibility(
                        View.VISIBLE);

            } else {

                recyclerViewTasks.setVisibility(
                        View.VISIBLE);

                txtEmptyState.setVisibility(
                        View.GONE);
            }

        } catch (SQLiteException e) {

            Toast.makeText(this,
                    "Unable to load activities",
                    Toast.LENGTH_SHORT).show();

            android.util.Log.e(
                    "DailyPlanner",
                    "Failed to read tasks", e);
        }
    }
}
