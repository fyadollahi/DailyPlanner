
package com.dailyplanner.app;

public class Task {

    private final long id;
    private final String title;
    private final String description;
    private final String date;
    private final String time;
    private final boolean completed;

    public Task(long id,
                String title,
                String description,
                String date,
                String time,
                boolean completed) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.completed = completed;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public boolean isCompleted() {
        return completed;
    }
}
