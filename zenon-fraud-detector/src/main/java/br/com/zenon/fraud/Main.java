package br.com.zenon.fraud;

import java.util.List;

public class Main {
    void main(String[] args) {

        System.out.println("Iniciando a aplicação...");

        TransactionIngestor ti = new TransactionIngestor("data\\PS_20174392719_1491204439457_log.csv");

        List<Transaction> transactions =  ti.getTransactions();
        transactions.stream().limit(10).forEach(System.out::println);
    }
}
