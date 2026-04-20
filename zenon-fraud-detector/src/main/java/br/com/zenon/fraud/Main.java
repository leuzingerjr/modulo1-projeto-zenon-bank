package br.com.zenon.fraud;

import java.util.List;
import java.util.Optional;

public class Main {
    void main(String[] args) {

        System.out.println("Iniciando a aplicação...");

        TransactionIngestor ti = new TransactionIngestor();
        //List<Transaction> transactions = ti.read("data\\PS_20174392719_1491204439457_log.csv");
        List<Transaction> transactionsBadData = ti.read("data\\paysim_with_bad_data.txt");

        IO.println(transactionsBadData.size());
        transactionsBadData.forEach(IO::println);
    }
}
