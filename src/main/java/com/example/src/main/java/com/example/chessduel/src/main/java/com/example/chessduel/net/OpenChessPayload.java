package com.example.chessduel.net;

import com.example.chessduel.ChessDuelMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenChessPayload(String mobName, int skillLevel, String boardState) implements CustomPayload {
    public static final Id<OpenChessPayload> ID = new Id<>(Identifier.of(ChessDuelMod.MOD_ID, "open_chess"));
    public static final PacketCodec<RegistryByteBuf, OpenChessPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, OpenChessPayload::mobName,
            PacketCodecs.VAR_INT, OpenChessPayload::skillLevel,
            PacketCodecs.STRING, OpenChessPayload::boardState,
            OpenChessPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
