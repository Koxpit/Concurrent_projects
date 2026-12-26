package org.example.transfermoney.client;

import org.example.transfermoney.BankService;
import org.example.transfermoney.domain.Account;
import org.example.transfermoney.impl.DefaultBankService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.*;

public class BankServiceClient {

    private static final int THREAD_POOL_SIZE = 16;
    private static final int DELAY_MS = 200;
    private final BankService bankService = new DefaultBankService();

    public void sendTransferRequests(int requestCounts, BigDecimal fromBalance) {
        var executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        var delayedExecutor = CompletableFuture.delayedExecutor(DELAY_MS, TimeUnit.MILLISECONDS, executor);

        var account1 = new Account(UUID.randomUUID(), fromBalance);
        account1.setFirstName("Паша");
        account1.setMiddleName("Техник");

        var account2 = new Account(UUID.randomUUID(), BigDecimal.ZERO);
        account2.setFirstName("Леха");
        account2.setMiddleName("Коваль");

        printAccountBalances(account1, account2);
        var amountPerTransfer = fromBalance.divide(new BigDecimal(requestCounts), RoundingMode.HALF_DOWN);
        var start = LocalTime.now();
        IO.println("Start transfer money. Amount per request: %s. Start time: %s".formatted(amountPerTransfer, start));

        try {
            var futures = new ArrayList<CompletableFuture<Void>>();
            for (int i = 0; i < requestCounts; i++) {
                futures.add(
                        CompletableFuture.runAsync(() -> {
                            bankService.transferMoney(account1, account2, amountPerTransfer);
                        }, delayedExecutor)
                );
            }
            for (int i = 0; i < requestCounts; i++) {
                futures.add(
                        CompletableFuture.runAsync(() -> {
                            bankService.transferMoney(account2, account1, amountPerTransfer);
                        }, delayedExecutor)
                );
            }
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        } finally {
            executor.shutdown();
        }

        var finish = LocalTime.now();
        IO.println(
                "Transfer completed. Finish time: %s. Total transfer time: %s ms".formatted(
                        finish, Duration.between(start, finish).toMillis())
        );
        printAccountBalances(account1, account2);
    }

    private void printAccountBalances(Account account1, Account account2) {
        IO.println("from: %s %s, %s".formatted(account1.getFirstName(), account1.getMiddleName(), account1.getBalance()));
        IO.println("to: %s %s, %s".formatted(account2.getFirstName(), account2.getMiddleName(), account2.getBalance()));
    }
}
