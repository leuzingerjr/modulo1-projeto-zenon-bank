package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FraudAnalyzer {
    public void printFraudsCount(List<Transaction> transactions) {
        long count = fraudStream(transactions)
                .count();
        System.out.println("Total de fraudes: " + count);
    }

    public void printTop3FraudsAmounts(List<Transaction> transactions) {
        highValueFraudStream(transactions)
                .limit(3)
                .map(Transaction::amount)
                .forEach(amount -> IO.println("- %.2f".formatted(amount)));
    }

    public void printSuspiciousCustomers(List<Transaction> transactions) {
        highValueFraudStream(transactions)
                .map(t -> t.origin().name())
                .distinct()
                .limit(5)
                .forEach(IO::println);
    }

    public void printTotalLoss(List<Transaction> transactions) {
        Optional<BigDecimal> loss = Optional.of(fraudStream(transactions)
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        System.out.println("Pejuízo total: " + loss.get());
    }

    public void printFraudsByType(List<Transaction> transactions) {
        Map<Transaction.TransactionType, Long> fraudsByType = fraudStream(transactions)
                .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));

        System.out.println("Fraudes por tipo: ");
        fraudsByType.forEach((type, count) -> IO.println("- %s: %d".formatted(type, count)));
    }

    private static Stream<Transaction> fraudStream(List<Transaction> transactions) {
        return transactions.stream()
                .filter(Transaction::isFraud);
    }

    private static Stream<Transaction> highValueFraudStream(List<Transaction> transactions) {
        return fraudStream(transactions)
                .sorted(Comparator.comparing(Transaction::amount).reversed());
    }
}
