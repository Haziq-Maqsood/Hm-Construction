package com.haziq.hmconstruction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.haziq.hmconstruction.R;
import com.haziq.hmconstruction.models.Site;
import java.util.List;

public class SiteAdapter extends RecyclerView.Adapter<SiteAdapter.SiteViewHolder> {

    private List<Site> siteList;
    private OnSiteClickListener listener;

    // 1. Create a click listener interface
    public interface OnSiteClickListener {
        void onSiteClick(Site site);
    }

    // 2. Update the constructor to require the listener
    public SiteAdapter(List<Site> siteList, OnSiteClickListener listener) {
        this.siteList = siteList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SiteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_site, parent, false);
        return new SiteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SiteViewHolder holder, int position) {
        Site currentSite = siteList.get(position);
        holder.textSiteName.setText(currentSite.siteName);
        holder.textClientName.setText("Client: " + currentSite.clientName);
        holder.textLocation.setText("Location: " + currentSite.location);

        // 3. Make the whole card clickable
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onSiteClick(currentSite);
            }
        });
    }

    @Override
    public int getItemCount() {
        return siteList.size();
    }

    static class SiteViewHolder extends RecyclerView.ViewHolder {
        TextView textSiteName, textClientName, textLocation;

        public SiteViewHolder(@NonNull View itemView) {
            super(itemView);
            textSiteName = itemView.findViewById(R.id.textSiteName);
            textClientName = itemView.findViewById(R.id.textClientName);
            textLocation = itemView.findViewById(R.id.textLocation);
        }
    }
}