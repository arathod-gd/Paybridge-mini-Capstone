package org.paybridge.repository;

import org.paybridge.db.DatabaseUtils;
import org.paybridge.model.Transaction;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

public class TransactionRepositoryImpl implements TransactionRepository {
    private static final String INSERT_SQL = """
            INSERT INTO transactions (raw_message_id, transaction_ref, amount, currency, status)
            VALUES (?, ?, ?, ?, ?)
            """;
    private static final String FIND_BY_ID_SQL = """
            SELECT id, raw_message_id, transaction_ref, amount, currency, status, created_at
            FROM transactions
            WHERE id = ?
            """;
    private static final String FIND_ALL_SQL = """
            SELECT id, raw_message_id, transaction_ref, amount, currency, status, created_at
            FROM transactions
            ORDER BY id
            """;
    private static final String FIND_BY_RAW_MESSAGE_ID_SQL = """
            SELECT id, raw_message_id, transaction_ref, amount, currency, status, created_at
            FROM transactions
            WHERE raw_message_id = ?
            ORDER BY id
            """;
    private static final String UPDATE_SQL = """
            UPDATE transactions
            SET raw_message_id = ?, transaction_ref = ?, amount = ?, currency = ?, status = ?
            WHERE id = ?
            """;
    private static final String DELETE_SQL = "DELETE FROM transactions WHERE id = ?";
    private final DatabaseUtils databaseUtils;

    public TransactionRepositoryImpl() {
        this(new DatabaseUtils());
    }

    public TransactionRepositoryImpl(DatabaseUtils databaseUtils) {
        this.databaseUtils = databaseUtils;
    }

    @Override
    public int save(Transaction transaction) {
        try (var connection = databaseUtils.getConnection();
             var stmt = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            if (transaction.getRawMessageId() == null) {
                stmt.setNull(1, java.sql.Types.INTEGER);
            } else {
                stmt.setInt(1, transaction.getRawMessageId());
            }
            stmt.setString(2, transaction.getTransactionRef());
            if (transaction.getAmount() == null) {
                stmt.setNull(3, java.sql.Types.NUMERIC);
            } else {
                stmt.setBigDecimal(3, transaction.getAmount());
            }
            stmt.setString(4, transaction.getCurrency());
            stmt.setString(5, transaction.getStatus());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    transaction.setId(id);
                    return id;
                }
            }
            throw new SQLException("Failed to insert transaction");
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save transaction", e);
        }
    }

    @Override
    public Transaction findById(int id) {
        return databaseUtils.findOne(FIND_BY_ID_SQL, this::mapRow, id);
    }

    @Override
    public List<Transaction> findAll() {
        return databaseUtils.findMany(FIND_ALL_SQL, this::mapRow);
    }

    @Override
    public List<Transaction> findByRawMessageId(int rawMessageId) {
        return databaseUtils.findMany(FIND_BY_RAW_MESSAGE_ID_SQL, this::mapRow, rawMessageId);
    }

    @Override
    public boolean update(Transaction transaction) {
        return updateCount(
                UPDATE_SQL,
                transaction.getRawMessageId(),
                transaction.getTransactionRef(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getStatus(),
                transaction.getId()
        ) > 0;
    }

    @Override
    public boolean deleteById(int id) {
        return updateCount(DELETE_SQL, id) > 0;
    }

    private int updateCount(String sql, Object... args) {
        try (var connection = databaseUtils.getConnection();
             var statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                if (args[i] == null) {
                    statement.setNull(i + 1, java.sql.Types.NULL);
                } else {
                    statement.setObject(i + 1, args[i]);
                }
            }
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to modify transaction", e);
        }
    }

    private Transaction mapRow(ResultSet rs) {
        try {
            Transaction transaction = new Transaction();
            transaction.setId(rs.getInt("id"));
            int rawMessageId = rs.getInt("raw_message_id");
            if (!rs.wasNull()) {
                transaction.setRawMessageId(rawMessageId);
            }
            transaction.setTransactionRef(rs.getString("transaction_ref"));
            transaction.setAmount(rs.getBigDecimal("amount"));
            transaction.setCurrency(rs.getString("currency"));
            transaction.setStatus(rs.getString("status"));
            Timestamp createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                transaction.setCreatedAt(createdAt.toInstant());
            }
            return transaction;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to map transaction", e);
        }
    }
}
