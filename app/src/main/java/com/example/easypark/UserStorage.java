
package com.example.easypark;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class UserStorage {

    private static final String PREF_NAME = "EasyParkUsers";
    private static final String SLOT_PREF = "EasyParkSlots";
    private static final String USERS_KEY = "users";

    private static final String ADMIN_EMAIL = "admin@easypark.com";
    private static final String ADMIN_PASSWORD = "Admin123";

    // Admin login
    public static boolean isAdminLogin(String email, String password) {
        return email.equalsIgnoreCase(ADMIN_EMAIL)
                && password.equals(ADMIN_PASSWORD);
    }

    // Register a new user locally
    public static boolean registerUser(Context context,
                                       String name,
                                       String email,
                                       String password) {

        SharedPreferences preferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        JSONArray users = getUsers(context);

        try {
            for (int i = 0; i < users.length(); i++) {
                JSONObject user = users.getJSONObject(i);

                if (user.getString("email").equalsIgnoreCase(email)) {
                    return false;
                }
            }

            String oldEmail = preferences.getString("email", "");

            if (email.equalsIgnoreCase(oldEmail)) {
                return false;
            }

            JSONObject newUser = new JSONObject();
            newUser.put("name", name);
            newUser.put("email", email);
            newUser.put("password", hashPassword(password));
            newUser.put("role", "USER");

            users.put(newUser);

            preferences.edit()
                    .putString(USERS_KEY, users.toString())
                    .apply();

            return true;

        } catch (Exception e) {
            return false;
        }
    }

    // Keep old method for compatibility
    public static void saveUser(Context context,
                                String name,
                                String email,
                                String password) {
        registerUser(context, name, email, password);
    }

    // Read registered users
    private static JSONArray getUsers(Context context) {

        SharedPreferences preferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        String data = preferences.getString(USERS_KEY, "[]");

        try {
            return new JSONArray(data);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    // Check if email already exists locally
    public static boolean isEmailRegistered(Context context, String email) {

        JSONArray users = getUsers(context);

        try {
            for (int i = 0; i < users.length(); i++) {
                JSONObject user = users.getJSONObject(i);

                if (user.getString("email").equalsIgnoreCase(email)) {
                    return true;
                }
            }

            SharedPreferences preferences =
                    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

            return email.equalsIgnoreCase(
                    preferences.getString("email", ""));

        } catch (Exception e) {
            return false;
        }
    }

    // Check normal user login
    public static boolean checkUser(Context context,
                                    String email,
                                    String password) {

        JSONArray users = getUsers(context);
        String hashedPassword = hashPassword(password);

        try {
            for (int i = 0; i < users.length(); i++) {
                JSONObject user = users.getJSONObject(i);

                if (user.getString("email").equalsIgnoreCase(email)
                        && user.getString("password").equals(hashedPassword)) {
                    return true;
                }
            }

            SharedPreferences preferences =
                    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

            String oldEmail = preferences.getString("email", "");
            String oldPassword = preferences.getString("password", "");

            return email.equalsIgnoreCase(oldEmail)
                    && hashedPassword.equals(oldPassword);

        } catch (Exception e) {
            return false;
        }
    }

    // Get registered user's name
    public static String getUserName(Context context, String email) {

        JSONArray users = getUsers(context);

        try {
            for (int i = 0; i < users.length(); i++) {
                JSONObject user = users.getJSONObject(i);

                if (user.getString("email").equalsIgnoreCase(email)) {
                    return user.getString("name");
                }
            }

            SharedPreferences preferences =
                    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

            if (email.equalsIgnoreCase(
                    preferences.getString("email", ""))) {
                return preferences.getString("name", "");
            }

        } catch (Exception e) {
            return "";
        }

        return "";
    }

    // Hash password using SHA-256
    public static String hashPassword(String password) {

        try {
            java.security.MessageDigest digest =
                    java.security.MessageDigest.getInstance("SHA-256");

            byte[] bytes = digest.digest(
                    password.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            StringBuilder result = new StringBuilder();

            for (byte b : bytes) {
                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // Get parking slots
    private static JSONArray getSlots(Context context) {

        SharedPreferences preferences =
                context.getSharedPreferences(SLOT_PREF, Context.MODE_PRIVATE);

        String data = preferences.getString("slots", "[]");

        try {
            return new JSONArray(data);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    // Save parking slots
    private static void saveSlots(Context context, JSONArray slots) {

        SharedPreferences preferences =
                context.getSharedPreferences(SLOT_PREF, Context.MODE_PRIVATE);

        preferences.edit()
                .putString("slots", slots.toString())
                .apply();
    }

    // Add parking slot
    public static boolean addSlot(Context context, String id, String status) {

        JSONArray slots = getSlots(context);

        try {
            for (int i = 0; i < slots.length(); i++) {
                if (slots.getJSONObject(i).getString("id").equals(id)) {
                    return false;
                }
            }

            JSONObject slot = new JSONObject();
            slot.put("id", id);
            slot.put("status", status);

            slots.put(slot);
            saveSlots(context, slots);

            return true;

        } catch (Exception e) {
            return false;
        }
    }

    // Update parking slot
    public static boolean updateSlot(Context context,
                                     String id,
                                     String status) {

        JSONArray slots = getSlots(context);

        try {
            for (int i = 0; i < slots.length(); i++) {
                JSONObject slot = slots.getJSONObject(i);

                if (slot.getString("id").equals(id)) {
                    slot.put("status", status);
                    saveSlots(context, slots);
                    return true;
                }
            }
        } catch (Exception e) {
            return false;
        }

        return false;
    }

    // Delete parking slot
    public static boolean deleteSlot(Context context, String id) {

        JSONArray slots = getSlots(context);

        try {
            JSONArray updatedSlots = new JSONArray();
            boolean found = false;

            for (int i = 0; i < slots.length(); i++) {
                JSONObject slot = slots.getJSONObject(i);

                if (slot.getString("id").equals(id)) {
                    found = true;
                } else {
                    updatedSlots.put(slot);
                }
            }

            if (found) {
                saveSlots(context, updatedSlots);
            }

            return found;

        } catch (Exception e) {
            return false;
        }
    }

    // View all parking slots
    public static String getAllSlots(Context context) {

        JSONArray slots = getSlots(context);
        StringBuilder result = new StringBuilder();

        if (slots.length() == 0) {
            return "No parking slots found.";
        }

        try {
            for (int i = 0; i < slots.length(); i++) {
                JSONObject slot = slots.getJSONObject(i);

                result.append("Slot ID: ")
                        .append(slot.getString("id"))
                        .append("\nStatus: ")
                        .append(slot.getString("status"))
                        .append("\n\n");
            }
        } catch (Exception e) {
            return "Error reading slots.";
        }

        return result.toString();
    }

    // Get available parking slots
    public static ArrayList<String> getAvailableSlots(Context context) {

        JSONArray slots = getSlots(context);
        ArrayList<String> availableSlots = new ArrayList<>();

        try {
            for (int i = 0; i < slots.length(); i++) {

                JSONObject slot = slots.getJSONObject(i);
                String status = slot.getString("status");

                if (status.equalsIgnoreCase("Available")) {
                    availableSlots.add(slot.getString("id"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return availableSlots;
    }

    // Book a parking slot
    public static boolean bookSlot(Context context,
                                   String id,
                                   String userEmail) {

        JSONArray slots = getSlots(context);

        try {
            for (int i = 0; i < slots.length(); i++) {

                JSONObject slot = slots.getJSONObject(i);

                if (slot.getString("id").equals(id)) {

                    if (!slot.getString("status")
                            .equalsIgnoreCase("Available")) {
                        return false;
                    }

                    slot.put("status", "Booked");
                    slot.put("bookedBy", userEmail);

                    saveSlots(context, slots);

                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
