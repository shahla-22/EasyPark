
package com.example.easypark;

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

public class TransactionActivity extends AppCompatActivity {

    EditText etTransactionID, etUserID, etSlotID;
    EditText etTransactionDate, etTransactionAmount;
    EditText etNumberOfDays;

    Button btnAddTransaction, btnUpdateTransaction;
    Button btnDeleteTransaction, btnViewTransactions;
    Button btnReset, btnCalculate, btnBack, btnClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction);

        etTransactionID = findViewById(R.id.etTransactionID);
        etUserID = findViewById(R.id.etUserID);
        etSlotID = findViewById(R.id.etSlotID);
        etTransactionDate = findViewById(R.id.etTransactionDate);
        etTransactionAmount = findViewById(R.id.etTransactionAmount);
        etNumberOfDays = findViewById(R.id.etNumberOfDays);

        btnAddTransaction = findViewById(R.id.btnAddTransaction);
        btnUpdateTransaction = findViewById(R.id.btnUpdateTransaction);
        btnDeleteTransaction = findViewById(R.id.btnDeleteTransaction);
        btnViewTransactions = findViewById(R.id.btnViewTransactions);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);
        btnBack = findViewById(R.id.btnBack);
        btnClose = findViewById(R.id.btnClose);

        btnAddTransaction.setOnClickListener(v -> addTransaction());
        btnUpdateTransaction.setOnClickListener(v -> updateTransaction());
        btnDeleteTransaction.setOnClickListener(v -> deleteTransaction());
        btnViewTransactions.setOnClickListener(v -> viewTransactions());

        btnCalculate.setOnClickListener(v -> calculateAmount());
        btnReset.setOnClickListener(v -> clearFields());

        btnBack.setOnClickListener(v -> finish());
        btnClose.setOnClickListener(v -> closeApplication());
    }

    // Calculate parking amount
    private void calculateAmount() {

        String daysText = etNumberOfDays.getText().toString().trim();

        if (daysText.isEmpty()) {
            etNumberOfDays.setError("Enter number of days");
            return;
        }

        try {
            int days = Integer.parseInt(daysText);

            if (days <= 0) {
                etNumberOfDays.setError(
                        "Days must be greater than zero");
                return;
            }

            double amount = days * 2.0;

            etTransactionAmount.setText(
                    String.format(Locale.US, "%.2f", amount));

            Toast.makeText(this,
                    "Total Amount: " +
                            String.format(Locale.US, "%.2f OMR", amount),
                    Toast.LENGTH_SHORT).show();

        } catch (NumberFormatException e) {
            etNumberOfDays.setError("Enter a valid number");
        }
    }

    // Validate transaction fields
    private boolean validateInputs() {

        if (etTransactionID.getText().toString().trim().isEmpty()
                || etUserID.getText().toString().trim().isEmpty()
                || etSlotID.getText().toString().trim().isEmpty()
                || etTransactionDate.getText().toString().trim().isEmpty()
                || etNumberOfDays.getText().toString().trim().isEmpty()
                || etTransactionAmount.getText().toString().trim().isEmpty()) {

            Toast.makeText(this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            int days = Integer.parseInt(
                    etNumberOfDays.getText().toString().trim());

            double amount = Double.parseDouble(
                    etTransactionAmount.getText().toString().trim());

            if (days <= 0 || amount <= 0) {
                Toast.makeText(this,
                        "Enter valid values",
                        Toast.LENGTH_SHORT).show();
                return false;
            }

            if (Math.abs(amount - days * 2.0) > 0.001) {
                Toast.makeText(this,
                        "Please calculate the correct amount",
                        Toast.LENGTH_SHORT).show();
                return false;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Invalid number",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    // Prepare data for Supabase
    private JSONObject createTransaction() throws Exception {

        JSONObject transaction = new JSONObject();

        transaction.put("transaction_id",
                etTransactionID.getText().toString().trim());

        transaction.put("user_id",
                etUserID.getText().toString().trim());

        transaction.put("slot_id",
                etSlotID.getText().toString().trim());

        transaction.put("transaction_date",
                etTransactionDate.getText().toString().trim());

        transaction.put("transaction_amount",
                Double.parseDouble(
                        etTransactionAmount.getText().toString().trim()));

        transaction.put("number_of_days",
                Integer.parseInt(
                        etNumberOfDays.getText().toString().trim()));

        return transaction;
    }

    // INSERT transaction into Supabase
    private void addTransaction() {

        if (!validateInputs()) return;

        try {
            JSONObject transaction = createTransaction();

            SupabaseHelper.post(
                    "transactions",
                    transaction,
                    new SupabaseHelper.SupabaseCallback() {

                        @Override
                        public void onSuccess(String response) {

                            Toast.makeText(TransactionActivity.this,
                                    "Transaction Added Successfully",
                                    Toast.LENGTH_SHORT).show();

                            clearFields();
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(TransactionActivity.this,
                                    "Error adding transaction: " + error,
                                    Toast.LENGTH_LONG).show();
                        }
                    });

        } catch (Exception e) {
            Toast.makeText(this,
                    "Invalid transaction data",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // UPDATE transaction in Supabase
    private void updateTransaction() {

        if (!validateInputs()) return;

        try {
            String id = etTransactionID.getText().toString().trim();

            JSONObject transaction = createTransaction();

            String path = "transactions?transaction_id=eq."
                    + Uri.encode(id);

            SupabaseHelper.patch(
                    path,
                    transaction,
                    new SupabaseHelper.SupabaseCallback() {

                        @Override
                        public void onSuccess(String response) {

                            try {
                                JSONArray result = new JSONArray(response);

                                if (result.length() > 0) {

                                    Toast.makeText(TransactionActivity.this,
                                            "Transaction Updated Successfully",
                                            Toast.LENGTH_SHORT).show();

                                    clearFields();

                                } else {
                                    Toast.makeText(TransactionActivity.this,
                                            "Transaction Not Found",
                                            Toast.LENGTH_SHORT).show();
                                }

                            } catch (Exception e) {
                                Toast.makeText(TransactionActivity.this,
                                        "Update response error",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(TransactionActivity.this,
                                    "Error updating transaction: " + error,
                                    Toast.LENGTH_LONG).show();
                        }
                    });

        } catch (Exception e) {
            Toast.makeText(this,
                    "Invalid transaction data",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // DELETE transaction from Supabase
    private void deleteTransaction() {

        String id = etTransactionID.getText().toString().trim();

        if (id.isEmpty()) {
            etTransactionID.setError("Enter Transaction ID");
            return;
        }

        String path = "transactions?transaction_id=eq."
                + Uri.encode(id);

        SupabaseHelper.get(
                path + "&select=transaction_id",
                new SupabaseHelper.SupabaseCallback() {

                    @Override
                    public void onSuccess(String response) {

                        try {
                            JSONArray result = new JSONArray(response);

                            if (result.length() == 0) {
                                Toast.makeText(TransactionActivity.this,
                                        "Transaction Not Found",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            SupabaseHelper.delete(
                                    path,
                                    new SupabaseHelper.SupabaseCallback() {

                                        @Override
                                        public void onSuccess(String response) {

                                            Toast.makeText(
                                                    TransactionActivity.this,
                                                    "Transaction Deleted Successfully",
                                                    Toast.LENGTH_SHORT).show();

                                            clearFields();
                                        }

                                        @Override
                                        public void onError(String error) {

                                            Toast.makeText(
                                                    TransactionActivity.this,
                                                    "Error deleting transaction: "
                                                            + error,
                                                    Toast.LENGTH_LONG).show();
                                        }
                                    });

                        } catch (Exception e) {
                            Toast.makeText(TransactionActivity.this,
                                    "Error reading transaction",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String error) {

                        Toast.makeText(TransactionActivity.this,
                                "Error searching transaction: " + error,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // VIEW all transactions from Supabase
    private void viewTransactions() {

        SupabaseHelper.get(
                "transactions?select=*&order=created_at.desc",
                new SupabaseHelper.SupabaseCallback() {

                    @Override
                    public void onSuccess(String response) {

                        try {
                            JSONArray transactions = new JSONArray(response);

                            if (transactions.length() == 0) {
                                Toast.makeText(TransactionActivity.this,
                                        "No Transactions Found",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            StringBuilder result = new StringBuilder();

                            for (int i = 0;
                                 i < transactions.length(); i++) {

                                JSONObject transaction =
                                        transactions.getJSONObject(i);

                                result.append("Transaction ID: ")
                                        .append(transaction.optString(
                                                "transaction_id"))
                                        .append("\nUser ID: ")
                                        .append(transaction.optString(
                                                "user_id"))
                                        .append("\nSlot ID: ")
                                        .append(transaction.optString(
                                                "slot_id"))
                                        .append("\nDate: ")
                                        .append(transaction.optString(
                                                "transaction_date"))
                                        .append("\nNumber of Days: ")
                                        .append(transaction.optString(
                                                "number_of_days"))
                                        .append("\nAmount: ")
                                        .append(transaction.optString(
                                                "transaction_amount"))
                                        .append(" OMR")
                                        .append("\n\n----------------------\n\n");
                            }

                            new AlertDialog.Builder(TransactionActivity.this)
                                    .setTitle("Parking Transactions")
                                    .setMessage(result.toString())
                                    .setPositiveButton("OK", null)
                                    .show();

                        } catch (Exception e) {

                            Toast.makeText(TransactionActivity.this,
                                    "Error viewing transactions",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String error) {

                        Toast.makeText(TransactionActivity.this,
                                "Error loading transactions: " + error,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Reset all fields
    private void clearFields() {

        etTransactionID.setText("");
        etUserID.setText("");
        etSlotID.setText("");
        etTransactionDate.setText("");
        etNumberOfDays.setText("");
        etTransactionAmount.setText("");
    }

    // Close application
    private void closeApplication() {

        new AlertDialog.Builder(this)
                .setTitle("Close Application")
                .setMessage("Are you sure you want to close EasyPark?")
                .setPositiveButton("Yes",
                        (dialog, which) -> finishAffinity())
                .setNegativeButton("No", null)
                .show();
    }
}
