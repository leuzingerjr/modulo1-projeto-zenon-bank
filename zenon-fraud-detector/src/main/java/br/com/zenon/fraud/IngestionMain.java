package br.com.zenon.fraud;

public class IngestionMain {
    static void main() {

        var repository = new TransactionSQLRepository();

        var transactionIngestor = new EfficientTransactionIngestor();

        System.out.println("Starting reading/saving data...");
        long startTime = System.nanoTime();
        transactionIngestor.readAsBatch("data\\PS_20174392719_1491204439457_log.csv", repository::saveAll);

        long estimatedTime = System.nanoTime() - startTime;
        System.out.println("Duration (ms): " + estimatedTime/1_000_000.0);

    }
}
