package org.paybridge.db;

public final class DatabaseConfig {
    private DatabaseConfig() {
    }

    public static final String URL = System.getenv().getOrDefault("PAYBRIDGE_DB_URL", "jdbc:postgresql://localhost:5432/paybridge");
    public static final String USER = System.getenv().getOrDefault("PAYBRIDGE_DB_USER", "postgres");
    public static final String PASSWORD = System.getenv().getOrDefault("PAYBRIDGE_DB_PASSWORD", "postgres");
}
