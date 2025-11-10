package com.todo;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TaskRepository {
    private final List<Task> tasks = new ArrayList<>();

    // Return all tasks
    public List<Task> findAll() {
        return tasks;
    }

    // Add new task
    public void add(Task t) {
        tasks.add(t);
    }

    // Update existing task
    public void update(Task updated) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == updated.getId()) {
                tasks.set(i, updated);
                return;
            }
        }
    }

    // Delete task by id
    public void deleteById(int id) {
        tasks.removeIf(t -> t.getId() == id);
    }

    // Filter tasks by category
    public List<Task> filterByCategory(String cat) {
        if (cat == null || cat.trim().isEmpty()) return new ArrayList<>(tasks);
        String c = cat.trim().toLowerCase();
        return tasks.stream()
                .filter(t -> t.getCategory().getName().toLowerCase().contains(c))
                .collect(Collectors.toList());
    }

    // Save tasks to CSV file
    public void saveToCsv(String path) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path))) {
            // header
            bw.write("id,title,description,dueDate,priority,category,done,type\n");
            for (Task t : tasks) {
                String type = (t instanceof DeadlineTask) ? "DeadlineTask" : "Task";
                String line = String.format("%d,%s,%s,%s,%s,%s,%s,%s",
                        t.getId(),
                        escape(t.getTitle()),
                        escape(t.getDescription()),
                        t.getDueDate() == null ? "" : t.getDueDate().toString(),
                        t.getPriority().name(),
                        escape(t.getCategory().getName()),
                        String.valueOf(t.isDone()),
                        type
                );
                bw.write(line);
                bw.write("\n");
            }
        }
    }

    // Load tasks from CSV file
    public void loadFromCsv(String path) throws IOException {
        tasks.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String header = br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 8) continue;

                int id = Integer.parseInt(parts[0]);
                String title = unescape(parts[1]);
                String desc = unescape(parts[2]);
                LocalDate dueDate = parts[3].isEmpty() ? null : LocalDate.parse(parts[3]);
                Priority priority = Priority.valueOf(parts[4]);
                Category cat = new Category(unescape(parts[5]));
                boolean done = Boolean.parseBoolean(parts[6]);
                String type = parts[7];

                Task t;
                if ("DeadlineTask".equals(type)) {
                    t = new DeadlineTask(id, title, desc, dueDate, priority, cat, done);
                } else {
                    t = new Task(id, title, desc, dueDate, priority, cat, done);
                }
                tasks.add(t);
            }
        }
    }

    // Helper: escape commas in CSV
    private String escape(String v) {
        if (v == null) return "";
        if (v.contains(",")) {
            v = "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    // Helper: remove quotes when reading CSV
    private String unescape(String v) {
        if (v == null) return "";
        v = v.trim();
        if (v.startsWith("\"") && v.endsWith("\"")) {
            v = v.substring(1, v.length() - 1).replace("\"\"", "\"");
        }
        return v;
    }
}
