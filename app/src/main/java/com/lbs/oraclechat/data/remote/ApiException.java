package com.lbs.oraclechat.data.remote;

public class ApiException extends Exception {

    private final int statusCode;
    private final String method;
    private final String url;
    private final String responseBody;

    public ApiException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
        this.method = "";
        this.url = "";
        this.responseBody = "";
    }

    public ApiException(String message, int statusCode, String method, String url, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.method = method;
        this.url = url;
        this.responseBody = responseBody;
    }

    public ApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
        this.method = "";
        this.url = "";
        this.responseBody = "";
    }

    public ApiException(String message, Throwable cause, String method, String url, String responseBody) {
        super(message, cause);
        this.statusCode = 0;
        this.method = method;
        this.url = url;
        this.responseBody = responseBody;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getMethod() {
        return method;
    }

    public String getUrl() {
        return url;
    }

    public String getResponseBody() {
        return responseBody;
    }
}
