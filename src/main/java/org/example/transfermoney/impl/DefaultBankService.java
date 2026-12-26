package org.example.transfermoney.impl;

import org.example.transfermoney.BankService;
import org.example.transfermoney.domain.Account;

import java.math.BigDecimal;

public class DefaultBankService implements BankService {

    private static final Object tieLock = new Object();

    @Override
    public boolean transferMoney(Account from, Account to, BigDecimal amount) {
        var firstLock = from;
        var secondLock = to;
        if (from.getId().compareTo(to.getId()) > 0) {
            firstLock = to;
            secondLock = from;
        }
        if (from.getId().compareTo(to.getId()) == 0) {
            var fromHashCode = System.identityHashCode(from);
            var toHashCode = System.identityHashCode(to);
            if (fromHashCode > toHashCode) {
                firstLock = to;
                secondLock = from;
            }
            if (fromHashCode == toHashCode) {
                synchronized (tieLock) {
                    return startTransfer(from, to, amount, firstLock, secondLock);
                }
            }
        }
        return startTransfer(from, to, amount, firstLock, secondLock);
    }

    private boolean startTransfer(
            Account from, Account to, BigDecimal amount, Account firstLock, Account secondLock
    ) {
        synchronized (firstLock) {
            synchronized (secondLock) {
                if (from.getBalance().compareTo(amount) < 0) {
                    return false;
                }
                from.setBalance(from.getBalance().subtract(amount));
                to.setBalance(to.getBalance().add(amount));
                return true;
            }
        }
    }
}
