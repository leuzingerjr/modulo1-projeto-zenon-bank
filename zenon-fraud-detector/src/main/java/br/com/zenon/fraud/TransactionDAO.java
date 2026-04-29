package br.com.zenon.fraud;

import java.sql.*;
import java.util.Optional;

public class TransactionDAO {
    private final Connection connection;

    public TransactionDAO() {
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/zenon", "root", "senha123");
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
        try{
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
        }
        catch(Exception e){
            throw new RuntimeException(e);
        }
    }

    public boolean save(Transaction transaction) {
        String query = "INSERT INTO transactions (step, type, amount, name_orig, old_balance_orig, new_balance_orig, name_dest, old_balance_dest," +
                "new_balance_dest, is_fraud, is_flagged_fraud) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, transaction.step());
            ps.setString(2, transaction.type().name());
            ps.setBigDecimal(3, transaction.amount());
            ps.setString(4, transaction.origin().name());
            ps.setBigDecimal(5, transaction.origin().oldBalance());
            ps.setBigDecimal(6, transaction.origin().newBalance());
            ps.setString(7, transaction.recipient().name());
            ps.setBigDecimal(8, transaction.recipient().oldBalance());
            ps.setBigDecimal(9, transaction.recipient().newBalance());
            ps.setBoolean(10, transaction.isFraud());
            ps.setBoolean(11, transaction.isFlaggedFraud());
            return ps.execute();

        } catch (SQLException e) {
            System.out.println("transaction: " + transaction + " - save exception: " + e.getMessage());
            return false;
        }
    }
}
