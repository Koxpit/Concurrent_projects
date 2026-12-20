package org.example.pingpong.v2;

import org.example.pingpong.enums.PingPongTypeEnum;

import java.util.concurrent.atomic.AtomicInteger;

public class PingPongGameState {

    private PingPongTypeEnum currentPlayer;
    private final int iterationCount;
    private final AtomicInteger iterator = new AtomicInteger(0);
    private final Object gameLock = new Object();

    public PingPongGameState(PingPongTypeEnum currentPlayer, int iterationCount) {
        this.currentPlayer = currentPlayer;
        this.iterationCount = iterationCount;
    }

    public int getIterationCount() {
        return iterationCount;
    }

    public AtomicInteger getIterator() {
        return iterator;
    }

    public PingPongTypeEnum getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(PingPongTypeEnum nextPlayer) {
        currentPlayer = nextPlayer;
    }

    public Object getGameLock() {
        return gameLock;
    }
}
