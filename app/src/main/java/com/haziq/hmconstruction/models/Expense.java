package com.haziq.hmconstruction.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "expenses",
        foreignKeys = @ForeignKey(entity = Site.class, parentColumns = "siteId", childColumns = "siteId", onDelete = ForeignKey.CASCADE))
public class Expense {
    @PrimaryKey(autoGenerate = true)
    public int expenseId;

    public int siteId; // Links this expense back to a specific site
    public String description; // e.g., "Tea", "Lunch", "Transport"
    public double amount;      // e.g., 1500
    public String date;        // e.g., "2026-03-27"

    public Expense(int siteId, String description, double amount, String date) {
        this.siteId = siteId;
        this.description = description;
        this.amount = amount;
        this.date = date;
    }
}