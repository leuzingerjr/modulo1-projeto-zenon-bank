package br.com.zenon;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

    public static final int FRAUD_LIMIT = 40_000;
    public static final int BATCH_SIZE = 10_000;

    private final Semaphore dbPermits = new Semaphore(100);

    public void readAsBatch(String fileName, Consumer<List<Transaction>> batchConsumer) {
        Path path = Path.of(fileName);
        try (ExecutorService executor =Executors.newVirtualThreadPerTaskExecutor();
             Stream<String> lines = Files.lines(path).skip(1)) {
            int count = 0;
            var iterator = lines.iterator();
            List<String> lineBatch = new ArrayList<>(BATCH_SIZE);
            while (iterator.hasNext()) {
                String line = iterator.next();
                lineBatch.add(line);

                if(lineBatch.size() >= BATCH_SIZE) {
                    count++;
                    System.out.println("Processing " + count + "ª batch...");
                    List<String> currentBatch = List.copyOf(lineBatch);
                    executor.submit(() -> executeBatch(currentBatch, batchConsumer));
                    lineBatch.clear();
                }
            }
            if(!lineBatch.isEmpty()) {
                count++;
                IO.println("Executing final batch");
                List<String> currentBatch = List.copyOf(lineBatch);
                executor.submit(() -> executeBatch(currentBatch, batchConsumer));
                lineBatch.clear();
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo " + fileName + " - " + e.getMessage());
        }
    }

    private void executeBatch(List<String> lineBatch, Consumer<List<Transaction>> batchConsumer) {
        List<Transaction> transactionBatch = lineBatch
                .stream()
                .map(this::parseTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        try{
            dbPermits.acquire();
            try{
                batchConsumer.accept(transactionBatch);
            }
            finally {
                dbPermits.release();
            }
        }
        catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }

    }


    public void readAsStream(String fileName, Consumer<Transaction> consumer) {
        Path path = Path.of(fileName);
        try (Stream<String> lines = Files.lines(path)) {
            lines
                    .skip(1)
                    .limit(FRAUD_LIMIT)
                    .map(this::parseTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .forEach(consumer);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo " + fileName + " - " + e.getMessage());
        }
    }


    private Optional<Transaction> parseTransaction(String line) {

        try {
            String[] tokens = line.split(",");

            int step = Integer.parseInt(tokens[0]);

            Transaction.TransactionType type = Transaction.TransactionType.valueOf(tokens[1]);

            if (tokens[2].equals(null) | tokens[2].trim().equals(""))
                throw new IllegalArgumentException("O valor de amount não pode ser nulo ou vazio");
            BigDecimal amount = new BigDecimal(tokens[2]);
            String nameOrig = tokens[3];
            if (tokens[4].equals(null) | tokens[4].trim().equals(""))
                throw new IllegalArgumentException("O valor de oldBalanceOrig não pode ser nulo ou vazio");
            BigDecimal oldBalanceOrig = new BigDecimal(tokens[4]);

            if (tokens[5].equals(null) | tokens[5].trim().equals(""))
                throw new IllegalArgumentException("O valor de newBalanceOrig não pode ser nulo ou vazio");
            BigDecimal newBalanceOrig = new BigDecimal(tokens[5]);

            TransactionCustomer orig = new TransactionCustomer(nameOrig, oldBalanceOrig, newBalanceOrig);
            String nameDest = tokens[6];

            if (tokens[7].equals(null) | tokens[7].trim().equals(""))
                throw new IllegalArgumentException("O valor de oldBalanceDest não pode ser nulo ou vazio");
            BigDecimal oldBalanceDest = new BigDecimal(tokens[7]);

            if (tokens[8].equals(null) | tokens[8].trim().equals(""))
                throw new IllegalArgumentException("O valor de newBalanceDest não pode ser nulo ou vazio");
            BigDecimal newBalanceDest = new BigDecimal(tokens[8]);

            TransactionCustomer dest = new TransactionCustomer(nameDest, oldBalanceDest, newBalanceDest);
            boolean isFraud = "1".equals(tokens[9]);
            boolean isFlaggedFraud = "1".equals(tokens[10]);
            return Optional.of(new Transaction(step, type, amount, orig, dest, isFraud, isFlaggedFraud));
        } catch (Exception ex) {
            System.out.println("Erro ao fazer parse linha " + line + " | " + ex);
            return Optional.empty();
        }
    }
}
