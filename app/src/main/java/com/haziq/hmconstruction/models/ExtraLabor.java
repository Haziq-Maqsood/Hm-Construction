package com.haziq.hmconstruction.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "extra_labor",
        foreignKeys = @ForeignKey(entity = Site.class, parentColumns = "siteId", childColumns = "siteId", onDelete = ForeignKey.CASCADE))
public class ExtraLabor {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int siteId;
    public String name;
    public String description; // e.g., "Unloading bricks", "Site cleanup"
    public double payment;     // e.g., 1000
    public String date;
    public ExtraLabor(int siteId, String name, String description, double payment, String date) {
        this.siteId = siteId;
        this.name = name;
        this.description = description;
        this.payment = payment;
        this.date = date;
    }
}