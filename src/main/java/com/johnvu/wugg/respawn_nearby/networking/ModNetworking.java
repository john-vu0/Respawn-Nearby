package com.johnvu.wugg.respawn_nearby.networking;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.johnvu.wugg.respawn_nearby.RespawnNearby;

@EventBusSubscriber(modid = RespawnNearby.MODID)
public class ModNetworking {

    private static final Set<UUID> NEARBY_RESPAWN_REQUESTS = new HashSet<>();

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        if (RespawnNearbyPayload.TYPE != null && RespawnNearbyPayload.STREAM_CODEC != null) {
            registrar.playToServer(
                    RespawnNearbyPayload.TYPE,
                    RespawnNearbyPayload.STREAM_CODEC,
                    ModNetworking::handleRespawnNearby);
        }
    }

    private static void handleRespawnNearby(
            RespawnNearbyPayload payload,
            IPayloadContext context) {

        if (context.player() instanceof ServerPlayer player) {
            NEARBY_RESPAWN_REQUESTS.add(player.getUUID());
        }
    }

    public static boolean consumeNearbyRespawnRequest(UUID playerId) {
        return NEARBY_RESPAWN_REQUESTS.remove(playerId);
    }
}