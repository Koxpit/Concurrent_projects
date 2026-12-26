package org.example.pingpong.v2;

import org.example.pingpong.enums.PingPongTypeEnum;

public class PingPongGameState {

    private PingPongTypeEnum currentPlayer;
    private final int iterationCount;
    private final AtomicInteger iterator = new AtomicInteger(0);
    private final Object gameLock = new Object();
    private int iterator = 0;

    public PingPongGameState(PingPongTypeEnum currentPlayer, int iterationCount) {
        this.currentPlayer = currentPlayer;
        this.iterationCount = iterationCount;
    }

    public int getIterationCount() {
        return iterationCount;
    }

    public int getIterator() {
        return iterator;
    }

    public int incrementIteration() {
        return ++iterator;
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
