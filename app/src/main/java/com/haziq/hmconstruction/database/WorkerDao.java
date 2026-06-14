package com.haziq.hmconstruction.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.haziq.hmconstruction.models.Worker;
import java.util.List;

@Dao
public interface WorkerDao {
    @Insert
    void insertWorker(Worker worker);

    @Query("SELECT * FROM worker WHERE siteId = :siteId")
    List<Worker> getWorkersBySite(int siteId);

    // This is the query the Daily Report needs!
    @Query("SELECT * FROM worker WHERE siteId = :siteId AND date = :date")
    List<Worker> getNewWorkersByDate(int siteId, String date);
}