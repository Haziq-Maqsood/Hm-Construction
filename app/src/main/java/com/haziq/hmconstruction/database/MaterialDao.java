package com.haziq.hmconstruction.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.haziq.hmconstruction.models.Material;
import java.util.List;

@Dao
public interface MaterialDao {

    @Insert
    void insertMaterial(Material material);

    @Query("SELECT * FROM materials WHERE siteId = :siteId ORDER BY materialId DESC")
    List<Material> getMaterialsBySite(int siteId);
    @Query("SELECT * FROM materials WHERE siteId = :siteId AND date = :date")
    List<Material> getMaterialsByDate(int siteId, String date);
}