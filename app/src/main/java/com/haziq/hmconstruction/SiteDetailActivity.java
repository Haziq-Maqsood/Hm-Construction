package com.haziq.hmconstruction;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.Environment;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.haziq.hmconstruction.database.AppDatabase;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Objects;

public class SiteDetailActivity extends AppCompatActivity {

    private MaterialButton btnAddMaterial;

    private int currentSiteId = -1;
    private String currentSiteName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_site_detail);

        ImageButton btnSiteOptions = findViewById(R.id.btnSiteOptions);
        TextView textDetailSiteName = findViewById(R.id.textDetailSiteName);

        currentSiteId = getIntent().getIntExtra("SITE_ID", -1);
        currentSiteName = getIntent().getStringExtra("SITE_NAME");

        if (currentSiteName != null) {
            textDetailSiteName.setText(currentSiteName);
        }

        MaterialButton btnAttendance = findViewById(R.id.btnAttendance);
        btnAddMaterial = findViewById(R.id.btnAddMaterial);
        MaterialButton btnAddLabor = findViewById(R.id.btnAddLabor);
        MaterialButton btnExtraLabor = findViewById(R.id.btnExtraLabor);
        MaterialButton btnAddPlumber = findViewById(R.id.btnAddPlumber);
        MaterialButton btnAddElectrician = findViewById(R.id.btnAddElectrician);
        MaterialButton btnExpenses = findViewById(R.id.btnExpenses);
        MaterialButton btnProjectUpdate = findViewById(R.id.btnProjectUpdate);

        btnAttendance.setOnClickListener(v -> {
            Intent intent = new Intent(SiteDetailActivity.this, AttendanceActivity.class);
            intent.putExtra("SITE_ID", currentSiteId);
            startActivity(intent);
        });

        btnAddMaterial.setOnClickListener(v -> showAddMaterialDialog());
        btnAddLabor.setOnClickListener(v -> showAddWorkerDialog(""));
        btnExtraLabor.setOnClickListener(v -> showAddSubcontractorDialog("Extra Labor"));
        btnAddPlumber.setOnClickListener(v -> showAddSubcontractorDialog("Plumber"));
        btnAddElectrician.setOnClickListener(v -> showAddSubcontractorDialog("Electrician"));
        btnExpenses.setOnClickListener(v -> showAddExpenseDialog());
        btnProjectUpdate.setOnClickListener(v -> showProjectUpdateDialog());
        btnSiteOptions.setOnClickListener(this::showPopupMenu);
    }

    private String getCurrentLanguage() {
        SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        return prefs.getString("Language", "Urdu"); // Default is Urdu
    }

    private void showPopupMenu(View view) {
        PopupMenu popupMenu = new PopupMenu(this, view);
        String language = getCurrentLanguage();

        // Translate Menu Items Based on Language
        String menuDailyReport = language.equals("English") ? "Daily Report" : "ڈیلی رپورٹ";
        String menuFinalReport = language.equals("English") ? "Final Project Report (PDF)" : "مکمل پروجیکٹ رپورٹ (PDF)";
        String menuDeleteSite = language.equals("English") ? "Delete Site" : "سائٹ ڈیلیٹ کریں";

        popupMenu.getMenu().add(menuDailyReport);
        popupMenu.getMenu().add(menuFinalReport);
        popupMenu.getMenu().add(menuDeleteSite);

        popupMenu.setOnMenuItemClickListener(item -> {
            if (Objects.equals(item.getTitle(), menuDailyReport)) {
                showDailyReportDialog();
                return true;
            } else if (Objects.equals(item.getTitle(), menuFinalReport)) {
                String toastMsg = language.equals("English") ? "Generating PDF..." : "PDF بنائی جا رہی ہے...";
                Toast.makeText(this, toastMsg, Toast.LENGTH_SHORT).show();
                generateFinalProjectPDF();
                return true;
            } else if (Objects.equals(item.getTitle(), menuDeleteSite)) {
                showDeleteConfirmationDialog();
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    private void showDeleteConfirmationDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_delete_confirm);
        Objects.requireNonNull(dialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextView textConfirmPrompt = dialog.findViewById(R.id.textConfirmPrompt);
        TextInputEditText editTextConfirmName = dialog.findViewById(R.id.editTextConfirmName);
        MaterialButton buttonCancelDelete = dialog.findViewById(R.id.buttonCancelDelete);
        MaterialButton buttonConfirmDelete = dialog.findViewById(R.id.buttonConfirmDelete);

        textConfirmPrompt.setText("Please type '" + currentSiteName + "' to confirm.");
        buttonCancelDelete.setOnClickListener(v -> dialog.dismiss());

        buttonConfirmDelete.setOnClickListener(v -> {
            String typedName = editTextConfirmName.getText().toString().trim();
            if (typedName.equals(currentSiteName)) {
                dialog.dismiss();
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    AppDatabase.getDatabase(SiteDetailActivity.this).siteDao().deleteSiteById(currentSiteId);
                    runOnUiThread(() -> {
                        Toast.makeText(SiteDetailActivity.this, "Site Deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                });
            } else {
                editTextConfirmName.setError("Name does not match");
            }
        });
        dialog.show();
    }

    private void showAddWorkerDialog(String presetRole) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_worker);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextInputEditText editTextWorkerName = dialog.findViewById(R.id.editTextWorkerName);
        TextInputEditText editTextWorkerRole = dialog.findViewById(R.id.editTextWorkerRole);
        TextInputEditText editTextWorkerWage = dialog.findViewById(R.id.editTextWorkerWage);
        MaterialButton buttonSaveWorker = dialog.findViewById(R.id.buttonSaveWorker);

        if (!presetRole.isEmpty()) {
            editTextWorkerRole.setText(presetRole);
            editTextWorkerRole.setEnabled(false);
        }

        buttonSaveWorker.setOnClickListener(v -> {
            String workerName = editTextWorkerName.getText().toString().trim();
            String workerRole = editTextWorkerRole.getText().toString().trim();
            String wageStr = editTextWorkerWage.getText().toString().trim();

            if (!workerName.isEmpty() && !wageStr.isEmpty() && !workerRole.isEmpty()) {
                double dailyWage = Double.parseDouble(wageStr);
                String todayDate = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());

                com.haziq.hmconstruction.models.Worker newWorker = new com.haziq.hmconstruction.models.Worker(currentSiteId, workerName, workerRole, dailyWage, todayDate);

                AppDatabase.databaseWriteExecutor.execute(() -> {
                    AppDatabase.getDatabase(SiteDetailActivity.this).workerDao().insertWorker(newWorker);
                    runOnUiThread(() -> {
                        Toast.makeText(SiteDetailActivity.this, workerName + " added successfully!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    });
                });
            } else {
                if (workerName.isEmpty()) editTextWorkerName.setError("Required");
                if (wageStr.isEmpty()) editTextWorkerWage.setError("Required");
                if (workerRole.isEmpty()) editTextWorkerRole.setError("Required");
            }
        });
        dialog.show();
    }

    private void showAddSubcontractorDialog(String type) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_subcontractor);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextView textSubcontractorTitle = dialog.findViewById(R.id.textSubcontractorTitle);
        TextInputEditText editTextSubName = dialog.findViewById(R.id.editTextSubName);
        TextInputEditText editTextSubDescription = dialog.findViewById(R.id.editTextSubDescription);
        TextInputEditText editTextSubPayment = dialog.findViewById(R.id.editTextSubPayment);
        MaterialButton buttonSaveSub = dialog.findViewById(R.id.buttonSaveSub);

        textSubcontractorTitle.setText("Add " + type + " Record");

        buttonSaveSub.setOnClickListener(v -> {
            String name = editTextSubName.getText().toString().trim();
            String description = editTextSubDescription.getText().toString().trim();
            String paymentStr = editTextSubPayment.getText().toString().trim();

            if (!name.isEmpty() && !description.isEmpty() && !paymentStr.isEmpty()) {
                double payment = Double.parseDouble(paymentStr);
                String todayDate = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());

                AppDatabase.databaseWriteExecutor.execute(() -> {
                    if (type.equals("Plumber")) {
                        com.haziq.hmconstruction.models.Plumber newPlumber = new com.haziq.hmconstruction.models.Plumber(currentSiteId, name, description, payment, todayDate);
                        AppDatabase.getDatabase(SiteDetailActivity.this).plumberDao().insertPlumber(newPlumber);
                    } else if (type.equals("Electrician")) {
                        com.haziq.hmconstruction.models.Electrician newElectrician = new com.haziq.hmconstruction.models.Electrician(currentSiteId, name, description, payment, todayDate);
                        AppDatabase.getDatabase(SiteDetailActivity.this).electricianDao().insertElectrician(newElectrician);
                    } else if (type.equals("Extra Labor")) {
                        com.haziq.hmconstruction.models.ExtraLabor newExtraLabor = new com.haziq.hmconstruction.models.ExtraLabor(currentSiteId, name, description, payment, todayDate);
                        AppDatabase.getDatabase(SiteDetailActivity.this).extraLaborDao().insertExtraLabor(newExtraLabor);
                    }
                    runOnUiThread(() -> {
                        Toast.makeText(SiteDetailActivity.this, type + " record saved!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    });
                });
            } else {
                if (name.isEmpty()) editTextSubName.setError("Required");
                if (description.isEmpty()) editTextSubDescription.setError("Required");
                if (paymentStr.isEmpty()) editTextSubPayment.setError("Required");
            }
        });
        dialog.show();
    }

    private void showAddMaterialDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_material);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextInputEditText editTextMaterialName = dialog.findViewById(R.id.editTextMaterialName);
        TextInputEditText editTextMaterialQuantity = dialog.findViewById(R.id.editTextMaterialQuantity);
        TextInputEditText editTextMaterialCost = dialog.findViewById(R.id.editTextMaterialCost);
        MaterialButton buttonSaveMaterial = dialog.findViewById(R.id.buttonSaveMaterial);

        buttonSaveMaterial.setOnClickListener(v -> {
            String materialName = editTextMaterialName.getText().toString().trim();
            String quantity = editTextMaterialQuantity.getText().toString().trim();
            String costStr = editTextMaterialCost.getText().toString().trim();

            if (!materialName.isEmpty() && !costStr.isEmpty()) {
                double totalCost = Double.parseDouble(costStr);
                String todayDate = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());

                com.haziq.hmconstruction.models.Material newMaterial = new com.haziq.hmconstruction.models.Material(currentSiteId, materialName, quantity, totalCost, todayDate);

                AppDatabase.databaseWriteExecutor.execute(() -> {
                    AppDatabase.getDatabase(SiteDetailActivity.this).materialDao().insertMaterial(newMaterial);
                    runOnUiThread(() -> {
                        Toast.makeText(SiteDetailActivity.this, "Material saved successfully!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    });
                });
            } else {
                if (materialName.isEmpty()) editTextMaterialName.setError("Required");
                if (costStr.isEmpty()) editTextMaterialCost.setError("Required");
            }
        });
        dialog.show();
    }

    private void showAddExpenseDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_expense);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextInputEditText editTextExpenseDesc = dialog.findViewById(R.id.editTextExpenseDesc);
        TextInputEditText editTextExpenseAmount = dialog.findViewById(R.id.editTextExpenseAmount);
        MaterialButton buttonSaveExpense = dialog.findViewById(R.id.buttonSaveExpense);

        buttonSaveExpense.setOnClickListener(v -> {
            String description = editTextExpenseDesc.getText().toString().trim();
            String amountStr = editTextExpenseAmount.getText().toString().trim();

            if (!description.isEmpty() && !amountStr.isEmpty()) {
                double amount = Double.parseDouble(amountStr);
                String todayDate = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());

                com.haziq.hmconstruction.models.Expense newExpense = new com.haziq.hmconstruction.models.Expense(currentSiteId, description, amount, todayDate);

                AppDatabase.databaseWriteExecutor.execute(() -> {
                    AppDatabase.getDatabase(SiteDetailActivity.this).expenseDao().insertExpense(newExpense);
                    runOnUiThread(() -> {
                        Toast.makeText(SiteDetailActivity.this, "Expense saved!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    });
                });
            } else {
                if (description.isEmpty()) editTextExpenseDesc.setError("Required");
                if (amountStr.isEmpty()) editTextExpenseAmount.setError("Required");
            }
        });
        dialog.show();
    }

    private void showProjectUpdateDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_update);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextInputEditText editTextUpdateDate = dialog.findViewById(R.id.editTextUpdateDate);
        TextInputEditText editTextUpdateDescription = dialog.findViewById(R.id.editTextUpdateDescription);
        MaterialButton buttonSaveUpdate = dialog.findViewById(R.id.buttonSaveUpdate);

        String todayDate = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());
        editTextUpdateDate.setText(todayDate);

        buttonSaveUpdate.setOnClickListener(v -> {
            String description = editTextUpdateDescription.getText().toString().trim();

            if (!description.isEmpty()) {
                com.haziq.hmconstruction.models.ProjectUpdate newUpdate = new com.haziq.hmconstruction.models.ProjectUpdate(currentSiteId, todayDate, description);

                AppDatabase.databaseWriteExecutor.execute(() -> {
                    AppDatabase.getDatabase(SiteDetailActivity.this).projectUpdateDao().insertUpdate(newUpdate);
                    runOnUiThread(() -> {
                        Toast.makeText(SiteDetailActivity.this, "Update saved successfully!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    });
                });
            } else {
                editTextUpdateDescription.setError("Please describe the work done today.");
            }
        });
        dialog.show();
    }

    private void showDailyReportDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_daily_report);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextView textReportTitle = dialog.findViewById(R.id.textReportTitle);
        TextView textReportContent = dialog.findViewById(R.id.textReportContent);
        MaterialButton buttonCopyReport = dialog.findViewById(R.id.buttonCopyReport);
        MaterialButton buttonCloseReport = dialog.findViewById(R.id.buttonCloseReport);
        MaterialButton buttonSelectDate = dialog.findViewById(R.id.buttonSelectDate);

        final String[] currentDateFilter = {new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date())};

        buttonCloseReport.setOnClickListener(v -> dialog.dismiss());

        buttonSelectDate.setOnClickListener(v -> {
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            int year = calendar.get(java.util.Calendar.YEAR);
            int month = calendar.get(java.util.Calendar.MONTH);
            int day = calendar.get(java.util.Calendar.DAY_OF_MONTH);

            new android.app.DatePickerDialog(SiteDetailActivity.this, (view, yearPicked, monthPicked, dayPicked) -> {
                String selectedDate = String.format(java.util.Locale.getDefault(), "%04d-%02d-%02d", yearPicked, monthPicked + 1, dayPicked);
                currentDateFilter[0] = selectedDate;
                loadReportDataForDate(selectedDate, textReportTitle, textReportContent, buttonCopyReport);
            }, year, month, day).show();
        });

        loadReportDataForDate(currentDateFilter[0], textReportTitle, textReportContent, buttonCopyReport);

        dialog.show();
    }

    private void loadReportDataForDate(String targetDate, TextView textReportTitle, TextView textReportContent, MaterialButton buttonCopyReport) {
        String language = getCurrentLanguage();

        String titlePrefix = language.equals("English") ? "Report: " : "رپورٹ: ";
        String loadingText = language.equals("English") ? "Loading data for " + targetDate + "..." : targetDate + " کا ڈیٹا لوڈ ہو رہا ہے...";

        textReportTitle.setText(titlePrefix + targetDate);
        textReportContent.setText(loadingText);

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(SiteDetailActivity.this);

            java.util.List<com.haziq.hmconstruction.models.Material> materials = db.materialDao().getMaterialsByDate(currentSiteId, targetDate);
            java.util.List<com.haziq.hmconstruction.models.Expense> expenses = db.expenseDao().getExpensesByDate(currentSiteId, targetDate);
            java.util.List<com.haziq.hmconstruction.models.ProjectUpdate> updates = db.projectUpdateDao().getUpdatesByDate(currentSiteId, targetDate);
            java.util.List<com.haziq.hmconstruction.models.Worker> newWorkers = db.workerDao().getNewWorkersByDate(currentSiteId, targetDate);
            java.util.List<com.haziq.hmconstruction.models.Attendance> attendanceList = db.attendanceDao().getAttendanceByDate(currentSiteId, targetDate);

            java.util.List<com.haziq.hmconstruction.models.Plumber> plumbers = new java.util.ArrayList<>();
            for (com.haziq.hmconstruction.models.Plumber p : db.plumberDao().getPlumbersBySite(currentSiteId)) {
                if (targetDate.equals(p.date)) plumbers.add(p);
            }

            java.util.List<com.haziq.hmconstruction.models.Electrician> electricians = new java.util.ArrayList<>();
            for (com.haziq.hmconstruction.models.Electrician e : db.electricianDao().getElectriciansBySite(currentSiteId)) {
                if (targetDate.equals(e.date)) electricians.add(e);
            }

            java.util.List<com.haziq.hmconstruction.models.ExtraLabor> extraLabors = new java.util.ArrayList<>();
            for (com.haziq.hmconstruction.models.ExtraLabor el : db.extraLaborDao().getExtraLaborBySite(currentSiteId)) {
                if (targetDate.equals(el.date)) extraLabors.add(el);
            }

            StringBuilder report = new StringBuilder();
            double totalDailyCost = 0;

            if (language.equals("English")) {
                report.append("🏢 SITE: ").append(currentSiteName.toUpperCase()).append("\n\n");

                if (!updates.isEmpty()) {
                    report.append("🏗️ PROJECT UPDATE\n");
                    for (com.haziq.hmconstruction.models.ProjectUpdate u : updates) { report.append("• ").append(u.description).append("\n"); }
                    report.append("\n");
                }

                if (!newWorkers.isEmpty()) {
                    report.append("🆕 NEW WORKERS HIRED\n");
                    for (com.haziq.hmconstruction.models.Worker w : newWorkers) { report.append("• ").append(w.workerName).append(" (").append(w.workerRole).append(")\n"); }
                    report.append("\n");
                }

                if (!attendanceList.isEmpty()) {
                    report.append("📋 ATTENDANCE\n");
                    for (com.haziq.hmconstruction.models.Attendance a : attendanceList) { report.append("• ").append(a.workerName).append(" : ").append(a.status).append("\n"); }
                    report.append("\n");
                }

                if (!plumbers.isEmpty()) {
                    report.append("🔧 PLUMBERS\n");
                    for (com.haziq.hmconstruction.models.Plumber p : plumbers) {
                        report.append("• ").append(p.name).append(" (").append(p.description).append(") : Rs ").append(p.payment).append("\n");
                        totalDailyCost += p.payment;
                    }
                    report.append("\n");
                }

                if (!electricians.isEmpty()) {
                    report.append("⚡ ELECTRICIANS\n");
                    for (com.haziq.hmconstruction.models.Electrician e : electricians) {
                        report.append("• ").append(e.name).append(" (").append(e.description).append(") : Rs ").append(e.payment).append("\n");
                        totalDailyCost += e.payment;
                    }
                    report.append("\n");
                }

                if (!extraLabors.isEmpty()) {
                    report.append("💪 EXTRA LABOR\n");
                    for (com.haziq.hmconstruction.models.ExtraLabor el : extraLabors) {
                        report.append("• ").append(el.name).append(" (").append(el.description).append(") : Rs ").append(el.payment).append("\n");
                        totalDailyCost += el.payment;
                    }
                    report.append("\n");
                }

                if (!materials.isEmpty()) {
                    report.append("🧱 MATERIALS ARRIVED\n");
                    for (com.haziq.hmconstruction.models.Material m : materials) {
                        report.append("• ").append(m.materialName).append(" (").append(m.quantity).append(") : Rs ").append(m.totalCost).append("\n");
                        totalDailyCost += m.totalCost;
                    }
                    report.append("\n");
                }

                if (!expenses.isEmpty()) {
                    report.append("☕ MISC EXPENSES\n");
                    for (com.haziq.hmconstruction.models.Expense e : expenses) {
                        report.append("• ").append(e.description).append(" : Rs ").append(e.amount).append("\n");
                        totalDailyCost += e.amount;
                    }
                    report.append("\n");
                }

                report.append("=====================\n");
                report.append("💰 TOTAL COST FOR ").append(targetDate).append(": Rs ").append(totalDailyCost).append("\n");

            } else {
                // URDU REPORT
                report.append("🏢 سائٹ کا نام: ").append(currentSiteName.toUpperCase()).append("\n\n");

                if (!updates.isEmpty()) {
                    report.append("🏗️ آج کے کام کی تفصیل\n");
                    for (com.haziq.hmconstruction.models.ProjectUpdate u : updates) { report.append("• ").append(u.description).append("\n"); }
                    report.append("\n");
                }

                if (!newWorkers.isEmpty()) {
                    report.append("🆕 نئے مزدور (آج رکھے گئے)\n");
                    for (com.haziq.hmconstruction.models.Worker w : newWorkers) { report.append("• ").append(w.workerName).append(" (").append(w.workerRole).append(")\n"); }
                    report.append("\n");
                }

                if (!attendanceList.isEmpty()) {
                    report.append("📋 مزدوروں کی حاضری\n");
                    for (com.haziq.hmconstruction.models.Attendance a : attendanceList) {
                        String urduStatus = a.status.replace("Present", "حاضر").replace("Absent", "غیر حاضر").replace("Half-Day", "ہاف ڈے");
                        report.append("• ").append(a.workerName).append(" : ").append(urduStatus).append("\n");
                    }
                    report.append("\n");
                }

                if (!plumbers.isEmpty()) {
                    report.append("🔧 پلمبر کا خرچ\n");
                    for (com.haziq.hmconstruction.models.Plumber p : plumbers) {
                        report.append("• ").append(p.name).append(" (").append(p.description).append(") : روپے ").append(p.payment).append("\n");
                        totalDailyCost += p.payment;
                    }
                    report.append("\n");
                }

                if (!electricians.isEmpty()) {
                    report.append("⚡ الیکٹریشن کا خرچ\n");
                    for (com.haziq.hmconstruction.models.Electrician e : electricians) {
                        report.append("• ").append(e.name).append(" (").append(e.description).append(") : روپے ").append(e.payment).append("\n");
                        totalDailyCost += e.payment;
                    }
                    report.append("\n");
                }

                if (!extraLabors.isEmpty()) {
                    report.append("💪 اضافی مزدور (دیہاڑی)\n");
                    for (com.haziq.hmconstruction.models.ExtraLabor el : extraLabors) {
                        report.append("• ").append(el.name).append(" (").append(el.description).append(") : روپے ").append(el.payment).append("\n");
                        totalDailyCost += el.payment;
                    }
                    report.append("\n");
                }

                if (!materials.isEmpty()) {
                    report.append("🧱 سائٹ پر آنے والا مٹیریل\n");
                    for (com.haziq.hmconstruction.models.Material m : materials) {
                        report.append("• ").append(m.materialName).append(" (").append(m.quantity).append(") : روپے ").append(m.totalCost).append("\n");
                        totalDailyCost += m.totalCost;
                    }
                    report.append("\n");
                }

                if (!expenses.isEmpty()) {
                    report.append("☕ دیگر اخراجات (چائے، کھانا وغیرہ)\n");
                    for (com.haziq.hmconstruction.models.Expense e : expenses) {
                        report.append("• ").append(e.description).append(" : روپے ").append(e.amount).append("\n");
                        totalDailyCost += e.amount;
                    }
                    report.append("\n");
                }

                report.append("=====================\n");
                report.append("💰 آج کا کل خرچ (").append(targetDate).append("): روپے ").append(totalDailyCost).append("\n");
            }

            String finalReportText = report.toString();
            final double checkCost = totalDailyCost;

            runOnUiThread(() -> {
                if (checkCost == 0.0) {
                    String emptyText = language.equals("English")
                            ? "No activity logged for " + targetDate + " at " + currentSiteName + "."
                            : currentSiteName + " پر " + targetDate + " کا کوئی ریکارڈ موجود نہیں ہے۔";
                    textReportContent.setText(emptyText);
                } else {
                    textReportContent.setText(finalReportText);
                }

                buttonCopyReport.setOnClickListener(v -> {
                    android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                    String reportHeader = language.equals("English") ? "*Report For: " : "*رپورٹ برائے: ";
                    String whatsappReadyText = reportHeader + targetDate + "*\n\n" + finalReportText;

                    android.content.ClipData clip = android.content.ClipData.newPlainText("Daily Report", whatsappReadyText);
                    clipboard.setPrimaryClip(clip);

                    String copyToast = language.equals("English") ? "Copied! Ready to paste in WhatsApp." : "کاپی ہو گیا! واٹس ایپ پر پیسٹ کریں۔";
                    Toast.makeText(SiteDetailActivity.this, copyToast, Toast.LENGTH_LONG).show();
                });
            });
        });
    }

    private void generateFinalProjectPDF() {
        String language = getCurrentLanguage();

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(SiteDetailActivity.this);

            java.util.List<com.haziq.hmconstruction.models.Material> materials = db.materialDao().getMaterialsBySite(currentSiteId);
            java.util.List<com.haziq.hmconstruction.models.Expense> expenses = db.expenseDao().getExpensesBySite(currentSiteId);
            java.util.List<com.haziq.hmconstruction.models.Plumber> plumbers = db.plumberDao().getPlumbersBySite(currentSiteId);
            java.util.List<com.haziq.hmconstruction.models.Electrician> electricians = db.electricianDao().getElectriciansBySite(currentSiteId);
            java.util.List<com.haziq.hmconstruction.models.ExtraLabor> extraLabors = db.extraLaborDao().getExtraLaborBySite(currentSiteId);

            double totalMaterialCost = 0;
            double totalExpenseCost = 0;
            double totalPlumberCost = 0;
            double totalElectricianCost = 0;
            double totalExtraLaborCost = 0;

            StringBuilder report = new StringBuilder();

            if (language.equals("English")) {
                report.append("====================================\n");
                report.append("         FINAL PROJECT REPORT\n");
                report.append("         SITE: ").append(currentSiteName.toUpperCase()).append("\n");
                report.append("====================================\n\n");

                report.append("🧱 MATERIALS USED:\n");
                for (com.haziq.hmconstruction.models.Material m : materials) {
                    report.append("• ").append(m.date).append(" - ").append(m.materialName).append(" (").append(m.quantity).append(") : Rs ").append(m.totalCost).append("\n");
                    totalMaterialCost += m.totalCost;
                }
                report.append("Total Material Cost: Rs ").append(totalMaterialCost).append("\n\n");

                report.append("🔧 PLUMBER COST:\n");
                for (com.haziq.hmconstruction.models.Plumber p : plumbers) { totalPlumberCost += p.payment; }
                report.append("Total Plumber Cost: Rs ").append(totalPlumberCost).append("\n\n");

                report.append("⚡ ELECTRICIAN COST:\n");
                for (com.haziq.hmconstruction.models.Electrician e : electricians) { totalElectricianCost += e.payment; }
                report.append("Total Electrician Cost: Rs ").append(totalElectricianCost).append("\n\n");

                report.append("💪 EXTRA LABOR COST:\n");
                for (com.haziq.hmconstruction.models.ExtraLabor el : extraLabors) { totalExtraLaborCost += el.payment; }
                report.append("Total Extra Labor Cost: Rs ").append(totalExtraLaborCost).append("\n\n");

                report.append("☕ MISC EXPENSES:\n");
                for (com.haziq.hmconstruction.models.Expense ex : expenses) { totalExpenseCost += ex.amount; }
                report.append("Total Misc Expenses: Rs ").append(totalExpenseCost).append("\n\n");

                double grandTotal = totalMaterialCost + totalPlumberCost + totalElectricianCost + totalExtraLaborCost + totalExpenseCost;

                report.append("====================================\n");
                report.append("💰 GRAND TOTAL: Rs ").append(grandTotal).append("\n");
                report.append("====================================\n");
            } else {
                // URDU
                report.append("====================================\n");
                report.append("         مکمل پروجیکٹ رپورٹ\n");
                report.append("         سائٹ: ").append(currentSiteName.toUpperCase()).append("\n");
                report.append("====================================\n\n");

                report.append("🧱 کل مٹیریل کی تفصیل:\n");
                for (com.haziq.hmconstruction.models.Material m : materials) {
                    report.append("• ").append(m.date).append(" - ").append(m.materialName).append(" (").append(m.quantity).append(") : Rs ").append(m.totalCost).append("\n");
                    totalMaterialCost += m.totalCost;
                }
                report.append("مٹیریل کا کل خرچ: Rs ").append(totalMaterialCost).append("\n\n");

                report.append("🔧 پلمبر کا کام:\n");
                for (com.haziq.hmconstruction.models.Plumber p : plumbers) { totalPlumberCost += p.payment; }
                report.append("پلمبر کا کل خرچ: Rs ").append(totalPlumberCost).append("\n\n");

                report.append("⚡ الیکٹریشن کا کام:\n");
                for (com.haziq.hmconstruction.models.Electrician e : electricians) { totalElectricianCost += e.payment; }
                report.append("الیکٹریشن کا کل خرچ: Rs ").append(totalElectricianCost).append("\n\n");

                report.append("💪 اضافی مزدور:\n");
                for (com.haziq.hmconstruction.models.ExtraLabor el : extraLabors) { totalExtraLaborCost += el.payment; }
                report.append("اضافی مزدور کا کل خرچ: Rs ").append(totalExtraLaborCost).append("\n\n");

                report.append("☕ متفرق اخراجات:\n");
                for (com.haziq.hmconstruction.models.Expense ex : expenses) { totalExpenseCost += ex.amount; }
                report.append("کل متفرق اخراجات: Rs ").append(totalExpenseCost).append("\n\n");

                double grandTotal = totalMaterialCost + totalPlumberCost + totalElectricianCost + totalExtraLaborCost + totalExpenseCost;

                report.append("====================================\n");
                report.append("💰 پروجیکٹ کا کل خرچ: Rs ").append(grandTotal).append("\n");
                report.append("====================================\n");
            }

            PdfDocument pdfDocument = new PdfDocument();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page page = pdfDocument.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            TextPaint textPaint = new TextPaint();
            textPaint.setColor(Color.BLACK);
            textPaint.setTextSize(16f);
            textPaint.setAntiAlias(true);

            StaticLayout staticLayout = new StaticLayout(
                    report.toString(),
                    textPaint,
                    canvas.getWidth() - 80,
                    Layout.Alignment.ALIGN_NORMAL,
                    1.2f,
                    0.0f,
                    false
            );

            canvas.translate(40, 40);
            staticLayout.draw(canvas);

            pdfDocument.finishPage(page);

            String fileName = "HM_Report_" + currentSiteName.replaceAll("\\s+", "_") + ".pdf";
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File file = new File(downloadsDir, fileName);

            try {
                pdfDocument.writeTo(new FileOutputStream(file));
                runOnUiThread(() -> {
                    String successMsg = language.equals("English") ? "PDF Saved! Check your Downloads folder." : "PDF محفوظ ہو گئی! Downloads فولڈر چیک کریں۔";
                    Toast.makeText(SiteDetailActivity.this, successMsg, Toast.LENGTH_LONG).show();
                });
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    String errorMsg = language.equals("English") ? "Failed to create PDF!" : "PDF بنانے میں مسئلہ ہوا!";
                    Toast.makeText(SiteDetailActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                });
            }

            pdfDocument.close();
        });
    }
}