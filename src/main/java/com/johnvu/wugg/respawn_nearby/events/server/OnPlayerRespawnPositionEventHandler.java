package com.johnvu.wugg.respawn_nearby.events.server;

import com.johnvu.wugg.respawn_nearby.RespawnNearby;
import com.johnvu.wugg.respawn_nearby.common.RespawnPositionLocator;
import com.johnvu.wugg.respawn_nearby.networking.ModNetworking;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.portal.DimensionTransition.PostDimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent;

@EventBusSubscriber(modid = RespawnNearby.MODID)
public class OnPlayerRespawnPositionEventHandler {

    @SubscribeEvent
    public static void onPlayerRespawnPosition(PlayerRespawnPositionEvent event) {
        ServerPlayer player = (ServerPlayer) event.getEntity();
        ServerLevel serverLevel = player.serverLevel();
        if (serverLevel == null) {
            return;
        }
        PostDimensionTransition postDimensionTransition = DimensionTransition.DO_NOTHING;
        if (postDimensionTransition == null) {
            return;
        }

        if (ModNetworking.consumeNearbyRespawnRequest(player.getUUID())) {
            DimensionTransition nearbyRespawnLocation = new DimensionTransition(
                    serverLevel,
                    RespawnPositionLocator.LocateRespawnPosition(
                            serverLevel,
                            player.position(),
                            64, 96,
                            16, 32,
                            (int) ((Math.pow(32, 2) * Math.PI) / 4)),
                    new Vec3(0, 0, 0),
                    0f,
                    0f,
                    postDimensionTransition);

            event.setDimensionTransition(nearbyRespawnLocation);
        }
    }
}