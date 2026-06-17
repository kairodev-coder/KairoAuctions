package dev.kairo.kairoauctions.database;

import java.sql.Connection;
import java.sql.SQLException;

public final class TransactionExecutor {
    private TransactionExecutor() {
    }

    public static <T> T run(Connection connection, SqlTransaction<T> transaction) throws SQLException {
        boolean previous = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            T result = transaction.execute(connection);
            connection.commit();
            return result;
        } catch (SQLException | RuntimeException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(previous);
        }
    }

    @FunctionalInterface
    public interface SqlTransaction<T> {
        T execute(Connection connection) throws SQLException;
    }
}
