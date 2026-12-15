package com.example.chessduel;

import com.example.chessduel.duel.DuelManager;
import com.example.chessduel.net.BoardUpdatePayload;
import com.example.chessduel.net.OpenChessPayload;
import com.example.chessduel.net.PlayerMovePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

public class ChessDuelMod implements ModInitializer {
    public static final String MOD_ID = "chessduel";

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(OpenChessPayload.ID, OpenChessPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(BoardUpdatePayload.ID, BoardUpdatePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(PlayerMovePayload.ID, PlayerMovePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(PlayerMovePayload.ID, (payload, context) -> {
            context.server().execute(() -> {
                DuelManager.handlePlayerMove(context.player(), payload.fromSquare(), payload.toSquare());
            });
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient() || hand != Hand.MAIN_HAND) {
                return ActionResult.PASS;
            }
            if (player instanceof ServerPlayerEntity serverPlayer && entity instanceof MobEntity mob && mob.isAlive()) {
                DuelManager.startDuel(serverPlayer, mob);
                return ActionResult.FAIL;
            }
            return ActionResult.PASS;
        });
    }
}
