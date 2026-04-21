package br.com.zenon.fraud;

import java.util.List;

public class Main {
    void main(String[] args) {

        System.out.println("Iniciando a aplicação...");

        TransactionIngestor ti = new TransactionIngestor();
        List<Transaction> transactions = ti.read("data\\PS_20174392719_1491204439457_log.csv");
        //List<Transaction> transactions = ti.read("data\\paysim_with_bad_data.txt");

        IO.println(transactions.size());

        FraudAnalyzer fa = new FraudAnalyzer();
        fa.printFraudsCount(transactions);
        fa.printTop3FraudsAmounts(transactions);
        fa.printSuspiciousCustomers(transactions);
        fa.printTotalLoss(transactions);
        fa.printFraudsByType(transactions);

        //transactions.forEach(IO::println);
    }
}
