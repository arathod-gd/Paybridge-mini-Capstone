package org.paybridge.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public final class DatabaseUtils {
    @FunctionalInterface
    public interface ConnectionProvider {
        Connection getConnection() throws SQLException;
    }

    private final ConnectionProvider connectionProvider;

    public DatabaseUtils() {
        this(() -> DriverManager.getConnection(DatabaseConfig.URL, DatabaseConfig.USER, DatabaseConfig.PASSWORD));
    }

    public DatabaseUtils(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    public Connection getConnection() throws SQLException {
        return connectionProvider.getConnection();
    }

    public void execute(String query, Object... args) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            bindArgs(statement, args);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to execute query", e);
        }
    }

    public void execute(String query, Consumer<PreparedStatement> statementConsumer) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statementConsumer.accept(statement);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to execute query", e);
        }
    }

    public <T> T findOne(String query, Function<ResultSet, T> mapper, Object... args) {
        List<T> results = findMany(query, mapper, args);
        if (results.isEmpty()) {
            return null;
        }
        if (results.size() > 1) {
            throw new IllegalStateException("Expected one result, but found " + results.size());
        }
        return results.get(0);
    }

    public <T> List<T> findMany(String query, Function<ResultSet, T> mapper, Object... args) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            bindArgs(statement, args);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<T> results = new ArrayList<>();
                while (resultSet.next()) {
                    results.add(mapper.apply(resultSet));
                }
                return results;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to execute query", e);
        }
    }

    private void bindArgs(PreparedStatement statement, Object... args) throws SQLException {
        if (args == null) {
            return;
        }
        for (int i = 0; i < args.length; i++) {
            statement.setObject(i + 1, args[i]);
        }
    }
}
