package org.example.pingpong.v2;


import org.example.pingpong.enums.PingPongTypeEnum;

import static org.example.pingpong.enums.PingPongTypeEnum.PING;
import static org.example.pingpong.enums.PingPongTypeEnum.PONG;

public class PingPongPlayer implements Runnable {

    private final PingPongGameState gameState;
    private final PingPongTypeEnum playerType;

    public PingPongPlayer(PingPongTypeEnum playerType, PingPongGameState gameState) {
        this.playerType = playerType;
        this.gameState = gameState;
    }

    @Override
    public void run() {
        try {
            synchronized (gameState.getGameLock()) {
                while (gameState.getIterator().get() < gameState.getIterationCount()) {
                    if (playerType == PING && gameState.getCurrentPlayer() == PING) {
                        IO.println(PING.getCode());
                        sendNext(PONG);
                    }
                    if (playerType == PONG && gameState.getCurrentPlayer() == PONG) {
                        IO.println(PONG.getCode());
                        sendNext(PING);
                        if (gameState.getIterator().incrementAndGet() >= gameState.getIterationCount()) {
                            break;
                        }
                    }
                    gameState.getGameLock().wait();
                }
            }
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }
    }

    private void sendNext(PingPongTypeEnum nextPlayer) {
        gameState.setCurrentPlayer(nextPlayer);
        gameState.getGameLock().notifyAll();
    }
}
