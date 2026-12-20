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

    private final ExecutorService executor = Executors.newFixedThreadPool(16);
    private final Executor delayedExecutor = CompletableFuture.delayedExecutor(200, TimeUnit.MILLISECONDS, executor);

    private final BankService bankService = new DefaultBankService();

    public void sendTransferRequests(int requestCounts, BigDecimal fromBalance) {
        var account1 = new Account();
        account1.setId(UUID.randomUUID());
        account1.setFirstName("Паша");
        account1.setMiddleName("Техник");
        account1.setBalance(fromBalance);

        var account2 = new Account();
        account2.setId(UUID.randomUUID());
        account2.setFirstName("Леха");
        account2.setMiddleName("Коваль");
        account2.setBalance(BigDecimal.valueOf(0));

        var amountPerTransfer = fromBalance.divide(new BigDecimal(requestCounts), RoundingMode.HALF_DOWN);
        var futures = new ArrayList<CompletableFuture<Void>>();
        IO.println("from: %s %s, %s".formatted(account1.getFirstName(), account1.getMiddleName(), account1.getBalance()));
        IO.println("to: %s %s, %s".formatted(account2.getFirstName(), account2.getMiddleName(), account2.getBalance()));
        var start = LocalTime.now();
        IO.println("Start transfer money. Amount per request: %s. Start time: %s".formatted(amountPerTransfer, start));

        for (int i = 0; i < requestCounts; i++) {
            futures.add(
                    CompletableFuture.runAsync(() -> {
                        bankService.transferMoney(account1, account2, amountPerTransfer);
                    }, delayedExecutor)
            );
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        var finish = LocalTime.now();
        var totalTransferTime = Duration.between(start, finish).toMillis();
        IO.println("Transfer completed. Finish time: %s. Total transfer time: %s ms".formatted(finish, totalTransferTime));
        IO.println("from: %s %s, %s".formatted(account1.getFirstName(), account1.getMiddleName(), account1.getBalance()));
        IO.println("to: %s %s, %s".formatted(account2.getFirstName(), account2.getMiddleName(), account2.getBalance()));
    }
}
