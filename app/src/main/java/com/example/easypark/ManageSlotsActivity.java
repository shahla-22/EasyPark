
package com.example.easypark;

import android.os.Bundle;
import android.net.Uri;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class ManageSlotsActivity extends AppCompatActivity {

    EditText etSlotID, etSlotStatus;
    Button btnAddSlot, btnUpdateSlot;
    Button btnDeleteSlot, btnViewSlots, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_slots);

        etSlotID = findViewById(R.id.etSlotID);
        etSlotStatus = findViewById(R.id.etSlotStatus);

        btnAddSlot = findViewById(R.id.btnAddSlot);
        btnUpdateSlot = findViewById(R.id.btnUpdateSlot);
        btnDeleteSlot = findViewById(R.id.btnDeleteSlot);
        btnViewSlots = findViewById(R.id.btnViewSlots);
        btnBack = findViewById(R.id.btnBack);

        btnAddSlot.setOnClickListener(v -> addSlot());
        btnUpdateSlot.setOnClickListener(v -> updateSlot());
        btnDeleteSlot.setOnClickListener(v -> deleteSlot());
        btnViewSlots.setOnClickListener(v -> viewSlots());
        btnBack.setOnClickListener(v -> finish());
    }

    // ADD SLOT TO SUPABASE
    private void addSlot() {

        String id = etSlotID.getText().toString().trim();
        String status = etSlotStatus.getText().toString().trim();

        if (id.isEmpty() || status.isEmpty()) {
            showMessage("Please fill all fields");
            return;
        }

        if (!isValidStatus(status)) {
            showMessage("Status must be Available or Booked");
            return;
        }

        try {
            JSONObject data = new JSONObject();
            data.put("slot_id", id);
            data.put("slot_status", normalizeStatus(status));

            SupabaseHelper.post(
                    "parking_slots",
                    data,
                    new SupabaseHelper.SupabaseCallback() {

                        @Override
                        public void onSuccess(String response) {
                            showMessage("Slot added successfully");
                            resetFields();
                        }

                        @Override
                        public void onError(String error) {
                            showMessage("Add failed: " + error);
                        }
                    }
            );

        } catch (Exception e) {
            showMessage(e.getMessage());
        }
    }

    // UPDATE SLOT IN SUPABASE
    private void updateSlot() {

        String id = etSlotID.getText().toString().trim();
        String status = etSlotStatus.getText().toString().trim();

        if (id.isEmpty() || status.isEmpty()) {
            showMessage("Please fill all fields");
            return;
        }

        if (!isValidStatus(status)) {
            showMessage("Status must be Available or Booked");
            return;
        }

        try {
            JSONObject data = new JSONObject();
            data.put("slot_status", normalizeStatus(status));

            String path = "parking_slots?slot_id=eq."
                    + Uri.encode(id);

            SupabaseHelper.patch(
                    path,
                    data,
                    new SupabaseHelper.SupabaseCallback() {

                        @Override
                        public void onSuccess(String response) {

                            try {
                                JSONArray result =
                                        new JSONArray(response);

                                if (result.length() > 0) {
                                    showMessage("Slot updated successfully");
                                    resetFields();
                                } else {
                                    showMessage("Slot not found");
                                }

                            } catch (Exception e) {
                                showMessage("Update response error");
                            }
                        }

                        @Override
                        public void onError(String error) {
                            showMessage("Update failed: " + error);
                        }
                    }
            );

        } catch (Exception e) {
            showMessage(e.getMessage());
        }
    }

    // DELETE SLOT FROM SUPABASE
    private void deleteSlot() {

        String id = etSlotID.getText().toString().trim();

        if (id.isEmpty()) {
            showMessage("Please enter Slot ID");
            return;
        }

        String encodedID = Uri.encode(id);

        // Check whether the slot exists first
        SupabaseHelper.get(
                "parking_slots?slot_id=eq."
                        + encodedID + "&select=slot_id",

                new SupabaseHelper.SupabaseCallback() {

                    @Override
                    public void onSuccess(String response) {

                        try {
                            JSONArray result = new JSONArray(response);

                            if (result.length() == 0) {
                                showMessage("Slot not found");
                                return;
                            }

                            SupabaseHelper.delete(
                                    "parking_slots?slot_id=eq."
                                            + encodedID,

                                    new SupabaseHelper.SupabaseCallback() {

                                        @Override
                                        public void onSuccess(String response) {
                                            showMessage(
                                                    "Slot deleted successfully"
                                            );
                                            resetFields();
                                        }

                                        @Override
                                        public void onError(String error) {
                                            showMessage(
                                                    "Delete failed: " + error
                                            );
                                        }
                                    }
                            );

                        } catch (Exception e) {
                            showMessage("Could not check slot");
                        }
                    }

                    @Override
                    public void onError(String error) {
                        showMessage("Check failed: " + error);
                    }
                }
        );
    }

    // VIEW SLOTS FROM SUPABASE
    private void viewSlots() {

        SupabaseHelper.get(
                "parking_slots?select=slot_id,slot_status&order=slot_id.asc",

                new SupabaseHelper.SupabaseCallback() {

                    @Override
                    public void onSuccess(String response) {

                        try {
                            JSONArray slots = new JSONArray(response);

                            if (slots.length() == 0) {
                                showMessage("No parking slots found");
                                return;
                            }

                            StringBuilder result = new StringBuilder();

                            for (int i = 0; i < slots.length(); i++) {

                                JSONObject slot = slots.getJSONObject(i);

                                String id = slot.getString("slot_id");
                                String status = slot.getString("slot_status");

                                result.append("Slot ID: ")
                                        .append(id)
                                        .append("\nStatus: ")
                                        .append(status)
                                        .append("\n\n");
                            }

                            new AlertDialog.Builder(
                                    ManageSlotsActivity.this
                            )
                                    .setTitle("All Parking Slots")
                                    .setMessage(result.toString())
                                    .setPositiveButton("OK", null)
                                    .show();

                        } catch (Exception e) {
                            showMessage("Could not read parking slots");
                        }
                    }

                    @Override
                    public void onError(String error) {
                        showMessage("View failed: " + error);
                    }
                }
        );
    }

    private boolean isValidStatus(String status) {
        return status.equalsIgnoreCase("Available")
                || status.equalsIgnoreCase("Booked");
    }

    private String normalizeStatus(String status) {
        return status.equalsIgnoreCase("Available")
                ? "Available" : "Booked";
    }

    private void resetFields() {
        etSlotID.setText("");
        etSlotStatus.setText("");
    }

    private void showMessage(String message) {
        Toast.makeText(
                ManageSlotsActivity.this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}
