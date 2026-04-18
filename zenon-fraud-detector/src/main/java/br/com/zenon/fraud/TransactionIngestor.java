package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class TransactionIngestor {

    private final String fileName;

    private List<Transaction> transactions = null;

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public TransactionIngestor(String fileName) {
        this.fileName = fileName;
        String line = "";
        Path path = Paths.get(fileName);
        transactions = new ArrayList<Transaction>();

        try {
            List<String> lines = Files.readAllLines(path);
            transactions = lines.stream()
                    .skip(1)
                    .limit(1000)
                    .map(this::parseTransaction)
                    .toList();
        } catch (Exception ex) {
            throw new RuntimeException("Erro ao ler o arquivo " + fileName + ex.getMessage());
        }
    }

    private Transaction parseTransaction(String line) {
        String[] tokens = line.split(",");
        int step =  Integer.parseInt(tokens[0]);
        Transaction.TransactionType type = Transaction.TransactionType.valueOf(tokens[1]);
        BigDecimal amount = new BigDecimal(tokens[2]);
        String nameOrig = tokens[3];
        BigDecimal oldBalanceOrig = new BigDecimal(tokens[4]);
        BigDecimal newBalanceOrig = new BigDecimal(tokens[5]);
        TransactionCustomer orig = new TransactionCustomer(nameOrig, oldBalanceOrig, newBalanceOrig);
        String nameDest = tokens[6];
        BigDecimal oldBalanceDest = new BigDecimal(tokens[7]);
        BigDecimal newBalanceDest = new BigDecimal(tokens[8]);
        TransactionCustomer dest = new TransactionCustomer(nameDest, oldBalanceDest, newBalanceDest);
        boolean isFraud = "1".equals(tokens[9]);
        boolean isFlaggedFraud =  "1".equals(tokens[10]);
        return new Transaction(step, type, amount, orig, dest, isFraud, isFlaggedFraud);

    }
}
