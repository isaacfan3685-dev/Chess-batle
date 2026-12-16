package com.example.chessduel.client;

import com.example.chessduel.net.BoardUpdatePayload;
import com.example.chessduel.net.OpenChessPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class ChessDuelClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(OpenChessPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                context.client().setScreen(new ChessScreen(payload.mobName(), payload.skillLevel(), payload.boardState()));
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(BoardUpdatePayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                if (context.client().currentScreen instanceof ChessScreen screen) {
                    screen.updateBoard(payload.boardState(), payload.statusMessage(), payload.finished());
                }
            });
        });
    }
}
