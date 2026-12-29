
package com.example.easypark;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class UserDashboardActivity extends AppCompatActivity {

    ListView lvAvailableSlots;
    EditText etBookingDate, etNumberOfDays;
    TextView tvTotalAmount;
    Button btnBookSlot, btnLogout;

    ArrayList<String> availableSlots;
    ArrayAdapter<String> adapter;

    String selectedSlot = "";
    String userEmail = "";

    boolean bookingInProgress = false;

    double totalAmount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        lvAvailableSlots = findViewById(R.id.lvAvailableSlots);
        etBookingDate = findViewById(R.id.etBookingDate);
        etNumberOfDays = findViewById(R.id.etNumberOfDays);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);

        btnBookSlot = findViewById(R.id.btnBookSlot);
        btnLogout = findViewById(R.id.btnLogout);

        userEmail = getIntent().getStringExtra("userEmail");

        if (userEmail == null) {
            userEmail = "";
        }

        lvAvailableSlots.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        loadAvailableSlots();

        lvAvailableSlots.setOnItemClickListener(
                (parent, view, position, id) -> {

                    if (position < availableSlots.size()) {

                        selectedSlot = availableSlots.get(position);

                        Toast.makeText(this,
                                "Selected: " + selectedSlot,
                                Toast.LENGTH_SHORT).show();
                    }
                });

        etNumberOfDays.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                calculateAmount();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnBookSlot.setOnClickListener(v -> bookSelectedSlot());

        btnLogout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    UserDashboardActivity.this,
                    LoginActivity.class);

            startActivity(intent);
            finish();
        });
    }

    private void calculateAmount() {

        String daysText = etNumberOfDays.getText().toString().trim();

        if (daysText.isEmpty()) {
            totalAmount = 0;
        } else {
            try {
                int days = Integer.parseInt(daysText);

                totalAmount = days > 0 ? days * 2.0 : 0;

            } catch (NumberFormatException e) {
                totalAmount = 0;
            }
        }

        tvTotalAmount.setText(
                String.format(Locale.US,
                        "Total Amount: %.2f OMR",
                        totalAmount));
    }

    private void loadAvailableSlots() {

        selectedSlot = "";

        SupabaseHelper.get(
                "parking_slots?slot_status=eq.Available"
                        + "&select=slot_id&order=slot_id.asc",

                new SupabaseHelper.SupabaseCallback() {

                    @Override
                    public void onSuccess(String response) {

                        try {

                            JSONArray slots = new JSONArray(response);

                            availableSlots = new ArrayList<>();

                            for (int i = 0; i < slots.length(); i++) {

                                JSONObject slot = slots.getJSONObject(i);

                                availableSlots.add(
                                        slot.getString("slot_id"));
                            }

                            adapter = new ArrayAdapter<>(
                                    UserDashboardActivity.this,
                                    android.R.layout.simple_list_item_single_choice,
                                    availableSlots);

                            lvAvailableSlots.setAdapter(adapter);

                            if (availableSlots.isEmpty()) {

                                Toast.makeText(
                                        UserDashboardActivity.this,
                                        "No available parking slots",
                                        Toast.LENGTH_SHORT).show();
                            }

                        } catch (Exception e) {

                            Toast.makeText(
                                    UserDashboardActivity.this,
                                    "Could not load parking slots",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String error) {

                        Toast.makeText(
                                UserDashboardActivity.this,
                                "Loading failed: " + error,
                                Toast.LENGTH_LONG).show();
                    }
                }
        );
    }

    private boolean isValidDate(String date) {

        try {

            SimpleDateFormat format =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.US);

            format.setLenient(false);

            Date bookingDate = format.parse(date);

            return bookingDate != null
                    && format.format(bookingDate).equals(date);

        } catch (Exception e) {
            return false;
        }
    }

    private void bookSelectedSlot() {

        if (bookingInProgress) {
            return;
        }

        if (selectedSlot.isEmpty()) {

            Toast.makeText(this,
                    "Please select a parking slot",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (userEmail.isEmpty()) {

            Toast.makeText(this,
                    "User email not found. Please login again.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String bookingDate =
                etBookingDate.getText().toString().trim();

        if (!isValidDate(bookingDate)) {

            etBookingDate.setError("Enter date as YYYY-MM-DD");
            return;
        }

        String daysText =
                etNumberOfDays.getText().toString().trim();

        if (daysText.isEmpty()) {

            etNumberOfDays.setError("Enter number of days");
            return;
        }

        int days;

        try {
            days = Integer.parseInt(daysText);
        } catch (NumberFormatException e) {
            etNumberOfDays.setError("Invalid number of days");
            return;
        }

        if (days <= 0) {

            etNumberOfDays.setError("Days must be greater than zero");
            return;
        }

        totalAmount = days * 2.0;

        bookingInProgress = true;
        btnBookSlot.setEnabled(false);

        reserveParkingSlot(
                selectedSlot,
                bookingDate,
                days,
                totalAmount);
    }

    private void reserveParkingSlot(
            String slotID,
            String bookingDate,
            int days,
            double amount) {

        try {

            JSONObject slotData = new JSONObject();

            slotData.put("slot_status", "Booked");

            String encodedID = Uri.encode(slotID);

            SupabaseHelper.patch(

                    "parking_slots?slot_id=eq."
                            + encodedID
                            + "&slot_status=eq.Available"
                            + "&select=slot_id",

                    slotData,

                    new SupabaseHelper.SupabaseCallback() {

                        @Override
                        public void onSuccess(String response) {

                            try {

                                JSONArray result =
                                        new JSONArray(response);

                                if (result.length() == 0) {

                                    finishBooking();

                                    Toast.makeText(
                                            UserDashboardActivity.this,
                                            "Slot is no longer available",
                                            Toast.LENGTH_LONG).show();

                                    loadAvailableSlots();
                                    return;
                                }

                                saveTransaction(
                                        slotID,
                                        bookingDate,
                                        days,
                                        amount);

                            } catch (Exception e) {

                                finishBooking();

                                Toast.makeText(
                                        UserDashboardActivity.this,
                                        "Could not confirm slot booking",
                                        Toast.LENGTH_LONG).show();

                                loadAvailableSlots();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            finishBooking();

                            Toast.makeText(
                                    UserDashboardActivity.this,
                                    "Booking failed: " + error,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
            );

        } catch (Exception e) {

            finishBooking();

            Toast.makeText(this,
                    "Booking error: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void saveTransaction(
            String slotID,
            String bookingDate,
            int days,
            double amount) {

        try {

            JSONObject transaction = new JSONObject();

            String transactionID =
                    UUID.randomUUID().toString();

            transaction.put("transaction_id", transactionID);
            transaction.put("user_id", userEmail);
            transaction.put("slot_id", slotID);
            transaction.put("transaction_date", bookingDate);
            transaction.put("transaction_amount", amount);
            transaction.put("number_of_days", days);

            SupabaseHelper.post(
                    "transactions",
                    transaction,

                    new SupabaseHelper.SupabaseCallback() {

                        @Override
                        public void onSuccess(String response) {

                            finishBooking();

                            Toast.makeText(
                                    UserDashboardActivity.this,
                                    "Booking and transaction saved successfully!",
                                    Toast.LENGTH_LONG).show();

                            etBookingDate.setText("");
                            etNumberOfDays.setText("");

                            calculateAmount();

                            loadAvailableSlots();
                        }

                        @Override
                        public void onError(String error) {

                            rollbackBooking(slotID);

                            Toast.makeText(
                                    UserDashboardActivity.this,
                                    "Transaction failed: " + error,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
            );

        } catch (Exception e) {

            rollbackBooking(slotID);

            Toast.makeText(this,
                    "Transaction error: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void rollbackBooking(String slotID) {

        try {

            JSONObject slotData = new JSONObject();

            slotData.put("slot_status", "Available");

            SupabaseHelper.patch(
                    "parking_slots?slot_id=eq."
                            + Uri.encode(slotID)
                            + "&slot_status=eq.Booked",

                    slotData,

                    new SupabaseHelper.SupabaseCallback() {

                        @Override
                        public void onSuccess(String response) {

                            finishBooking();
                            loadAvailableSlots();
                        }

                        @Override
                        public void onError(String error) {

                            finishBooking();

                            Toast.makeText(
                                    UserDashboardActivity.this,
                                    "Please check the slot status in Supabase",
                                    Toast.LENGTH_LONG).show();

                            loadAvailableSlots();
                        }
                    }
            );

        } catch (Exception e) {

            finishBooking();

            loadAvailableSlots();
        }
    }

    private void finishBooking() {

        bookingInProgress = false;
        btnBookSlot.setEnabled(true);
    }
}
