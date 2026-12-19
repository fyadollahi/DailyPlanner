
package com.dailyplanner.app;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends
        RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final ArrayList<Task> taskList = new ArrayList<>();

    public void setTasks(List<Task> tasks) {

        taskList.clear();
        taskList.addAll(tasks);

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);

        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull TaskViewHolder holder, int position) {

        Task task = taskList.get(position);

        holder.txtTitle.setText(task.getTitle());

        holder.txtDate.setText("Date: " + task.getDate());

        holder.txtTime.setText("Time: " + task.getTime());


        if (task.isCompleted()) {

            holder.txtStatus.setText("Completed");

            holder.txtStatus.setTextColor(
                    android.graphics.Color.parseColor("#166534"));

            holder.txtStatus.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.parseColor("#DCFCE7")
                    )
            );

        } else {

            holder.txtStatus.setText("Pending");

            holder.txtStatus.setTextColor(
                    android.graphics.Color.parseColor("#92400E"));

            holder.txtStatus.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.parseColor("#FEF3C7")
                    )
            );
        }


        // Open activity details when an item is clicked
        holder.itemView.setOnClickListener(v -> {

            Intent intent = new Intent(
                    v.getContext(),
                    TaskDetailsActivity.class
            );

            intent.putExtra("task_id", task.getId());

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {

        return taskList.size();
    }

    public static class TaskViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtTitle;
        TextView txtDate;
        TextView txtTime;
        TextView txtStatus;

        public TaskViewHolder(@NonNull View itemView) {

            super(itemView);

            txtTitle = itemView.findViewById(
                    R.id.txtTaskTitle);

            txtDate = itemView.findViewById(
                    R.id.txtTaskDate);

            txtTime = itemView.findViewById(
                    R.id.txtTaskTime);

            txtStatus = itemView.findViewById(
                    R.id.txtTaskStatus);
        }
    }
}
