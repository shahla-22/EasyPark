package com.example.easypark;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class ReportsActivity extends AppCompatActivity {

    TextView tvTotalSlots;
    TextView tvAvailableSlots;
    TextView tvBookedSlots;
    TextView tvTotalTransactions;

    Button btnRefreshReports, btnBack;

    private static final String SLOT_PREF = "EasyParkSlots";
    private static final String TRANSACTION_PREF = "EasyParkTransactions";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        tvTotalSlots = findViewById(R.id.tvTotalSlots);
        tvAvailableSlots = findViewById(R.id.tvAvailableSlots);
        tvBookedSlots = findViewById(R.id.tvBookedSlots);
        tvTotalTransactions = findViewById(R.id.tvTotalTransactions);

        btnRefreshReports = findViewById(R.id.btnRefreshReports);
        btnBack = findViewById(R.id.btnBack);

        btnRefreshReports.setOnClickListener(v -> loadReports());

        btnBack.setOnClickListener(v -> finish());

        loadReports();
    }

    private void loadReports() {

        int totalSlots = 0;
        int availableSlots = 0;
        int bookedSlots = 0;
        int totalTransactions = 0;

        SharedPreferences slotPreferences =
                getSharedPreferences(SLOT_PREF, MODE_PRIVATE);

        String slotData = slotPreferences.getString("slots", "[]");

        try {
            JSONArray slots = new JSONArray(slotData);

            totalSlots = slots.length();

            for (int i = 0; i < slots.length(); i++) {

                JSONObject slot = slots.getJSONObject(i);

                String status = slot.getString("status");

                if (status.equalsIgnoreCase("Available")) {
                    availableSlots++;
                } else if (status.equalsIgnoreCase("Booked")) {
                    bookedSlots++;
                }
            }

        } catch (Exception e) {
            tvTotalSlots.setText("Total Parking Slots: Error");
            tvAvailableSlots.setText("Available Slots: Error");
            tvBookedSlots.setText("Booked Slots: Error");
            return;
        }

        SharedPreferences transactionPreferences =
                getSharedPreferences(TRANSACTION_PREF, MODE_PRIVATE);

        String transactionData =
                transactionPreferences.getString("transactions", "[]");

        try {
            JSONArray transactions = new JSONArray(transactionData);

            totalTransactions = transactions.length();

        } catch (Exception e) {
            tvTotalTransactions.setText("Total Transactions: Error");
            return;
        }

        tvTotalSlots.setText("Total Parking Slots: " + totalSlots);

        tvAvailableSlots.setText("Available Slots: " + availableSlots);

        tvBookedSlots.setText("Booked Slots: " + bookedSlots);

        tvTotalTransactions.setText(
                "Total Transactions: " + totalTransactions
        );
    }
}