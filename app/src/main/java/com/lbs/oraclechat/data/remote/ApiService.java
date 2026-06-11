package com.lbs.oraclechat.data.remote;

import android.util.Log;

import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ApiService {

    private static final String TAG = "OracleChatApi";
    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final int READ_TIMEOUT_MS = 30000;
    private static final int READ_RETRY_ATTEMPTS = 2;
    private static final long READ_RETRY_BACKOFF_MS = 400L;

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
        ApiException lastException = null;
        int attempts = shouldRetry(method) ? READ_RETRY_ATTEMPTS : 1;

        for (int attempt = 1; attempt <= attempts; attempt++) {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(ApiConfig.BASE_URL + path);
                Log.d(TAG, "Iniciando requisicao " + method + " " + url + " tentativa=" + attempt + "/" + attempts
                        + " body=" + (body == null ? "<sem body>" : body.toString()));
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod(method);
                connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
                connection.setReadTimeout(READ_TIMEOUT_MS);
                connection.setInstanceFollowRedirects(true);
                connection.setUseCaches(false);
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                connection.setRequestProperty("ngrok-skip-browser-warning", "true");

                if (body != null) {
                    connection.setDoOutput(true);
                    try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(connection.getOutputStream(), StandardCharsets.UTF_8))) {
                        writer.write(body.toString());
                    }
                }

                int statusCode = connection.getResponseCode();
                Log.d(TAG, "Resposta HTTP " + statusCode + " para " + method + " " + url);
                String response = readResponse(statusCode >= 400 ? connection.getErrorStream() : connection.getInputStream());
                Log.d(TAG, "Payload recebido (" + response.length() + " chars) em " + method + " " + url + ": " + truncate(response));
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
                Log.e(TAG, "Erro de API em " + method + " " + ApiConfig.BASE_URL + path + ": " + exception.getMessage(), exception);
                throw exception;
            } catch (SocketTimeoutException exception) {
                Log.e(TAG, "Timeout em " + method + " " + ApiConfig.BASE_URL + path + " tentativa=" + attempt + "/" + attempts, exception);
                lastException = new ApiException("Falha ao comunicar com a API.", exception, method, ApiConfig.BASE_URL + path, "");
                if (attempt < attempts) {
                    Log.w(TAG, "Repetindo requisicao apos timeout: " + method + " " + ApiConfig.BASE_URL + path);
                    sleepQuietly(READ_RETRY_BACKOFF_MS * attempt);
                    continue;
                }
                throw lastException;
            } catch (IOException exception) {
                Log.e(TAG, "Falha de IO em " + method + " " + ApiConfig.BASE_URL + path + " tentativa=" + attempt + "/" + attempts, exception);
                lastException = new ApiException("Falha ao comunicar com a API.", exception, method, ApiConfig.BASE_URL + path, "");
                if (attempt < attempts && shouldRetry(method)) {
                    Log.w(TAG, "Repetindo requisicao apos IOException: " + method + " " + ApiConfig.BASE_URL + path);
                    sleepQuietly(READ_RETRY_BACKOFF_MS * attempt);
                    continue;
                }
                throw lastException;
            } catch (Exception exception) {
                Log.e(TAG, "Falha inesperada em " + method + " " + ApiConfig.BASE_URL + path, exception);
                throw new ApiException("Falha ao comunicar com a API.", exception, method, ApiConfig.BASE_URL + path, "");
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }

        if (lastException != null) {
            throw lastException;
        }
        throw new ApiException("Falha ao comunicar com a API.", 0);
    }

    private String truncate(String response) {
        if (response == null) {
            return "";
        }
        if (response.length() <= 500) {
            return response;
        }
        return response.substring(0, 500) + "...";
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

    private boolean shouldRetry(String method) {
        return "GET".equalsIgnoreCase(method);
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
