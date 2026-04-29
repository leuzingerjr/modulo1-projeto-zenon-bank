package br.com.zenon.fraud;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class DBMain {
    static void main() {
        TransactionIngestor ti = new TransactionIngestor();
        TransactionSQLRepository transactionSQLRepository = new TransactionSQLRepository();

        List<Transaction> transactionList = ti.read("data\\PS_20174392719_1491204439457_log.csv");
        long startTime = System.nanoTime();
        transactionList
                .forEach(transactionSQLRepository::save);
        long estimatedTime = System.nanoTime() - startTime;
        System.out.println("Duration (ms): " + estimatedTime/1_000_000.0);
        System.out.println("Transactions saved successfully");
        Scanner scanner = new Scanner(System.in);
        System.out.println("Type <ENTER> to continue...");
        String q = scanner.nextLine();
        startTime  = System.nanoTime();
        Optional<Transaction> t1 = transactionSQLRepository.findByOriginName("C1231006815");
        estimatedTime = System.nanoTime() - startTime;
        System.out.println("Query 1 duration (ms): " + estimatedTime/1_000_000.0);
        if (t1.isPresent()) {
            System.out.println("Transaction found: " + t1.get());
        } else{
            System.out.println("Transaction not found");
        }
        System.out.println("Type <ENTER> to continue...");
        q = scanner.nextLine();
        startTime  = System.nanoTime();
        t1 = transactionSQLRepository.findByOriginName("C12345");
        estimatedTime = System.nanoTime() - startTime;
        System.out.println("Query 2 duration (ms): " + estimatedTime/1_000_000.0);
        if (t1.isPresent()) {
            System.out.println("Transaction found: " + t1.get());
        } else{
            System.out.println("Transaction not found");
        }

    }
}
