package com.example.chessduel.duel;

import com.example.chessduel.chess.ChessAI;
import com.example.chessduel.chess.ChessBoard;
import com.example.chessduel.net.BoardUpdatePayload;
import com.example.chessduel.net.OpenChessPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DuelManager {
    private record ActiveDuel(UUID mobUuid, ChessBoard board, int skillLevel) {}

    private static final Map<UUID, ActiveDuel> ACTIVE_DUELS = new HashMap<>();

    public static void startDuel(ServerPlayerEntity player, MobEntity mob) {
        int skill = calculateMobSkill(mob);
        ChessBoard board = new ChessBoard();

        mob.setAiDisabled(true);

        ACTIVE_DUELS.put(player.getUuid(), new ActiveDuel(mob.getUuid(), board, skill));
        ServerPlayNetworking.send(player, new OpenChessPayload(
                mob.getName().getString(),
                skill,
                board.serialize()
        ));
    }

    public static int calculateMobSkill(MobEntity mob) {
        double maxHp = mob.getMaxHealth();
        double attack = mob.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
        double armor = mob.getAttributeValue(EntityAttributes.ARMOR);
        double powerScore = maxHp + attack * 6.0 + armor * 3.0;

        if (powerScore >= 180) return 5;
        if (powerScore >= 90)  return 4;
        if (powerScore >= 45)  return 3;
        if (powerScore >= 25)  return 2;
        return 1;
    }

    public static void handlePlayerMove(ServerPlayerEntity player, int from, int to) {
        ActiveDuel duel = ACTIVE_DUELS.get(player.getUuid());
        if (duel == null) return;

        ServerWorld world = player.getServerWorld();
        MobEntity mob = (world.getEntity(duel.mobUuid()) instanceof MobEntity m && m.isAlive()) ? m : null;

        if (mob == null) {
            ACTIVE_DUELS.remove(player.getUuid());
            ServerPlayNetworking.send(player, new BoardUpdatePayload(duel.board().serialize(), "Противник исчез!", true));
            return;
        }

        ChessBoard board = duel.board();
        if (!board.isWhiteTurn() || !board.makeMove(from, to)) {
            return;
        }

        if (board.getLegalMoves(false).isEmpty()) {
            finishDuel(player, mob, board, board.isKingInCheck(false) ? DuelOutcome.PLAYER_WIN : DuelOutcome.DRAW);
            return;
        }

        ChessBoard.Move aiMove = ChessAI.chooseBlackMove(board, duel.skillLevel());
        if (aiMove != null) {
            board.applyRawMove(aiMove.from(), aiMove.to());
        }

        if (board.getLegalMoves(true).isEmpty()) {
            finishDuel(player, mob, board, board.isKingInCheck(true) ? DuelOutcome.MOB_WIN : DuelOutcome.DRAW);
            return;
        }

        String status = board.isKingInCheck(true) ? "Шах вашему королю!" : "Ваш ход (белые)";
        ServerPlayNetworking.send(player, new BoardUpdatePayload(board.serialize(), status, false));
    }

    private enum DuelOutcome { PLAYER_WIN, MOB_WIN, DRAW }

    private static void finishDuel(ServerPlayerEntity player, MobEntity mob, ChessBoard board, DuelOutcome outcome) {
        ACTIVE_DUELS.remove(player.getUuid());
        mob.setAiDisabled(false);

        ServerWorld world = player.getServerWorld();

        switch (outcome) {
            case PLAYER_WIN -> {
                mob.setAttacker(player);
                mob.kill(world);
                world.playSound(null, player.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0f, 1.0f);
                ServerPlayNetworking.send(player, new BoardUpdatePayload(board.serialize(), "МАТ! Противник повержен!", true));
            }
            case MOB_WIN -> {
                player.damage(world, world.getDamageSources().mobAttack(mob), 10.0f);
                ServerPlayNetworking.send(player, new BoardUpdatePayload(board.serialize(), "ВАМ МАТ! Вы проиграли дуэль.", true));
            }
            case DRAW -> {
                ServerPlayNetworking.send(player, new BoardUpdatePayload(board.serialize(), "ПАТ! Ничья.", true));
            }
        }
    }
        }
