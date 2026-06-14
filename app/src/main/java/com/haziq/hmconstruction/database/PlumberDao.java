package com.haziq.hmconstruction.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.haziq.hmconstruction.models.Plumber;
import java.util.List;

@Dao
public interface PlumberDao {
    @Insert
    void insertPlumber(Plumber plumber);

    @Query("SELECT * FROM plumbers WHERE siteId = :siteId")
    List<Plumber> getPlumbersBySite(int siteId);
}