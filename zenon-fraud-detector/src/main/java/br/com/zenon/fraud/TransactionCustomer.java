package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.Objects;

public record TransactionCustomer(String name, BigDecimal oldBalance, BigDecimal newBalance) {

    public TransactionCustomer{
        Objects.requireNonNull(name, "O valor de name deve ser positivo");
        Objects.requireNonNull(oldBalance, "O valor de oldBalance deve ser positivo");
        Objects.requireNonNull(newBalance, "O valor de newBalance deve ser positivo");

        if(name.trim().isEmpty()) throw new IllegalArgumentException("O nome não pode estar vazio" + name);
        if(oldBalance.signum() < 0) throw new IllegalArgumentException("O valor de oldBalance deve ser maior ou igual a zero: " + oldBalance);
        if(newBalance.signum() < 0) throw new IllegalArgumentException("O valor de newBalance deve ser maior ou igual a zero: " + newBalance);
    }
}
