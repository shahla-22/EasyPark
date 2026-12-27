
package com.example.easypark;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

public class UserStorage {

    private static final String PREF_NAME = "EasyParkUsers";
    private static final String SLOT_PREF = "EasyParkSlots";

    public static void saveUser(Context context,
                                String name,
                                String email,
                                String password) {

        SharedPreferences preferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        String hashedPassword = hashPassword(password);

        preferences.edit()
                .putString("name", name)
                .putString("email", email)
                .putString("password", hashedPassword)
                .apply();
    }

    public static boolean checkUser(Context context,
                                    String email,
                                    String password) {

        SharedPreferences preferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        String savedEmail = preferences.getString("email", "");
        String savedPassword = preferences.getString("password", "");

        return email.equals(savedEmail)
                && hashPassword(password).equals(savedPassword);
    }

    private static String hashPassword(String password) {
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

    private static void saveSlots(Context context, JSONArray slots) {
        SharedPreferences preferences =
                context.getSharedPreferences(SLOT_PREF, Context.MODE_PRIVATE);

        preferences.edit()
                .putString("slots", slots.toString())
                .apply();
    }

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
}
