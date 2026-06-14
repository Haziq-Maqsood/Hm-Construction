package com.haziq.hmconstruction.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "attendance",
        foreignKeys = @ForeignKey(entity = Site.class,
                parentColumns = "siteId",
                childColumns = "siteId",
                onDelete = ForeignKey.CASCADE))
public class Attendance {
    @PrimaryKey(autoGenerate = true)
    public int attendanceId;

    public int siteId;
    public int workerId;
    public String workerName; // Storing name here makes the Daily Report much faster
    public String status;     // "Present" or "Absent"
    public String date;       // "yyyy-MM-dd"

    public Attendance(int siteId, int workerId, String workerName, String status, String date) {
        this.siteId = siteId;
        this.workerId = workerId;
        this.workerName = workerName;
        this.status = status;
        this.date = date;
    }
}