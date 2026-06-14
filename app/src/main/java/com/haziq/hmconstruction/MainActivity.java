package com.haziq.hmconstruction; // Make sure this matches your project's structure

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageButton; // Added import
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.haziq.hmconstruction.R;
import com.haziq.hmconstruction.database.AppDatabase;
import com.haziq.hmconstruction.database.SiteDao;
import com.haziq.hmconstruction.models.Site;
import com.haziq.hmconstruction.SiteAdapter;
import com.haziq.hmconstruction.SiteDetailActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewSites;
    private MaterialButton buttonAddSite;
    private ImageButton btnSettings; // Added variable for the settings button
    private SiteAdapter siteAdapter;
    private List<Site> siteList = new ArrayList<>();

    private SiteDao siteDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Database
        AppDatabase db = AppDatabase.getDatabase(this);
        siteDao = db.siteDao();

        recyclerViewSites = findViewById(R.id.recyclerViewSites);
        buttonAddSite = findViewById(R.id.buttonAddSite);
        btnSettings = findViewById(R.id.btnSettings); // Link the settings button

        recyclerViewSites.setLayoutManager(new LinearLayoutManager(this));

        siteAdapter = new SiteAdapter(siteList, new SiteAdapter.OnSiteClickListener() {
            @Override
            public void onSiteClick(Site site) {
                Intent intent = new Intent(MainActivity.this, SiteDetailActivity.class);
                intent.putExtra("SITE_ID", site.siteId);
                intent.putExtra("SITE_NAME", site.siteName);
                startActivity(intent);
            }
        });
        recyclerViewSites.setAdapter(siteAdapter);

        // Load existing sites from the database when the app opens
        loadSitesFromDatabase();

        buttonAddSite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddSiteDialog();
            }
        });

        // Trigger the Language Dialog when the gear icon is tapped
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLanguageSettingsDialog();
            }
        });
    }

    private void showLanguageSettingsDialog() {
        // Read the current saved language (Default is "Urdu")
        SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        String currentLang = prefs.getString("Language", "Urdu");

        String[] languages = {"English", "Urdu (اردو)"};
        int checkedItem = currentLang.equals("English") ? 0 : 1;

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Select Language / زبان منتخب کریں")
                .setSingleChoiceItems(languages, checkedItem, (dialog, which) -> {
                    String selectedLang = (which == 0) ? "English" : "Urdu";

                    // Save the choice
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("Language", selectedLang);
                    editor.apply();

                    android.widget.Toast.makeText(this, "Language set to " + selectedLang, android.widget.Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .show();
    }

    private void loadSitesFromDatabase() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Site> savedSites = siteDao.getAllSites();
            runOnUiThread(() -> {
                siteList.clear();
                siteList.addAll(savedSites);
                siteAdapter.notifyDataSetChanged();
            });
        });
    }

    private void showAddSiteDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_site);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextInputEditText editTextSiteName = dialog.findViewById(R.id.editTextSiteName);
        TextInputEditText editTextClientName = dialog.findViewById(R.id.editTextClientName);
        TextInputEditText editTextLocation = dialog.findViewById(R.id.editTextLocation);
        TextInputEditText editTextBudget = dialog.findViewById(R.id.editTextBudget);
        MaterialButton buttonSaveSite = dialog.findViewById(R.id.buttonSaveSite);

        buttonSaveSite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String siteName = editTextSiteName.getText().toString().trim();
                String clientName = editTextClientName.getText().toString().trim();
                String location = editTextLocation.getText().toString().trim();
                String budgetStr = editTextBudget.getText().toString().trim();

                if (!siteName.isEmpty()) {
                    double budget = budgetStr.isEmpty() ? 0.0 : Double.parseDouble(budgetStr);
                    String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                    Site newSite = new Site(siteName, clientName, location, budget, "Active", todayDate);

                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        siteDao.insertSite(newSite);
                        runOnUiThread(() -> {
                            loadSitesFromDatabase();
                            dialog.dismiss();
                        });
                    });
                } else {
                    editTextSiteName.setError("Site name is required");
                }
            }
        });

        dialog.show();
    }
}