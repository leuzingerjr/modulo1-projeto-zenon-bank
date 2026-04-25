package br.com.zenon.fraud;

import br.com.zenon.fraud.TransactionReport.Statistics;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Scanner;

public class ReportMain {
    static void main() {
        var transactionReport = new TransactionReport();
        Statistics statistics = transactionReport.generateReport("data\\PS_20174392719_1491204439457_log.csv");

        System.out.println("Choose the language do you preffer do disply the statistics:\n " +
                "1 - English\n " +
                "2- Portuguese\n ");
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        if (input == null || input.isEmpty()) {
            System.out.println("Invalid input. Exiting...");
            return;
        }

        Locale locale = switch (input) {
            case "1" -> Locale.of("en");
            case "2" -> Locale.of("pt", "br");
            default -> {
                System.out.println("Invalid input. Using default locale.");
                yield Locale.of("pt", "br");
            }
        };

        ResourceBundle resourceBundle = ResourceBundle.getBundle("report", locale);
        NumberFormat integerFormatter = NumberFormat.getIntegerInstance(locale);
        NumberFormat currencyFormatter = DecimalFormat.getCurrencyInstance(locale);
        currencyFormatter.setCurrency(Currency.getInstance("USD"));

        String fmtTotalTransactions = integerFormatter.format(statistics.totalTransactions());
        String fmtTotalFrauds = integerFormatter.format(statistics.totalFrauds());
        String fmtTotalAmount =  currencyFormatter.format(statistics.totalAmount());

        IO.println("""
                %s: %s
                %s: %s
                %s: %s
                """.formatted(resourceBundle.getString("statistcs.header1"), fmtTotalTransactions,
                resourceBundle.getString("statistcs.header2"), fmtTotalFrauds,
                resourceBundle.getString("statistcs.header3"), fmtTotalAmount)
        );
    }
}
