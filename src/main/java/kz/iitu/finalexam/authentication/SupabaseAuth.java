package kz.iitu.finalexam.authentication;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class SupabaseAuth {
    private static String Supabase_URL = "https://dncuqwvttsedqqmlyevb.supabase.co";
    private static String Supabase_Key = "sb_publishable_3O1LiDikAWLgY95y6b63cA_KaY0iLRb";

    private HttpClient client;
    private Gson gson;

    public SupabaseAuth() {
        client = HttpClient.newHttpClient();
        gson = new Gson();
    }

    // Registration
    public void signUp(String fullName, String email, String password) throws IOException, InterruptedException {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);

        JsonObject userData = new JsonObject();
        userData.addProperty("full_name", fullName);

        body.add("data", userData);

        String json = gson.toJson(body);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(Supabase_URL + "/auth/v1/signup"))
                .header("apikey", Supabase_Key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            System.out.println("Status code: " + response.statusCode());
            System.out.println("Error: " + response.body());

            throw new IOException("Failed to send verification code!");
        }
    }


    // Verify Email code
    public void verifyOtp(String email, String code) throws IOException, InterruptedException {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("token", code);
        body.addProperty("type", "signup");

        String json = gson.toJson(body);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Supabase_URL + "/auth/v1/verify"))
                .header("apikey", Supabase_Key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300)
            throw new IOException(response.body());
    }

    // Login
    public UserSession login(String email, String password) throws IOException, InterruptedException {

        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);

        String json = gson.toJson(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Supabase_URL + "/auth/v1/token?grant_type=password"))
                .header("apikey", Supabase_Key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300)
            throw new IOException("Login failed: HTTP " + response.statusCode());

        // Convert response to JSON
        JsonObject responseJson = gson.fromJson(response.body(), JsonObject.class);


        String accessToken = responseJson.get("access_token").getAsString();
        JsonObject user = responseJson.getAsJsonObject("user");

        String userId = user.get("id").getAsString();
        String userEmail = user.get("email").getAsString();

        JsonObject metadata = user.getAsJsonObject("user_metadata");
        String name = "";

        if (metadata != null && metadata.has("full_name") && !metadata.get("full_name").isJsonNull())
            name = metadata.get("full_name").getAsString();

        return new UserSession(userId, name, userEmail, accessToken);
    }


    // Send login verification code
    public void sendLoginOtp(String email) throws IOException, InterruptedException {

        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("create_user", false);

        String json = gson.toJson(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Supabase_URL + "/auth/v1/otp"))
                .header("apikey", Supabase_Key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300)
            throw new IOException("Failed to send verification code: HTTP "
                    + response.statusCode());
    }

    // Verify login code
    public void verifyLoginOtp(String email, String code)
            throws IOException, InterruptedException {

        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("token", code);
        body.addProperty("type", "email");

        String json = gson.toJson(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Supabase_URL + "/auth/v1/verify"))
                .header("apikey", Supabase_Key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300)
            throw new IOException("Verification failed: HTTP "
                    + response.statusCode());
    }


}
