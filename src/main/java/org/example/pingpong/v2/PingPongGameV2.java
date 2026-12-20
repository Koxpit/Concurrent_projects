package org.example.pingpong.v2;

import org.example.pingpong.PingPongGame;
import org.example.pingpong.enums.PingPongTypeEnum;

public class PingPongGameV2 implements PingPongGame {

    @Override
    public void start(int iterationCount) {
        var pingPongState = new PingPongGameState(PingPongTypeEnum.PING, iterationCount);
        var player1 = new PingPongPlayer(PingPongTypeEnum.PING, pingPongState);
        var player2 = new PingPongPlayer(PingPongTypeEnum.PONG, pingPongState);
        var pingThread = new Thread(player1);
        var pongThread = new Thread(player2);
        pingThread.start();
        pongThread.start();
    }
}
