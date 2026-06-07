package com.lbs.oraclechat.data.remote;

import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ApiService {

    public JSONObject get(String path) throws ApiException {
        return request("GET", path, null);
    }

    public JSONObject post(String path, JSONObject body) throws ApiException {
        return request("POST", path, body);
    }

    public JSONObject put(String path, JSONObject body) throws ApiException {
        return request("PUT", path, body);
    }

    public JSONObject delete(String path) throws ApiException {
        return request("DELETE", path, null);
    }

    private JSONObject request(String method, String path, JSONObject body) throws ApiException {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(ApiConfig.BASE_URL + path);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod(method);
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");

            if (body != null) {
                connection.setDoOutput(true);
                try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(connection.getOutputStream(), StandardCharsets.UTF_8))) {
                    writer.write(body.toString());
                }
            }

            int statusCode = connection.getResponseCode();
            String response = readResponse(statusCode >= 400 ? connection.getErrorStream() : connection.getInputStream());
            Object parsed = new JSONTokener(response).nextValue();
            if (!(parsed instanceof JSONObject)) {
                throw new ApiException(
                        "A API retornou um payload invalido. Era esperado um objeto JSON.",
                        statusCode,
                        method,
                        url.toString(),
                        response
                );
            }

            JSONObject json = (JSONObject) parsed;

            if (statusCode >= 400 || !json.optBoolean("success", false)) {
                JSONObject error = json.optJSONObject("error");
                String message = error != null
                        ? error.optString("message", json.optString("message", "Erro na API."))
                        : json.optString("message", "Erro na API.");
                String details = error != null ? error.optString("details", "") : "";
                throw new ApiException(
                        details.isEmpty() ? message : message + " " + details,
                        statusCode,
                        method,
                        url.toString(),
                        response
                );
            }

            return json.optJSONObject("data");
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            String requestUrl = ApiConfig.BASE_URL + path;
            throw new ApiException("Falha ao comunicar com a API.", exception, method, requestUrl, "");
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String readResponse(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "{}";
        }

        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }
}
