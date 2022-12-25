package ir.vidzy.app.downloader;

public class Constants {
    public static int DefaultLengthValue = 500000;
    public static int DEFAULT_HTTP_READ_TIMEOUT = 10;
    public static int RETRY_DELAY_TIME = 2;
    public static int DEAFULT_BUFFER_ITEM_COUNT = 10;
    public static int DEAFULT_BUFFER_LENGTH;
    public static String CERT_FILE;
    public static final int ERROR_CODE_UNAUTHORIZED = 401;
    public static final int ERROR_CODE_NOT_FOUND = 404;
    public static final int ERROR_CODE_NOTING_FETCH = 410;
    public static final int ERROR_CODE_TIMEOUT = 408;
    public static final int ERROR_CODE_STREAMER_READY = 3000;
    public static final int ERROR_CODE_CONTEXT = 3001;
    public static final int ERROR_CODE_TOKEN = 3002;
    public static final String ERROR_STREAMER_READY = "Streamer is not ready";
    public static final String ERROR_CONTEXT = "Context is null";
    public static final String ERROR_TOKEN = "Token is null";
    public static final String ERROR_UNAUTHORIZED = "onUnauthorized";
    public static final String ERROR_REQUEST_TIMEOUT = "timeOut";
    public static final String ERROR_CONTINUE_WITH_DELAY = "Continue with delay";
    public static final String ERROR_NOT_FOUND_LINK = "Progressive not found ";
    public static final String ERROR_NOTING_FETCH = "Nothing fetch data from pod space driver";
    public static final String ERROR_NOT_FOUND_USER = "User not found ";

    public Constants() {
    }

    static {
        DEAFULT_BUFFER_LENGTH = DefaultLengthValue * DEAFULT_BUFFER_ITEM_COUNT;
        CERT_FILE = "-----BEGIN CERTIFICATE-----\nMIIECzCCAvOgAwIBAgIUFxZBfkldSmEc6BVxINLcFpAOzlcwDQYJKoZIhvcNAQEL\nBQAwgZQxCzAJBgNVBAYTAklSMQ8wDQYDVQQIDAZQYXJkaXMxDzANBgNVBAcMBlRl\naHJhbjESMBAGA1UECgwJRmFuYXBTb2Z0MRAwDgYDVQQLDAdQb2RDb3JlMRQwEgYD\nVQQDDAtNYXNvdWRBbGF2aTEnMCUGCSqGSIb3DQEJARYYYWxhdmkubWFzb3VkODlA\nZ21haWwuY29tMB4XDTIxMDEyNTA4MjQ1M1oXDTI0MDEyNTA4MjQ1M1owgZQxCzAJ\nBgNVBAYTAklSMQ8wDQYDVQQIDAZQYXJkaXMxDzANBgNVBAcMBlRlaHJhbjESMBAG\nA1UECgwJRmFuYXBTb2Z0MRAwDgYDVQQLDAdQb2RDb3JlMRQwEgYDVQQDDAtNYXNv\ndWRBbGF2aTEnMCUGCSqGSIb3DQEJARYYYWxhdmkubWFzb3VkODlAZ21haWwuY29t\nMIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAyJZzBdqoJbsu4rnJhvUb\nU9v9VWPNZds/gssTBsLYFdqiRj8kGz/Ti4mj6C0SLjA506sri8+fzECvQKN7fCIE\nNdXPDQ6zSNucXTyE850l8gncAvAAglGAJJW6co4gG+X9Yk2k8yx+3s+2U3BhrSP3\nIULZEaQ/LxllBklLkF6eWftaQDgam0/hYXzNlBHRX89toUZdEdcoOJYFjMZbWxMP\nSeP6p9MS3hQgtAltKsF9O/QHPmjFgPdiXgb4rjtpjM47a2uQSR7ff91luWRWNwp9\nkGQIMd1IPArdRb9ZO7zbJtv9PQNEpd2BZNfKKcUlVzBsYAsWSAzx2nlU2ZzAOOP7\nzwIDAQABo1MwUTAdBgNVHQ4EFgQUf5dRjuS1VKgBxOaSHqrjm1FpyxQwHwYDVR0j\nBBgwFoAUf5dRjuS1VKgBxOaSHqrjm1FpyxQwDwYDVR0TAQH/BAUwAwEB/zANBgkq\nhkiG9w0BAQsFAAOCAQEAiDkrV3GgRMHazEpcAWe41vcxFosncFHPN1YESbzzbHm6\nogSw5KfkUT6NHqioQls5FcdoRwF44LnxsqBaiWUZwvhlaTQ2bfvLmDBPNdKEaoTz\nMpGKFuNhyYl1NuHVF7+7q/J5pr33CVb1h1zZ+L2T7u8LEo8ArkjlcXXuIq5H4KFD\nXYRHXBP/3JAi29ZyfgFAf4OTMSUTjRSJSPsZ4L2bHNiNflEuasYTzh5yM2otvlXq\n2hyaUpPjBMH4jJofhmQH0ZiDLbvFUxjH8Xq5OI8NY0PjposRrBygFOGkyO2zRC8c\nXyulS5Bdk+9mMzN+F3qh/oxhuoBHqZcLzFMZg1T/xQ==\n-----END CERTIFICATE-----";
    }
}
