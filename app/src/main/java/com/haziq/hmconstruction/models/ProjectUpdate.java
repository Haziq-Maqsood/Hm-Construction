package com.haziq.hmconstruction.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "project_updates",
        foreignKeys = @ForeignKey(entity = Site.class,
                parentColumns = "siteId",
                childColumns = "siteId",
                onDelete = ForeignKey.CASCADE))
public class ProjectUpdate {
    @PrimaryKey(autoGenerate = true)
    public int updateId;

    public int siteId; // Links this update to a specific site
    public String date;
    public String description;

    public ProjectUpdate(int siteId, String date, String description) {
        this.siteId = siteId;
        this.date = date;
        this.description = description;
    }
}