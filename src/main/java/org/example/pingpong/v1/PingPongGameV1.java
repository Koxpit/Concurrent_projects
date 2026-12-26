package org.example.pingpong.v1;

import org.example.pingpong.PingPongGame;
import org.example.pingpong.enums.PingPongTypeEnum;

import java.util.concurrent.atomic.AtomicInteger;

// Вариант реализации, где создается только 2 потока ну всю игру, находится в PingPongGameV2
public class PingPongGameV1 implements PingPongGame {

    private static final AtomicInteger iterator = new AtomicInteger(0);

    @Override
    public void start(int iterationCount) {
        while (iterator.incrementAndGet() <= iterationCount) {
            IO.println("Iteration: %d".formatted(iterator.get()));
            startPlay(PingPongTypeEnum.PING.getCode());
            startPlay(PingPongTypeEnum.PONG.getCode());
        }
    }

    private void startPlay(String action) {
        try {
            var playThread = new Thread(() -> IO.println("%s".formatted(action)));
            playThread.start();
            playThread.join();
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }
    }
}
