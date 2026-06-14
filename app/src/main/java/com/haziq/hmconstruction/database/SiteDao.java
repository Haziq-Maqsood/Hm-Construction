package com.haziq.hmconstruction.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.haziq.hmconstruction.models.Site;
import java.util.List;

@Dao
public interface SiteDao {

    // Inserts a new project into the database
    @Insert
    void insertSite(Site site);

    // Fetches all projects, newest first
    @Query("SELECT * FROM sites ORDER BY siteId DESC")
    List<Site> getAllSites();

    // Deletes a specific site by its ID
    @Query("DELETE FROM sites WHERE siteId = :id")
    void deleteSiteById(int id);
}