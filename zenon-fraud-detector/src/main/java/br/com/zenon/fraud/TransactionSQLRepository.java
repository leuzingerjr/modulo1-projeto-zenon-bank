package br.com.zenon.fraud;

import java.util.List;
import java.util.Optional;

public class TransactionSQLRepository implements TransactionRepository {

    private static TransactionDAO transactionDAO;

    public TransactionSQLRepository() {
        transactionDAO = new TransactionDAO();
    }

    @Override
    public Optional<Transaction> findByOriginName(String name) {
        return transactionDAO.getTransactionByName(name);
    }

    @Override
    public boolean save(Transaction transaction) {
        return transactionDAO.save(transaction);
    }

    public void saveAll(List<Transaction> transactions) {
        transactionDAO.saveAll(transactions);
    }
}
