package com.haziq.hmconstruction.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.haziq.hmconstruction.models.ExtraLabor;
import java.util.List;

@Dao
public interface ExtraLaborDao {
    @Insert
    void insertExtraLabor(ExtraLabor extraLabor);

    @Query("SELECT * FROM extra_labor WHERE siteId = :siteId")
    List<ExtraLabor> getExtraLaborBySite(int siteId);
}