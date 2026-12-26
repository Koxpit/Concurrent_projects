package org.example.scheduler;

import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class SchedulerService {

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private ScheduledFuture<?> scheduleResult;

    public void process() {
        var scheduler = Executors.newScheduledThreadPool(1);
        try {
            scheduler.scheduleAtFixedRate(getTask(), 0, 2, TimeUnit.SECONDS);

            IO.println("Нажмите Enter для остановки...");
            var scanner = new Scanner(System.in);
            scanner.nextLine();
        } finally {
            scheduler.shutdown();
            IO.println("Планировщик остановлен");
        }
    }

    public void processDynamic() {
        var scheduler = Executors.newScheduledThreadPool(1);
        ScheduledFuture<?> scheduleResult = null;
        try (var scanner = new Scanner(System.in)) {
            IO.println("Введите интервал выполнения задачи в секунда или Enter для выхода");
            while (scanner.hasNextLine()) {
                var input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    break;
                }
                if (scheduleResult != null) {
                    scheduleResult.cancel(true);
                }
                scheduleResult = scheduler.scheduleAtFixedRate(getTask(), 0, intInput, TimeUnit.SECONDS);
                IO.println("Запущен планировщик с новым таймаутом: %s секунд".formatted(input));
            }
        } finally {
            scheduler.shutdown();
            IO.println("Планировщик остановлен.");
        }
    }

    private int getIntInput(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private Runnable getTask() {
        return () -> IO.println(LocalDateTime.now());
    }
}
