package com.haziq.hmconstruction.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "worker",
        foreignKeys = @ForeignKey(entity = Site.class,
                parentColumns = "siteId",
                childColumns = "siteId",
                onDelete = ForeignKey.CASCADE))
public class Worker {
    @PrimaryKey(autoGenerate = true)
    public int workerId;

    public int siteId;
    public String workerName; // Updated name
    public String workerRole; // Updated name
    public double dailyWage;
    public String date;       // New field for reports

    public Worker(int siteId, String workerName, String workerRole, double dailyWage, String date) {
        this.siteId = siteId;
        this.workerName = workerName;
        this.workerRole = workerRole;
        this.dailyWage = dailyWage;
        this.date = date;
    }
}