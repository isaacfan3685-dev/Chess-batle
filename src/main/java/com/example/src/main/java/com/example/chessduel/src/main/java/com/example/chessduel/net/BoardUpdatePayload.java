package com.example.chessduel.net;

import com.example.chessduel.ChessDuelMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record BoardUpdatePayload(String boardState, String statusMessage, boolean finished) implements CustomPayload {
    public static final Id<BoardUpdatePayload> ID = new Id<>(Identifier.of(ChessDuelMod.MOD_ID, "board_update"));
    public static final PacketCodec<RegistryByteBuf, BoardUpdatePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, BoardUpdatePayload::boardState,
            PacketCodecs.STRING, BoardUpdatePayload::statusMessage,
            PacketCodecs.BOOLEAN, BoardUpdatePayload::finished,
            BoardUpdatePayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
