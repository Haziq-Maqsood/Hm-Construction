package com.haziq.hmconstruction.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "plumbers",
        foreignKeys = @ForeignKey(entity = Site.class, parentColumns = "siteId", childColumns = "siteId", onDelete = ForeignKey.CASCADE))
public class Plumber {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int siteId;
    public String name;
    public String description;
    public double payment;
    public String date; // NEW

    public Plumber(int siteId, String name, String description, double payment, String date) {
        this.siteId = siteId;
        this.name = name;
        this.description = description;
        this.payment = payment;
        this.date = date; // NEW
    }
}