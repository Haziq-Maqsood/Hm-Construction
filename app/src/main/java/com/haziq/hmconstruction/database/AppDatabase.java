package com.haziq.hmconstruction.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.haziq.hmconstruction.models.*; // Imports all models

@Database(entities = {
        Site.class,
        Worker.class,
        Attendance.class,
        Material.class,
        ProjectUpdate.class,
        Expense.class,
        Plumber.class,
        Electrician.class,
        ExtraLabor.class
}, version = 11, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract SiteDao siteDao();
    public abstract WorkerDao workerDao();
    public abstract MaterialDao materialDao();
    public abstract ProjectUpdateDao projectUpdateDao();
    public abstract ExpenseDao expenseDao();
    public abstract AttendanceDao attendanceDao(); // Added this
    public abstract PlumberDao plumberDao();
    public abstract ElectricianDao electricianDao();
    public abstract ExtraLaborDao extraLaborDao();

    private static volatile AppDatabase INSTANCE;
    public static final java.util.concurrent.ExecutorService databaseWriteExecutor =
            java.util.concurrent.Executors.newFixedThreadPool(4);

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "hm_construction_db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}