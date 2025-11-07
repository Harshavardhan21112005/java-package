package com.pms.model;

public class Task {
    private int taskId;
    private int projectId;
    private Integer assignedTo; // nullable
    private String title;
    private String description;
    private int statusId;
    private String dueDate; // yyyy-MM-dd
    private String tags;    // CSV like "DESIGN,BACKLOG,"

    public Task(int taskId, int projectId, Integer assignedTo, String title,
                String description, int statusId, String dueDate, String tags) {
        this.taskId = taskId;
        this.projectId = projectId;
        this.assignedTo = assignedTo;
        this.title = title;
        this.description = description;
        this.statusId = statusId;
        this.dueDate = dueDate;
        this.tags = tags;
    }

    public int getTaskId() { return taskId; }
    public int getProjectId() { return projectId; }
    public Integer getAssignedTo() { return assignedTo; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getStatusId() { return statusId; }
    public String getDueDate() { return dueDate; }
    public String getTags() { return tags; }

    public void setStatusId(int statusId) { this.statusId = statusId; }
}
