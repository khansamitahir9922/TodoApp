package com.todo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Task implements Prioritizable {
    private static int NEXT_ID = 1; // simple auto id

    private int id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private Priority priority;
    private Category category;
    private boolean done;

    // Original constructor for creating new tasks (auto id, not done by default)
    public Task(String title, String description, LocalDate dueDate, Priority priority, Category category) {
        this.id = NEXT_ID++;
        this.title = title == null ? "" : title.trim();
        this.description = description == null ? "" : description.trim();
        this.dueDate = dueDate;
        this.priority = priority == null ? Priority.MEDIUM : priority;
        this.category = category == null ? new Category("General") : category;
        this.done = false;
    }

    // New constructor for loading from repository (allows setting id and done)
    public Task(int id, String title, String description, LocalDate dueDate, Priority priority, Category category, boolean done) {
        this.id = id;
        if (id >= NEXT_ID) NEXT_ID = id + 1; // update NEXT_ID to avoid duplicates
        this.title = title == null ? "" : title.trim();
        this.description = description == null ? "" : description.trim();
        this.dueDate = dueDate;
        this.priority = priority == null ? Priority.MEDIUM : priority;
        this.category = category == null ? new Category("General") : category;
        this.done = done;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getDueDate() { return dueDate; }
    public Priority getPriority() { return priority; }
    public Category getCategory() { return category; }
    public boolean isDone() { return done; }

    // Setters
    public void setTitle(String title) { this.title = title == null ? "" : title.trim(); }
    public void setDescription(String description) { this.description = description == null ? "" : description.trim(); }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setPriority(Priority priority) { this.priority = priority == null ? Priority.MEDIUM : priority; }
    public void setCategory(Category category) { this.category = category == null ? new Category("General") : category; }
    public void setDone(boolean done) { this.done = done; }

    // Display text for GUI list
    public String getDisplayText() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String dd = (dueDate == null) ? "(no due date)" : dueDate.format(fmt);
        return (done ? "[DONE] " : "") + title + " — due: " + dd + " — prio: " + priority + " — cat: " + category.getName();
    }
}
