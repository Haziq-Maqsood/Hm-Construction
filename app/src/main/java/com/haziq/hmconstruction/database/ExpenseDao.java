package com.haziq.hmconstruction.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.haziq.hmconstruction.models.Expense;
import java.util.List;

@Dao
public interface ExpenseDao {

    // Saves a new expense to the database
    @Insert
    void insertExpense(Expense expense);

    // Fetches all expenses for a specific site, showing the newest ones first
    @Query("SELECT * FROM expenses WHERE siteId = :siteId ORDER BY expenseId DESC")
    List<Expense> getExpensesBySite(int siteId);
    @Query("SELECT * FROM expenses WHERE siteId = :siteId AND date = :date")
    List<Expense> getExpensesByDate(int siteId, String date);
}