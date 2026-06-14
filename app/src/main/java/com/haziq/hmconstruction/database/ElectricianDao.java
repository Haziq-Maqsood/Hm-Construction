package com.haziq.hmconstruction.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.haziq.hmconstruction.models.Electrician;
import java.util.List;

@Dao
public interface ElectricianDao {
    @Insert
    void insertElectrician(Electrician electrician);

    @Query("SELECT * FROM electricians WHERE siteId = :siteId")
    List<Electrician> getElectriciansBySite(int siteId);
}