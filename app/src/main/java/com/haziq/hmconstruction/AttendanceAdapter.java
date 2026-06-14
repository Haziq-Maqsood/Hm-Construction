package com.haziq.hmconstruction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.haziq.hmconstruction.R;
import com.haziq.hmconstruction.models.Worker;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {

    private List<Worker> workerList;
    // This map stores the Worker ID and their selected status (Present, Absent, etc.)
    private Map<Integer, String> attendanceStatuses = new HashMap<>();

    public AttendanceAdapter(List<Worker> workerList) {
        this.workerList = workerList;
        // Set everyone to "Present" by default
        for (Worker w : workerList) {
            attendanceStatuses.put(w.workerId, "Present");
        }
    }

    // --- NEW METHOD NEEDED BY ATTENDANCE ACTIVITY ---
    public List<Worker> getWorkerList() {
        return workerList;
    }

    // A method to get the final data when we click save
    public Map<Integer, String> getAttendanceStatuses() {
        return attendanceStatuses;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Worker worker = workerList.get(position);

        // --- FIXED THE VARIABLE NAMES HERE ---
        holder.textWorkerName.setText(worker.workerName);
        holder.textWorkerRole.setText(worker.workerRole + " (Rs " + worker.dailyWage + ")");

        // Listen for changes to the radio buttons
        holder.radioGroupStatus.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioPresent) {
                attendanceStatuses.put(worker.workerId, "Present");
            } else if (checkedId == R.id.radioHalfDay) {
                attendanceStatuses.put(worker.workerId, "Half-Day");
            } else if (checkedId == R.id.radioAbsent) {
                attendanceStatuses.put(worker.workerId, "Absent");
            }
        });
    }

    @Override
    public int getItemCount() {
        return workerList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textWorkerName, textWorkerRole;
        RadioGroup radioGroupStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textWorkerName = itemView.findViewById(R.id.textWorkerName);
            textWorkerRole = itemView.findViewById(R.id.textWorkerRole);
            radioGroupStatus = itemView.findViewById(R.id.radioGroupStatus);
        }
    }
}