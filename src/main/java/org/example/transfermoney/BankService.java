package org.example.transfermoney;

import org.example.transfermoney.domain.Account;

import java.math.BigDecimal;

public interface BankService {

    boolean transferMoney(Account from, Account to, BigDecimal amount);
}
