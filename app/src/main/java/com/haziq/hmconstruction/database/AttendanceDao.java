package com.haziq.hmconstruction.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.haziq.hmconstruction.models.Attendance;
import java.util.List;

@Dao
public interface AttendanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAttendance(Attendance attendance);

    @Query("SELECT * FROM attendance WHERE siteId = :siteId AND date = :date")
    List<Attendance> getAttendanceByDate(int siteId, String date);

    @Query("SELECT * FROM attendance WHERE workerId = :workerId")
    List<Attendance> getAttendanceForWorker(int workerId);
}