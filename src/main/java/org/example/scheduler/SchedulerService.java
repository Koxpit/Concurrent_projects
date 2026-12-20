package org.example.scheduler;

import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class SchedulerService {

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private ScheduledFuture<?> scheduleResult;

    public void process() {
        scheduler.scheduleAtFixedRate(getTask(), 0, 2, TimeUnit.SECONDS);

        IO.println("Нажмите Enter для остановки...");
        var scanner = new Scanner(System.in);
        scanner.nextLine();
        scheduler.shutdown();
        IO.println("Планировщик остановлен");
    }

    public void processDynamic() {
        try (var scanner = new Scanner(System.in)) {
            IO.println("Введите интервал выполнения задачи в секунда или Enter для выхода");
            while (scanner.hasNextLine()) {
                var input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    IO.println("Планировщик остановлен.");
                    scheduler.shutdown();
                    break;
                }
                if (scheduleResult != null) {
                    scheduleResult.cancel(true);
                }
                scheduleResult = scheduler.scheduleAtFixedRate(getTask(), 0, Integer.parseInt(input), TimeUnit.SECONDS);
                IO.println("Запущен планировщик с новым таймаутом: %s секунд".formatted(input));
            }
        }
    }

    private Runnable getTask() {
        return () -> IO.println(LocalDateTime.now());
    }
}
