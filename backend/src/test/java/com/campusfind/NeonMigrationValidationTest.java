package com.campusfind;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class NeonMigrationValidationTest {

    static String buildJdbcUrl(String host, String database) {
        if (host == null || host.isBlank() || host.contains("@") || host.contains("://") || host.contains("/")) {
            throw new IllegalArgumentException("Invalid PostgreSQL hostname.");
        }
        if (database == null || database.isBlank() || database.contains("@") || database.contains("/")) {
            throw new IllegalArgumentException("Invalid PostgreSQL database name.");
        }
        return "jdbc:postgresql://" + host.trim() + ":5432/" + database.trim() + "?sslmode=require&channel_binding=require";
    }

    @Test
    void jdbcUrlBuilderRejectsEmbeddedCredentialsAndBuildsValidUrl() throws Exception {
        String url = buildJdbcUrl("ep-dummy-123.us-east-2.aws.neon.tech", "neondb");
        assertEquals("jdbc:postgresql://ep-dummy-123.us-east-2.aws.neon.tech:5432/neondb?sslmode=require&channel_binding=require", url);
        assertFalse(url.contains("@"));
        assertTrue(new org.postgresql.Driver().acceptsURL(url));
        assertThrows(IllegalArgumentException.class, () -> buildJdbcUrl("user:pass@ep-dummy.neon.tech", "neondb"));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "RUN_NEON_TEST", matches = "true")
    void driverAcceptsUrlAndFlywayMigratesOnRealNeonPostgres() throws Exception {
        String url = System.getenv("DB_URL");
        String username = System.getenv("DB_USERNAME");
        String password = System.getenv("DB_PASSWORD");

        assertNotNull(url, "DB_URL must be set");
        assertNotNull(username, "DB_USERNAME must be set");
        assertNotNull(password, "DB_PASSWORD must be set");
        assertTrue(url.startsWith("jdbc:postgresql://"), "DB_URL must start with jdbc:postgresql://");
        assertFalse(url.contains("@"), "DB_URL must not contain embedded credentials (@)");

        org.postgresql.Driver pgDriver = new org.postgresql.Driver();
        assertTrue(pgDriver.acceptsURL(url), "org.postgresql.Driver must accept URL");

        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            assertFalse(conn.isClosed(), "Neon connection must be open");
            assertTrue(conn.getMetaData().getDatabaseProductName().toLowerCase().contains("postgresql"));
        }

        Flyway flyway = Flyway.configure()
                .dataSource(url, username, password)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .load();
        flyway.migrate();

        try (Connection conn = DriverManager.getConnection(url, username, password);
             Statement stmt = conn.createStatement()) {
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) FROM information_schema.tables " +
                    "WHERE table_schema = 'public' AND table_name IN ('users','items','claims','notifications')")) {
                assertTrue(rs.next());
                assertEquals(4, rs.getInt(1), "All 4 tables must exist in Neon public schema");
            }
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) FROM information_schema.columns " +
                    "WHERE table_schema = 'public' AND table_name = 'users' AND column_name = 'account_status'")) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt(1), "users.account_status column must exist");
            }
        }
    }
}
