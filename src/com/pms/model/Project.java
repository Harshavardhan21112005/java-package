package com.pms.model;

public class Project {
    private int projectId;
    private String projectName;
    private String description;
    private String startDate;
    private String endDate;

    public Project(int projectId, String projectName, String description, String startDate, String endDate) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getProjectId() { return projectId; }
    public String getProjectName() { return projectName; }
    public String getDescription() { return description; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }

    @Override
    public String toString() {
        return projectName;
    }
}
