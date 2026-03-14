package com.example.system_leveling.network;

import android.util.Log;
import com.example.system_leveling.data.PlayerStats;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseManager {
    private static final String TAG = "SupabaseManager";
    private static final String SUPABASE_URL = "https://fdebdceoqgtwrqeppvbt.supabase.co";
    private static final String SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImZkZWJkY2VvcWd0d3JxZXBwdmJ0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzI4OTUyMDEsImV4cCI6MjA4ODQ3MTIwMX0.jkyfY5KY0wh67Mimujl7R3clQLTE7VvC3T8vOqCMJQU";
    
    // Stored after login to authenticate REST requests
    public static String accessToken = null;

    private static final OkHttpClient client = new OkHttpClient();
    private static final Gson gson = new Gson();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    // Returns the best available auth token
    private static String getAuthToken() {
        return accessToken != null ? accessToken : SUPABASE_KEY;
    }

    public interface SupabaseCallback<T> {
        void onSuccess(T result);
        void onError(Exception e);
    }

    public static void signup(String email, String password, SupabaseCallback<String> callback) {
        String url = SUPABASE_URL + "/auth/v1/signup";
        JsonObject json = new JsonObject();
        json.addProperty("email", email);
        json.addProperty("password", password);
        
        // Auto-confirm for development (optional)
        JsonObject options = new JsonObject();
        options.addProperty("data", new JsonObject().toString());
        
        RequestBody body = RequestBody.create(json.toString(), JSON);
        
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseData = response.body() != null ? response.body().string() : "";
                if (response.isSuccessful()) {
                    try {
                        JsonObject jsonObject = gson.fromJson(responseData, JsonObject.class);
                        String userId = "";
                        if (jsonObject.has("id")) {
                            userId = jsonObject.get("id").getAsString();
                        } else if (jsonObject.has("user") && !jsonObject.get("user").isJsonNull()) {
                            userId = jsonObject.getAsJsonObject("user").get("id").getAsString();
                        }
                        
                        if (userId.isEmpty()) {
                             callback.onError(new Exception("No se obtuvo ID de usuario. Revisa si el correo ya existe o requiere confirmación."));
                        } else {
                             callback.onSuccess(userId);
                        }
                    } catch (Exception e) {
                        callback.onError(new Exception("Error al procesar registro: " + e.getMessage()));
                    }
                } else {
                    // Parse error message from Supabase
                    String errorMessage = "Fallo en registro";
                    try {
                        JsonObject errorJson = gson.fromJson(responseData, JsonObject.class);
                        if (errorJson.has("error_description")) {
                            errorMessage = errorJson.get("error_description").getAsString();
                        } else if (errorJson.has("msg")) {
                            errorMessage = errorJson.get("msg").getAsString();
                        }
                    } catch (Exception e) {
                        errorMessage = "Fallo en registro: " + responseData;
                    }
                    callback.onError(new Exception(errorMessage));
                }
                response.close();
            }
        });
    }

    public static void login(String email, String password, SupabaseCallback<String> callback) {
        String url = SUPABASE_URL + "/auth/v1/token?grant_type=password";
        JsonObject json = new JsonObject();
        json.addProperty("email", email);
        json.addProperty("password", password);
        
        RequestBody body = RequestBody.create(json.toString(), JSON);
        
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseData = response.body() != null ? response.body().string() : "";
                Log.d(TAG, "Login Response Code: " + response.code());
                
                if (response.isSuccessful()) {
                    try {
                        JsonObject jsonObject = gson.fromJson(responseData, JsonObject.class);
                        String userId = jsonObject.getAsJsonObject("user").get("id").getAsString();
                        // Save access_token for authenticated requests
                        if (jsonObject.has("access_token")) {
                            accessToken = jsonObject.get("access_token").getAsString();
                        }
                        Log.d(TAG, "Login successful, userId: " + userId);
                        callback.onSuccess(userId);
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing login response", e);
                        callback.onError(new Exception("Error al procesar login: " + e.getMessage()));
                    }
                } else {
                    String errorMessage = "Credenciales incorrectas o cuenta no confirmada";
                    try {
                        JsonObject errorJson = gson.fromJson(responseData, JsonObject.class);
                        if (errorJson.has("error_description")) {
                            errorMessage = errorJson.get("error_description").getAsString();
                        } else if (errorJson.has("msg")) {
                            errorMessage = errorJson.get("msg").getAsString();
                        } else if (errorJson.has("message")) {
                            errorMessage = errorJson.get("message").getAsString();
                        }
                        Log.e(TAG, "Login failed: " + errorMessage);
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing error response", e);
                    }
                    callback.onError(new Exception(errorMessage));
                }
                response.close();
            }
        });
    }

    public static void createProfile(String userId, String email, String name, SupabaseCallback<Void> callback) {
        String url = SUPABASE_URL + "/rest/v1/profiles";

        // Only send fields that exist in the profiles table
        JsonObject profileJson = new JsonObject();
        profileJson.addProperty("id", userId);
        profileJson.addProperty("level", 1);
        profileJson.addProperty("current_exp", 0.0);
        profileJson.addProperty("required_exp", 100.0);
        profileJson.addProperty("rank", "E-Rank");
        profileJson.addProperty("strength", 10);
        profileJson.addProperty("agility", 10);
        profileJson.addProperty("intelligence", 10);
        profileJson.addProperty("vitality", 10);
        profileJson.addProperty("sense", 10);
        profileJson.addProperty("onboarding_completed", false);

        RequestBody body = RequestBody.create(profileJson.toString(), JSON);

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + getAuthToken())
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "createProfile failed", e);
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String resp = response.body() != null ? response.body().string() : "";
                if (response.isSuccessful()) {
                    Log.d(TAG, "Profile created for user: " + userId);
                    callback.onSuccess(null);
                } else {
                    Log.e(TAG, "createProfile error " + response.code() + ": " + resp);
                    callback.onError(new Exception("No se pudo crear el perfil: " + response.code()));
                }
                response.close();
            }
        });
    }

    public static void savePlayerStats(String userId, PlayerStats stats, SupabaseCallback<Void> callback) {
        if (userId == null || userId.isEmpty()) {
            callback.onError(new Exception("User ID is null or empty"));
            return;
        }

        // Build JSON with only the columns that exist in the profiles table
        JsonObject statsJson = new JsonObject();
        statsJson.addProperty("id", userId); // required for upsert
        statsJson.addProperty("level", stats.getLevel());
        statsJson.addProperty("current_exp", stats.getCurrentExp());
        statsJson.addProperty("required_exp", stats.getRequiredExp());
        statsJson.addProperty("rank", stats.getRank());
        statsJson.addProperty("strength", stats.getStrength());
        statsJson.addProperty("agility", stats.getAgility());
        statsJson.addProperty("intelligence", stats.getIntelligence());
        statsJson.addProperty("vitality", stats.getVitality());
        statsJson.addProperty("sense", stats.getSense());

        Log.d(TAG, "Saving stats for " + userId + ": " + statsJson);

        RequestBody body = RequestBody.create(statsJson.toString(), JSON);

        // Use upsert (POST with Prefer: resolution=merge-duplicates) so it works
        // both when the row exists and when it doesn't
        String url = SUPABASE_URL + "/rest/v1/profiles";
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + getAuthToken())
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "resolution=merge-duplicates,return=minimal")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "savePlayerStats failed", e);
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String body2 = response.body() != null ? response.body().string() : "";
                if (response.isSuccessful()) {
                    Log.d(TAG, "Stats saved OK for user: " + userId);
                    callback.onSuccess(null);
                } else {
                    Log.e(TAG, "Error saving stats: " + response.code() + " - " + body2);
                    callback.onError(new Exception("Error al guardar stats: " + response.code() + " " + body2));
                }
                response.close();
            }
        });
    }

    public static void loadPlayerStats(String userId, SupabaseCallback<PlayerStats> callback) {
        if (userId == null || userId.isEmpty()) {
            callback.onError(new Exception("User ID is null or empty"));
            return;
        }
        String url = SUPABASE_URL + "/rest/v1/profiles?id=eq." + userId + "&select=*";
        
        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + getAuthToken())
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "loadPlayerStats failed", e);
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseData = response.body() != null ? response.body().string() : "";
                Log.d(TAG, "loadPlayerStats response: " + response.code() + " - " + responseData);
                if (response.isSuccessful()) {
                    try {
                        PlayerStats[] statsArray = gson.fromJson(responseData, PlayerStats[].class);
                        if (statsArray != null && statsArray.length > 0) {
                            callback.onSuccess(statsArray[0]);
                        } else {
                            callback.onError(new Exception("No se encontró el perfil"));
                        }
                    } catch (Exception e) {
                        callback.onError(e);
                    }
                } else {
                    callback.onError(new Exception("Error al cargar stats: " + responseData));
                }
                response.close();
            }
        });
    }

    public static void checkOnboardingStatus(String userId, SupabaseCallback<Boolean> callback) {
        String url = SUPABASE_URL + "/rest/v1/profiles?id=eq." + userId + "&select=onboarding_completed";
        
        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Failed to check onboarding status", e);
                // If network fails, assume not completed
                callback.onSuccess(false);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseData = response.body() != null ? response.body().string() : "";
                Log.d(TAG, "Onboarding check response: " + responseData);
                
                if (response.isSuccessful()) {
                    try {
                        JsonObject[] profiles = gson.fromJson(responseData, JsonObject[].class);
                        if (profiles != null && profiles.length > 0) {
                            JsonObject profile = profiles[0];
                            boolean completed = profile.has("onboarding_completed") && 
                                              profile.get("onboarding_completed").getAsBoolean();
                            callback.onSuccess(completed);
                        } else {
                            // Profile doesn't exist yet, onboarding not completed
                            callback.onSuccess(false);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing onboarding status", e);
                        callback.onSuccess(false);
                    }
                } else {
                    Log.e(TAG, "Failed to check onboarding: " + responseData);
                    callback.onSuccess(false);
                }
                response.close();
            }
        });
    }

    public static void updateOnboardingStatus(String userId, boolean completed, SupabaseCallback<Void> callback) {
        String url = SUPABASE_URL + "/rest/v1/profiles?id=eq." + userId;
        
        JsonObject updateJson = new JsonObject();
        updateJson.addProperty("onboarding_completed", completed);
        
        RequestBody body = RequestBody.create(updateJson.toString(), JSON);
        
        Request request = new Request.Builder()
                .url(url)
                .patch(body)
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Failed to update onboarding status", e);
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Onboarding status updated successfully");
                    callback.onSuccess(null);
                } else {
                    String responseData = response.body() != null ? response.body().string() : "";
                    Log.e(TAG, "Failed to update onboarding: " + responseData);
                    callback.onError(new Exception("Error al actualizar onboarding: " + response.code()));
                }
                response.close();
            }
        });
    }
}
