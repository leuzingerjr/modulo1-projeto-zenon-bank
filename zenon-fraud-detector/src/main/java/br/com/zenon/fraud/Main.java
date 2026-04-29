package br.com.zenon.fraud;

import java.util.List;

public class Main {
    void main(String[] args) {

        System.out.println("Iniciando a aplicação...");

        TransactionIngestor ti = new TransactionIngestor();
        List<Transaction> transactions = ti.read("data\\PS_20174392719_1491204439457_log.csv");
        //List<Transaction> transactions = ti.read("data\\paysim_with_bad_data.txt");

        IO.println(transactions.size());

        /*
        FraudAnalyzer fa = new FraudAnalyzer();
        fa.printFraudsCount(transactions);
        fa.printTop3FraudsAmounts(transactions);
        fa.printSuspiciousCustomers(transactions);
        fa.printTotalLoss(transactions);
        fa.printFraudsByType(transactions);


         */

        TransactionListRepositoryImp listRepository = new TransactionListRepositoryImp(transactions);
        long startTime = System.nanoTime();
        String existingOriginName = "C1231006815";
        listRepository.findByOriginName(existingOriginName)
                .ifPresentOrElse(IO::println, ()-> IO.println("LISTA - Transação não encontrada para o cliente " + existingOriginName));
        long estimatedTime = System.nanoTime() - startTime;
        System.out.println("Duração da busca (ms): " + estimatedTime/1_000_000.0);

        String notFoundOriginName = "C12345";
        startTime = System.nanoTime();
        listRepository.findByOriginName(notFoundOriginName)
                .ifPresentOrElse(IO::println, ()-> IO.println("LISTA - Transação não encontrada para o cliente " + notFoundOriginName));
        estimatedTime = System.nanoTime() - startTime;
        System.out.println("Duração da busca(ms): " + estimatedTime/1_000_000.0);


        startTime = System.nanoTime();
        String lastOrigingName = "C1868032458";
        listRepository.findByOriginName(lastOrigingName)
                .ifPresentOrElse(IO::println, ()-> IO.println("LISTA - Transação não encontrada para o cliente " + lastOrigingName));
        estimatedTime = System.nanoTime() - startTime;
        System.out.println("Duração da busca(ms): " + estimatedTime/1_000_000.0);

        TransactionMapRepositoryImpl mapRepository = new TransactionMapRepositoryImpl(transactions);

        startTime = System.nanoTime();
        String existingOriginName2 = "C1231006815";
        mapRepository.findByOriginName(existingOriginName2)
                .ifPresentOrElse(IO::println, ()-> IO.println("MAP - Transação não encontrada para o cliente " + existingOriginName2));
        estimatedTime = System.nanoTime() - startTime;
        System.out.println("Duração da busca (ms): " + estimatedTime/1_000_000.0);

        String notFoundOriginName2 = "C12345";
        startTime = System.nanoTime();
        mapRepository.findByOriginName(notFoundOriginName2)
                .ifPresentOrElse(IO::println, ()-> IO.println("MAP - Transação não encontrada para o cliente " + notFoundOriginName2));
        estimatedTime = System.nanoTime() - startTime;
        System.out.println("Duração da busca(ms): " + estimatedTime/1_000_000.0);


        startTime = System.nanoTime();
        String lastOrigingName2 = "C1868032458";
        mapRepository.findByOriginName(lastOrigingName2)
                .ifPresentOrElse(IO::println, ()-> IO.println("MAP - Transação não encontrada para o cliente " + lastOrigingName2));
        estimatedTime = System.nanoTime() - startTime;
        System.out.println("Duração da busca(ms): " + estimatedTime/1_000_000.0);

    }
}
