package br.com.zenon.fraud;

import java.sql.*;
import java.util.List;
import java.util.Optional;

public class TransactionDAO {
    private final Connection connection;
    public static final int JDBC_BATCH_SIZE = 2_000;
    public static long threadCount = 0;

    public TransactionDAO() {
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/zenon?rewriteBatchedStatements=true", "root", "senha123");
        } catch (SQLException e) {
            throw new RuntimeException("Error to connect to database: " + e);
        }
    }

    public Optional<Transaction> getTransactionByName(String name) {
        String query = """
                SELECT step, type, amount, name_orig, old_balance_orig, new_balance_orig, name_dest, old_balance_dest,
                new_balance_dest, is_fraud, is_flagged_fraud  
                FROM transactions 
                WHERE name_orig = ?
                ORDER BY step
                LIMIT 1
                """;

        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToTransaction(rs));
            } else {
                System.out.println("Nenhuma transaction encontrada!");
                return Optional.empty();
            }
        } catch (SQLException e) {
            System.out.println("getTransactionByName exception: " + e);
            return Optional.empty();
        }

    }

    private static Transaction mapResultSetToTransaction(ResultSet rs) {
        try {
            return new Transaction(
                    rs.getInt("step"),
                    Transaction.TransactionType.valueOf(rs.getString("type")),
                    rs.getBigDecimal("amount"),
                    new TransactionCustomer(rs.getString("name_orig"),
                            rs.getBigDecimal("old_balance_orig"),
                            rs.getBigDecimal("new_balance_orig")),
                    new TransactionCustomer(rs.getString("name_dest"),
                            rs.getBigDecimal("old_balance_dest"),
                            rs.getBigDecimal("new_balance_dest")),
                    rs.getBoolean("is_fraud"),
                    rs.getBoolean("is_flagged_fraud")
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean save(Transaction t) {
        String query = "INSERT INTO transactions (step, type, amount, name_orig, old_balance_orig, new_balance_orig, name_dest, old_balance_dest," +
                "new_balance_dest, is_fraud, is_flagged_fraud) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(query)) {

            prepareStatement(t, ps);
            return ps.execute();


        } catch (SQLException e) {
            System.out.println("transaction: " + t + " - save exception: " + e.getMessage());
            return false;
        }
    }

    public void saveAll(List<Transaction> transactions) {
        threadCount++;
        long startTime = 0;
        long estimatedTime;
        String query = "INSERT INTO transactions (step, type, amount, name_orig, old_balance_orig, new_balance_orig, name_dest, old_balance_dest," +
                "new_balance_dest, is_fraud, is_flagged_fraud) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        long id = Thread.currentThread().getId();
        try{
            connection.setAutoCommit(false);
                int count = 0;
                try (PreparedStatement ps = connection.prepareStatement(query)) {
                    for(Transaction t : transactions) {
                        startTime = System.nanoTime();
                        prepareStatement(t, ps);
                        ps.addBatch();
                        count++;
                        if(count % JDBC_BATCH_SIZE == 0) {
                            //System.out.println("Running " + count + "º batch...");
                            ps.executeBatch();
                            connection.commit();
                            estimatedTime = System.nanoTime() - startTime;
                            System.out.println("Thread id: " + id + " - " + count + "º insertion duration: " + estimatedTime/1_000_000.0);
                        }
                    }

                    ps.executeBatch();
                    connection.commit();
                    estimatedTime = System.nanoTime() - startTime;

                    System.out.println("Running final batch - Thread count: " + threadCount + " - Thread_id: " + id
                    + " - duration: " + estimatedTime/1_000_000.0) ;

                } catch (SQLException e) {
                    connection.rollback();
                    System.out.println("saveAll exception: " + e.getMessage());
                }

        }
        catch (Exception e) {
            System.out.println("Failed to turn off autocommit: " + e);
        }
    }

    private static void prepareStatement(Transaction t, PreparedStatement ps) throws SQLException {
        ps.setInt(1, t.step());
        ps.setString(2, t.type().name());
        ps.setBigDecimal(3, t.amount());
        ps.setString(4, t.origin().name());
        ps.setBigDecimal(5, t.origin().oldBalance());
        ps.setBigDecimal(6, t.origin().newBalance());
        ps.setString(7, t.recipient().name());

        ps.setBigDecimal(8, t.recipient().oldBalance());
        ps.setBigDecimal(9, t.recipient().newBalance());
        ps.setBoolean(10, t.isFraud());
        ps.setBoolean(11, t.isFlaggedFraud());
    }
}
