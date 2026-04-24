package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.stream.Stream;


public class TransactionReport {

    private record ReportTransaction(BigDecimal amount, boolean isFraud) {
    }

    public record Statistics(long totalTransactions, long totalFrauds, BigDecimal totalAmount) {
        private final static Statistics ZERO = new Statistics(0, 0, BigDecimal.ZERO);

        private Statistics addReportTransaction(ReportTransaction rt) {
            return new Statistics(
                    totalTransactions + 1,
                    totalFrauds + (rt.isFraud ?  + 1 : 0),
                    totalAmount.add(rt.amount));
        }

        private Statistics add(Statistics s) {
            return new Statistics(
                    totalTransactions + s.totalTransactions,
                    totalFrauds + s.totalFrauds,
                    totalAmount.add(s.totalAmount));
        }
    }

    public Statistics generateReport(String fileName) {
        Path path = Paths.get(fileName);

        try (Stream<String> lines = Files.lines(path)) {
            return lines
                    .skip(1)
                    .map(this::parseTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .reduce(Statistics.ZERO, Statistics::addReportTransaction, Statistics::add);

        } catch (Exception ex) {
            throw new RuntimeException("Erro ao ler o arquivo " + fileName + ex.getMessage());
        }


    }

    private Optional<ReportTransaction> parseTransaction(String line) {

        try {
            String[] tokens = line.split(",");

            if (tokens[2].trim().isEmpty())
                throw new IllegalArgumentException("O valor de amount não pode ser nulo ou vazio");
            BigDecimal amount = new BigDecimal(tokens[2]);

            boolean isFraud = "1".equals(tokens[9]);

            return Optional.of(new ReportTransaction(amount, isFraud));
        } catch (Exception ex) {
            System.out.println("Erro ao fazer parse linha " + line + " | " + ex);
            return Optional.empty();
        }
    }
}
