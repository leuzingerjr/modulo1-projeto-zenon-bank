package br.com.zenon.fraud;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TransactionMapRepositoryImpl implements TransactionRepository {

    private final Map<String, Transaction> transactionsByOriginName;

    public TransactionMapRepositoryImpl(List<Transaction> transactions) {
        transactionsByOriginName = transactions.stream()
                .collect(Collectors.toMap(t -> t.origin().name(), Function.identity()));
    }

    @Override

    public Optional<Transaction> findByOriginName(String name) {
        return Optional.ofNullable(transactionsByOriginName.get(name));
    }

    @Override
    public boolean save(Transaction transaction) {
        return false;
    }
}
