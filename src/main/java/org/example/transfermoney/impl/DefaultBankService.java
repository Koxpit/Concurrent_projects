package org.example.transfermoney.impl;

import org.example.transfermoney.BankService;
import org.example.transfermoney.domain.Account;

import java.math.BigDecimal;

public class DefaultBankService implements BankService {

    @Override
    public boolean transferMoney(Account from, Account to, BigDecimal amount) {
        var firstLock = from;
        var secondLock = to;
        if (from.getId().compareTo(to.getId()) > 0) {
            firstLock = to;
            secondLock = from;
        }
        synchronized (firstLock) {
            synchronized (secondLock) {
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
