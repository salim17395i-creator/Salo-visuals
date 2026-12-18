package com.salo.visuals;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record KillEffectPayload(boolean enabled, int effect) implements CustomPayload {
    public static final Id<KillEffectPayload> ID = new Id<>(Identifier.of("salo", "kill_effect"));

    public static final PacketCodec<RegistryByteBuf, KillEffectPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.BOOLEAN, KillEffectPayload::enabled,
        PacketCodecs.VAR_INT, KillEffectPayload::effect,
        KillEffectPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
