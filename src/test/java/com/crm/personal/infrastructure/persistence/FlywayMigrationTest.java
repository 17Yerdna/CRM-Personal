package com.crm.personal.infrastructure.persistence;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlywayMigrationTest {

    @Test
    void appliesAllSqliteMigrations() throws Exception {
        Path db = Files.createTempFile("crm-personal-migration", ".db");
        String url = "jdbc:sqlite:" + db.toAbsolutePath();

        Flyway.configure()
            .dataSource(url, null, null)
            .locations("classpath:db/migration")
            .mixed(true)
            .load()
            .migrate();

        try (var connection = DriverManager.getConnection(url);
             var statement = connection.createStatement()) {
            try (var rs = statement.executeQuery("SELECT COUNT(*) FROM flyway_schema_history WHERE success = 1")) {
                assertTrue(rs.next());
                assertEquals(3, rs.getInt(1));
            }

            assertTableExists(statement, "etiquetas");
            assertTableExists(statement, "contacto_relaciones");
            assertIndexDoesNotExist(statement, "idx_etiquetas_padre_id");
        } finally {
            Files.deleteIfExists(db);
        }
    }

    private void assertTableExists(java.sql.Statement statement, String tableName) throws Exception {
        try (var rs = statement.executeQuery(
            "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = '" + tableName + "'")) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }

    private void assertIndexDoesNotExist(java.sql.Statement statement, String indexName) throws Exception {
        try (var rs = statement.executeQuery(
            "SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' AND name = '" + indexName + "'")) {
            assertTrue(rs.next());
            assertFalse(rs.getInt(1) > 0);
        }
    }
}
