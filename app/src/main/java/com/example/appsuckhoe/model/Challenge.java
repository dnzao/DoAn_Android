package com.example.appsuckhoe.model;

import java.io.Serializable;

public class Challenge implements Serializable {
    private String name;
    private String description;
    private String startDate;
    private String endDate;
    private String createdBy;
    private String id;
    public Challenge() {}
    public Challenge(String name, String description, String startDate, String endDate, String createdBy) {
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdBy = createdBy;
    }
    public Challenge(String name, String description, String startDate, String endDate, String createdBy, String id) {
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdBy = createdBy;
        this.id = id;
    }


    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public String getCreatedBy() { return createdBy; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}

