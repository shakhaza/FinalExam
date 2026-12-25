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


    public UserSession login(String email, String password) throws IOException, InterruptedException {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);

        String json = gson.toJson(body);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(Supabase_URL + "/auth/v1/token?grant_type=password")).header("apikey", Supabase_Key).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300)
            throw new IOException("Login failed: HTTP " + response.statusCode());

        return readSession(response.body());
    }

    private UserSession readSession(String json) throws IOException {
        JsonObject responseJson = gson.fromJson(json, JsonObject.class);
        if (responseJson == null || !responseJson.has("user") || !responseJson.has("access_token"))
            throw new IOException("Missing authentication session");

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



    public void sendLoginOtp(String email) throws IOException, InterruptedException {
        sendCode(email, false);
    }


    public void sendRegistrationOtp(String email) throws IOException, InterruptedException {
        sendCode(email, true);
    }


    private void sendCode(String email, boolean createUser) throws IOException, InterruptedException {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("create_user", createUser);

        String json = gson.toJson(body);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(Supabase_URL + "/auth/v1/otp")).header("apikey", Supabase_Key).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300)
            throw new IOException("Failed to send verification code: HTTP " + response.statusCode());
    }

    // Verify login code
    public UserSession verifyLoginOtp(String email, String code) throws IOException, InterruptedException {
        return verifyCode(email, code, "email");
    }

    public UserSession verifyRecovery(String email, String code) throws IOException, InterruptedException {
        return verifyCode(email, code, "recovery");
    }

    private UserSession verifyCode(String email, String code, String type) throws IOException, InterruptedException {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("token", code);
        body.addProperty("type", type);

        String json = gson.toJson(body);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(Supabase_URL + "/auth/v1/verify")).header("apikey", Supabase_Key).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300)
            throw new IOException("Verification failed: HTTP " + response.statusCode());

        return readSession(response.body());
    }

    public void sendRecovery(String email) throws IOException, InterruptedException {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Supabase_URL + "/auth/v1/recover"))
                .timeout(java.time.Duration.ofSeconds(15))
                .header("apikey", Supabase_Key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body))).build();
        int status = client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
        if (status < 200 || status >= 300)
            throw new IOException("Recovery request failed");
    }
}
