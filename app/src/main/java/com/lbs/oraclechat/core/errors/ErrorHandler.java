package com.lbs.oraclechat.core.errors;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.lbs.oraclechat.data.remote.ApiException;

public final class ErrorHandler {

    private static final String DEFAULT_TAG = "OracleChatError";

    private ErrorHandler() {
    }

    public static void handle(Context context, String tag, String action, Throwable throwable) {
        String safeTag = tag == null || tag.trim().isEmpty() ? DEFAULT_TAG : tag;
        String report = buildReport(action, throwable);
        Log.e(safeTag, report, throwable);
        Toast.makeText(context, userMessage(throwable), Toast.LENGTH_LONG).show();
    }

    public static void log(String tag, String action, Throwable throwable) {
        String safeTag = tag == null || tag.trim().isEmpty() ? DEFAULT_TAG : tag;
        Log.e(safeTag, buildReport(action, throwable), throwable);
    }

    private static String buildReport(String action, Throwable throwable) {
        StringBuilder builder = new StringBuilder();
        builder.append("Action: ").append(action == null ? "N/A" : action).append('\n');
        builder.append("Type: ").append(throwable.getClass().getName()).append('\n');
        builder.append("Message: ").append(nullToDash(throwable.getMessage())).append('\n');

        Throwable rootCause = rootCause(throwable);
        if (rootCause != throwable) {
            builder.append("Root cause type: ").append(rootCause.getClass().getName()).append('\n');
            builder.append("Root cause message: ").append(nullToDash(rootCause.getMessage())).append('\n');
        }

        if (throwable instanceof ApiException) {
            ApiException apiException = (ApiException) throwable;
            builder.append("HTTP status: ").append(apiException.getStatusCode()).append('\n');
            builder.append("HTTP method: ").append(nullToDash(apiException.getMethod())).append('\n');
            builder.append("URL: ").append(nullToDash(apiException.getUrl())).append('\n');
            builder.append("Response body: ").append(nullToDash(apiException.getResponseBody())).append('\n');
        }

        builder.append("Stacktrace:\n").append(Log.getStackTraceString(throwable));
        return builder.toString();
    }

    private static String userMessage(Throwable throwable) {
        if (throwable instanceof ApiException) {
            String message = throwable.getMessage();
            return message == null || message.trim().isEmpty()
                    ? "Nao foi possivel comunicar com a API."
                    : message;
        }

        return "Ocorreu um erro inesperado. Verifique o Logcat.";
    }

    private static Throwable rootCause(Throwable throwable) {
        Throwable cause = throwable;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause;
    }

    private static String nullToDash(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }
}
