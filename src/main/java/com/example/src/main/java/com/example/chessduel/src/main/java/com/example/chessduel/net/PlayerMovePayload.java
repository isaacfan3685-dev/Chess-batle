package com.example.chessduel.net;

import com.example.chessduel.ChessDuelMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PlayerMovePayload(int fromSquare, int toSquare) implements CustomPayload {
    public static final Id<PlayerMovePayload> ID = new Id<>(Identifier.of(ChessDuelMod.MOD_ID, "player_move"));
    public static final PacketCodec<RegistryByteBuf, PlayerMovePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, PlayerMovePayload::fromSquare,
            PacketCodecs.VAR_INT, PlayerMovePayload::toSquare,
            PlayerMovePayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
