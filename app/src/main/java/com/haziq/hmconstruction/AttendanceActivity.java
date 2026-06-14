package com.haziq.hmconstruction;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.haziq.hmconstruction.R;
import com.haziq.hmconstruction.database.AppDatabase;
import com.haziq.hmconstruction.models.Attendance;
import com.haziq.hmconstruction.models.Worker;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AttendanceActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MaterialButton btnSaveAttendance;
    private TextView textCurrentDate;

    private AttendanceAdapter adapter;
    private int currentSiteId = -1;
    private String todayDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        currentSiteId = getIntent().getIntExtra("SITE_ID", -1);

        // Get today's date
        todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        textCurrentDate = findViewById(R.id.textCurrentDate);
        textCurrentDate.setText("Date: " + todayDate);

        recyclerView = findViewById(R.id.recyclerViewAttendance);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        btnSaveAttendance = findViewById(R.id.btnSaveAttendance);

        loadWorkers();

        btnSaveAttendance.setOnClickListener(v -> saveAttendanceToDatabase());
    }

    private void loadWorkers() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Get all workers for this specific site
            List<Worker> workers = AppDatabase.getDatabase(this).workerDao().getWorkersBySite(currentSiteId);

            runOnUiThread(() -> {
                if (workers.isEmpty()) {
                    Toast.makeText(this, "No workers found. Please add labor first.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    adapter = new AttendanceAdapter(workers);
                    recyclerView.setAdapter(adapter);
                }
            });
        });
    }

    private void saveAttendanceToDatabase() {
        if (adapter == null) return;

        // Get the list of workers and their selected statuses (Present/Absent)
        List<Worker> workers = adapter.getWorkerList();
        Map<Integer, String> statuses = adapter.getAttendanceStatuses();

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(this);

            for (Worker worker : workers) {
                String status = statuses.get(worker.workerId);
                if (status == null) status = "Absent"; // Default if nothing selected

                // Updated constructor to match your new model:
                // Attendance(int siteId, int workerId, String workerName, String status, String date)
                Attendance record = new Attendance(
                        currentSiteId,
                        worker.workerId,
                        worker.workerName,
                        status,
                        todayDate
                );

                // Use the dedicated AttendanceDao instead of workerDao
                db.attendanceDao().insertAttendance(record);
            }

            runOnUiThread(() -> {
                Toast.makeText(this, "Attendance Saved successfully!", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }}