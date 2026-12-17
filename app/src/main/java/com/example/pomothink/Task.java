package com.example.pomothink;
public class Task {
    private String taskId;
    private String taskName;

    // Default constructor
    public Task() {
    }

    // Constructor with task name
    public Task(String taskName) {
        this.taskName = taskName;
    }

    // Getter and Setter for taskId
    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    // Getter and Setter for taskName
    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }
}


