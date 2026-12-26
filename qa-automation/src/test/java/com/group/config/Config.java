package com.group.config;

/** Settings in one place. Override with -D on the command line, e.g. -DbaseUrl=http://host:8080 */
public final class Config {
    private Config() { }

    public static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");
    public static final boolean HEADLESS =
            Boolean.parseBoolean(System.getProperty("headless", "true"));
    /** Playwright default timeout for every action and assertion, in milliseconds. */
    public static final int TIMEOUT_MS = Integer.getInteger("timeoutMs", 8000);

    // Default accounts created by the application on first start (SRS 3.1)
    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASS = "Admin@123";
    public static final String CLIENT_USER = "user";
    public static final String CLIENT_PASS = "User@123";
}
