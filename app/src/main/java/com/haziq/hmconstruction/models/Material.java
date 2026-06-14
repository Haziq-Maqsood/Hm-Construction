package com.haziq.hmconstruction.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "materials",
        foreignKeys = @ForeignKey(entity = Site.class,
                parentColumns = "siteId",
                childColumns = "siteId",
                onDelete = ForeignKey.CASCADE))
public class Material {
    @PrimaryKey(autoGenerate = true)
    public int materialId;

    public int siteId; // Links this material to a specific site
    public String materialName; // e.g., "Cement"
    public String quantity;     // e.g., "50 bags"
    public double totalCost;    // e.g., 60000
    public String date;         // e.g., "2026-03-26"

    public Material(int siteId, String materialName, String quantity, double totalCost, String date) {
        this.siteId = siteId;
        this.materialName = materialName;
        this.quantity = quantity;
        this.totalCost = totalCost;
        this.date = date;
    }
}