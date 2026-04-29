package br.com.zenon.fraud;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TransactionListRepositoryImp implements TransactionRepository {

    private List<Transaction> transactionList;
    public TransactionListRepositoryImp(List<Transaction> transactionList) {
        Objects.requireNonNull(transactionList);
        this.transactionList = transactionList;
    }

    @Override
    public Optional<Transaction> findByOriginName(String name) {
        long count = transactionList.stream()
                .filter(t->t.origin().name().equals(name))
                .count();
        System.out.println("Encontrados " + count + " com o nome " + name);
        return transactionList.stream()
                .filter(t->t.origin().name().equals(name))
                .findFirst();
    }

    @Override
    public boolean save(Transaction transaction) {
        return false;
    }
}
