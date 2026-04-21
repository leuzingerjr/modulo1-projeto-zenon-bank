package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionIngestor {

    public List<Transaction> read(String fileName) {

        String line = "";
        Path path = Paths.get(fileName);

        try {
            List<String> lines = Files.readAllLines(path);
            return lines.stream()
                    .skip(1)
                    .limit(100000)
                    .map(this::parseTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();
        } catch (Exception ex) {
            throw new RuntimeException("Erro ao ler o arquivo " + fileName + ex.getMessage());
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
