package org.paybridge.db;

import org.h2.tools.RunScript;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseUtilsTest {
    private static final String URL = "jdbc:h2:mem:dbutils;MODE=PostgreSQL;DB_CLOSE_DELAY=-1";
    private static DatabaseUtils databaseUtils;

    @BeforeAll
    static void setUpDatabase() throws Exception {
        databaseUtils = new DatabaseUtils(() -> java.sql.DriverManager.getConnection(URL, "sa", ""));
        try (var connection = databaseUtils.getConnection();
             Reader reader = new InputStreamReader(
                     DatabaseUtilsTest.class.getResourceAsStream("/test-init.sql"),
                     StandardCharsets.UTF_8
             )) {
            RunScript.execute(connection, reader);
        }
    }

    @Test
    void executeWithArgsInsertsRow() {
        databaseUtils.execute(
                "INSERT INTO raw_messages (raw_data, format) VALUES (?, ?)",
                "MTI=0200|11=TRX-2000",
                "ISO8583"
        );

        Integer count = databaseUtils.findOne(
                "SELECT COUNT(*) AS total FROM raw_messages WHERE raw_data = ?",
                rs -> getInt(rs, "total"),
                "MTI=0200|11=TRX-2000"
        );

        assertEquals(1, count);
    }

    @Test
    void executeWithConsumerInsertsRow() {
        databaseUtils.execute(
                "INSERT INTO transactions (raw_message_id, transaction_ref, amount, currency, status) VALUES (?, ?, ?, ?, ?)",
                statement -> {
                    try {
                        statement.setNull(1, java.sql.Types.INTEGER);
                        statement.setString(2, "TRX-CONSUMER");
                        statement.setBigDecimal(3, new BigDecimal("10.00"));
                        statement.setString(4, "USD");
                        statement.setString(5, "APPROVED");
                    } catch (SQLException e) {
                        throw new IllegalStateException(e);
                    }
                }
        );

        String ref = databaseUtils.findOne(
                "SELECT transaction_ref FROM transactions WHERE transaction_ref = ?",
                rs -> getString(rs, "transaction_ref"),
                "TRX-CONSUMER"
        );

        assertEquals("TRX-CONSUMER", ref);
    }

    @Test
    void findOneReturnsNullWhenNoRowsExist() {
        String ref = databaseUtils.findOne(
                "SELECT transaction_ref FROM transactions WHERE transaction_ref = ?",
                rs -> getString(rs, "transaction_ref"),
                "MISSING"
        );

        assertNull(ref);
    }

    @Test
    void findOneThrowsWhenMoreThanOneRowExists() {
        assertThrows(
                IllegalStateException.class,
                () -> databaseUtils.findOne(
                        "SELECT format FROM raw_messages",
                        rs -> getString(rs, "format")
                )
        );
    }

    @Test
    void findManyReturnsAllMatchingRows() {
        List<String> refs = databaseUtils.findMany(
                "SELECT transaction_ref FROM transactions ORDER BY id",
                rs -> getString(rs, "transaction_ref")
        );

        assertEquals(List.of("TRX-1001", "TRX-1002"), refs);
    }

    private static int getInt(ResultSet rs, String column) {
        try {
            return rs.getInt(column);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String getString(ResultSet rs, String column) {
        try {
            return rs.getString(column);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
