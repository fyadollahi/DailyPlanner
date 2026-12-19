
package com.dailyplanner.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "daily_planner.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_TASKS = "tasks";

    public DatabaseHelper(Context context) {

        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_TASKS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "task_date TEXT NOT NULL, " +
                "task_time TEXT NOT NULL, " +
                "is_completed INTEGER NOT NULL DEFAULT 0" +
                ")";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        // Database migrations will be implemented
        // when the database version changes.
        throw new IllegalStateException(
                "Database migration is not implemented");
    }

    // CREATE - Insert a new task
    public long addTask(String title,
                        String description,
                        String date,
                        String time) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("title", title);
        values.put("description", description);
        values.put("task_date", date);
        values.put("task_time", time);
        values.put("is_completed", 0);

        return db.insert(TABLE_TASKS, null, values);
    }

    // READ - Get all tasks
    public ArrayList<Task> getAllTasks() {

        ArrayList<Task> taskList = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_TASKS,
                null,
                null,
                null,
                null,
                null,
                "task_date ASC, task_time ASC, id ASC")) {

            while (cursor.moveToNext()) {
                taskList.add(readTask(cursor));
            }
        }

        return taskList;
    }

    // READ - Get a specific task
    public Task getTaskById(long id) {

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_TASKS,
                null,
                "id = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null)) {

            if (cursor.moveToFirst()) {
                return readTask(cursor);
            }
        }

        return null;
    }

    // Convert a database record to a Task object
    private Task readTask(Cursor cursor) {

        return new Task(
                cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")),

                cursor.getString(
                        cursor.getColumnIndexOrThrow("title")),

                cursor.getString(
                        cursor.getColumnIndexOrThrow("description")),

                cursor.getString(
                        cursor.getColumnIndexOrThrow("task_date")),

                cursor.getString(
                        cursor.getColumnIndexOrThrow("task_time")),

                cursor.getInt(
                        cursor.getColumnIndexOrThrow("is_completed")) == 1
        );
    }

    // UPDATE - Edit a task
    public int updateTask(long id,
                          String title,
                          String description,
                          String date,
                          String time) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("title", title);
        values.put("description", description);
        values.put("task_date", date);
        values.put("task_time", time);

        return db.update(
                TABLE_TASKS,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // UPDATE - Change completion status
    public int updateTaskStatus(long id,
                                boolean completed) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("is_completed", completed ? 1 : 0);

        return db.update(
                TABLE_TASKS,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // DELETE - Remove a task
    public int deleteTask(long id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_TASKS,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }
}
