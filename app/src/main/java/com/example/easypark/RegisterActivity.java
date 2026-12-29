
package com.example.easypark;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class RegisterActivity extends AppCompatActivity {

    EditText etFullName, etRegisterEmail;
    EditText etRegisterPassword, etConfirmPassword;
    Button btnRegister;
    TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etFullName = findViewById(R.id.etFullName);
        etRegisterEmail = findViewById(R.id.etRegisterEmail);
        etRegisterPassword = findViewById(R.id.etRegisterPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnRegister.setOnClickListener(v -> {

            String name = etFullName.getText().toString().trim();
            String email = etRegisterEmail.getText().toString().trim();
            String password = etRegisterPassword.getText().toString();
            String confirmPassword =
                    etConfirmPassword.getText().toString();

            if (name.isEmpty() || email.isEmpty()
                    || password.isEmpty() || confirmPassword.isEmpty()) {

                Toast.makeText(this, "Please fill all fields",
                        Toast.LENGTH_SHORT).show();

            } else if (!android.util.Patterns.EMAIL_ADDRESS
                    .matcher(email).matches()) {

                Toast.makeText(this, "Enter a valid email",
                        Toast.LENGTH_SHORT).show();

            } else if (!password.equals(confirmPassword)) {

                Toast.makeText(this, "Passwords do not match",
                        Toast.LENGTH_SHORT).show();

            } else if (UserStorage.isEmailRegistered(this, email)) {

                Toast.makeText(this, "Email already registered",
                        Toast.LENGTH_SHORT).show();

            } else {

                registerInSupabase(name, email, password);
            }
        });

        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void registerInSupabase(
            String name, String email, String password) {

        btnRegister.setEnabled(false);

        try {
            JSONObject data = new JSONObject();

            data.put("name", name);
            data.put("email", email);
            data.put("password",
                    UserStorage.hashPassword(password));

            SupabaseHelper.post(
                    "users",
                    data,
                    new SupabaseHelper.SupabaseCallback() {

                        @Override
                        public void onSuccess(String response) {

                            boolean saved = UserStorage.registerUser(
                                    RegisterActivity.this,
                                    name,
                                    email,
                                    password
                            );

                            btnRegister.setEnabled(true);

                            if (saved) {
                                Toast.makeText(
                                        RegisterActivity.this,
                                        "Registration successful!",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Intent intent = new Intent(
                                        RegisterActivity.this,
                                        LoginActivity.class
                                );

                                startActivity(intent);
                                finish();

                            } else {
                                Toast.makeText(
                                        RegisterActivity.this,
                                        "Account saved in database, but local saving failed.",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            btnRegister.setEnabled(true);

                            Toast.makeText(
                                    RegisterActivity.this,
                                    "Registration failed: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            btnRegister.setEnabled(true);

            Toast.makeText(
                    this,
                    "Registration error: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
