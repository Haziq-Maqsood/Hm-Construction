package com.haziq.hmconstruction.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sites")
public class Site {
    @PrimaryKey(autoGenerate = true)
    public int siteId;

    public String siteName;
    public String clientName; // New
    public String location;   // New
    public double budget;     // New
    public String status;
    public String startDate;

    // Updated constructor
    public Site(String siteName, String clientName, String location, double budget, String status, String startDate) {
        this.siteName = siteName;
        this.clientName = clientName;
        this.location = location;
        this.budget = budget;
        this.status = status;
        this.startDate = startDate;
    }
}