package com.todo;


import java.time.LocalDate;


public class DeadlineTask extends Task {
 public DeadlineTask(int id, String title, String description, LocalDate dueDate,
                        Priority priority, Category category, boolean done) {
        super(id, title, description, dueDate, priority, category, done);
    }

    public DeadlineTask(String title, String description, LocalDate dueDate,
                        Priority priority, Category category) {
        super(title, description, dueDate, priority, category);
    }
}