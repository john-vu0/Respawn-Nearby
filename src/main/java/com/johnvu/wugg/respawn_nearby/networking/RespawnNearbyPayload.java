package com.johnvu.wugg.respawn_nearby.networking;

import java.util.Objects;

import com.johnvu.wugg.respawn_nearby.RespawnNearby;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record RespawnNearbyPayload() implements CustomPacketPayload {

    public static final Type<RespawnNearbyPayload> TYPE = new Type<>(
            Objects.requireNonNull(ResourceLocation.fromNamespaceAndPath(
                    RespawnNearby.MODID,
                    "respawn_nearby")));

    public static final StreamCodec<RegistryFriendlyByteBuf, RespawnNearbyPayload> STREAM_CODEC = StreamCodec
            .unit(new RespawnNearbyPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}