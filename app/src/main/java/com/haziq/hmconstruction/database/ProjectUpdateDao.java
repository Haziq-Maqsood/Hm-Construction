package com.haziq.hmconstruction.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.haziq.hmconstruction.models.ProjectUpdate;
import java.util.List;

@Dao
public interface ProjectUpdateDao {

    @Insert
    void insertUpdate(ProjectUpdate update);

    // Fetches updates sorted by newest first
    @Query("SELECT * FROM project_updates WHERE siteId = :siteId ORDER BY updateId DESC")
    List<ProjectUpdate> getUpdatesBySite(int siteId);
    @Query("SELECT * FROM project_updates WHERE siteId = :siteId AND date = :date")
    List<ProjectUpdate> getUpdatesByDate(int siteId, String date);
}