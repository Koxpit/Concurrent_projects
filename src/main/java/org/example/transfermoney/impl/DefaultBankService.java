package org.example.transfermoney.impl;

import org.example.transfermoney.BankService;
import org.example.transfermoney.domain.Account;

import java.math.BigDecimal;
import java.util.concurrent.locks.StampedLock;

public class DefaultBankService implements BankService {

    private final StampedLock stampedLock = new StampedLock();

    @Override
    public boolean transferMoney(Account from, Account to, BigDecimal amount) {
        synchronized (from) {
            synchronized (to) {
                if (from.getBalance().compareTo(amount) < 0) {
                    return false;
                }
                from.setBalance(from.getBalance().subtract(amount));
                to.setBalance(to.getBalance().add(amount));
            }
        }
        return true;
    }
}
