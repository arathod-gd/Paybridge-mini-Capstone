package org.paybridge.repository;

import org.paybridge.db.DatabaseUtils;
import org.paybridge.model.RawMessage;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

public class RawMessageRepositoryImpl implements RawMessageRepository {
    private static final String INSERT_SQL = "INSERT INTO raw_messages (raw_data, format) VALUES (?, ?)";
    private static final String FIND_BY_ID_SQL = """
            SELECT id, raw_data, format, received_at
            FROM raw_messages
            WHERE id = ?
            """;
    private static final String FIND_ALL_SQL = """
            SELECT id, raw_data, format, received_at
            FROM raw_messages
            ORDER BY id
            """;
    private static final String UPDATE_SQL = """
            UPDATE raw_messages
            SET raw_data = ?, format = ?
            WHERE id = ?
            """;
    private static final String DELETE_SQL = "DELETE FROM raw_messages WHERE id = ?";
    private final DatabaseUtils databaseUtils;

    public RawMessageRepositoryImpl() {
        this(new DatabaseUtils());
    }

    public RawMessageRepositoryImpl(DatabaseUtils databaseUtils) {
        this.databaseUtils = databaseUtils;
    }

    @Override
    public int save(RawMessage message) {
        try (var connection = databaseUtils.getConnection();
             var stmt = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, message.getRawData());
            stmt.setString(2, message.getFormat());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    message.setId(id);
                    return id;
                }
            }
            throw new SQLException("Failed to insert raw message");
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save raw message", e);
        }
    }

    @Override
    public RawMessage findById(int id) {
        return databaseUtils.findOne(FIND_BY_ID_SQL, this::mapRow, id);
    }

    @Override
    public List<RawMessage> findAll() {
        return databaseUtils.findMany(FIND_ALL_SQL, this::mapRow);
    }

    @Override
    public boolean update(RawMessage message) {
        return updateCount(UPDATE_SQL, message.getRawData(), message.getFormat(), message.getId()) > 0;
    }

    @Override
    public boolean deleteById(int id) {
        return updateCount(DELETE_SQL, id) > 0;
    }

    private int updateCount(String sql, Object... args) {
        try (var connection = databaseUtils.getConnection();
             var statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                statement.setObject(i + 1, args[i]);
            }
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to modify raw message", e);
        }
    }

    private RawMessage mapRow(ResultSet rs) {
        try {
            RawMessage message = new RawMessage();
            message.setId(rs.getInt("id"));
            message.setRawData(rs.getString("raw_data"));
            message.setFormat(rs.getString("format"));
            Timestamp receivedAt = rs.getTimestamp("received_at");
            if (receivedAt != null) {
                message.setReceivedAt(receivedAt.toInstant());
            }
            return message;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to map raw message", e);
        }
    }
}
