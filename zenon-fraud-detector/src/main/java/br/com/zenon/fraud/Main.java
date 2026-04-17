package br.com.zenon.fraud;

import java.io.IOException;
import java.math.BigDecimal;

public class Main {
    void main(String[] args) throws IOException {

        System.out.println("Iniciando a aplicação...");

        TransactionCustomer origin = new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36"));
        TransactionCustomer recipient = new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0"));
        Transaction transaction1 = new Transaction(1, Transaction.TransactionType.PAYMENT,new BigDecimal("9839.64") , origin, recipient, false, false);

        origin = new TransactionCustomer("C840083671", new BigDecimal("181.0"), new BigDecimal("0.0"));
        recipient = new TransactionCustomer("C38997010", new BigDecimal("21182.0"), new BigDecimal("0.0"));
        Transaction transaction2 = new Transaction(1, Transaction.TransactionType.CASH_OUT,new BigDecimal("181.00") , origin, recipient, true, false);

        System.out.println(transaction1);
        System.out.println(transaction2);
    }
}
