package com.example.cheatmenu;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CheatPayload(int id) implements CustomPacketPayload {
    public static final Type<CheatPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(CheatMenuMod.MODID, "cheat"));
    public static final StreamCodec<ByteBuf, CheatPayload> CODEC =
            ByteBufCodecs.VAR_INT.map(CheatPayload::new, CheatPayload::id);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
