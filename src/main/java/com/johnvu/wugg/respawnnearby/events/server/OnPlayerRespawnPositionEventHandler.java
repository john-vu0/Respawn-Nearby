package com.johnvu.wugg.respawnnearby.events.server;

import javax.annotation.Nonnull;

import com.johnvu.wugg.respawnnearby.RespawnNearby;
import com.johnvu.wugg.respawnnearby.network.ModNetworking;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.portal.DimensionTransition.PostDimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent;
import net.minecraft.world.level.levelgen.Heightmap;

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
                    getNearbyRespawnLocation(player),
                    new Vec3(0, 0, 0),
                    0f,
                    0f,
                    postDimensionTransition);

            event.setDimensionTransition(nearbyRespawnLocation);
        }
    }

    @Nonnull
    private static Vec3 getNearbyRespawnLocation(ServerPlayer player) {
        Vec3 playerPos = player.position();

        // Nearby horizontal offset
        int minRange = 5;
        int maxRange = 20;
        Vec3 randomHorizontalDirection = new Vec3(Math.random(), 0, Math.random())
                .normalize()
                .scale(minRange + Math.random() * (maxRange - minRange));
        double newX = playerPos.x + randomHorizontalDirection.x;
        double newZ = playerPos.z + randomHorizontalDirection.z;

        // Determine safe height
        double newY = playerPos.y();
        // If that location isn't chunk loaded yet, it has to load so the heightmap can
        // exist to query
        ChunkAccess chunk = null;
        ChunkStatus minimalNecessaryChunkStatus = ChunkStatus.FULL;
        if (minimalNecessaryChunkStatus != null) {
            chunk = player.serverLevel().getChunk(
                    SectionPos.blockToSectionCoord((int) newX),
                    SectionPos.blockToSectionCoord((int) newZ),
                    minimalNecessaryChunkStatus);
        }
        if (chunk != null) {
            newY = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) newX, (int) newZ);
        }

        return new Vec3(newX, newY + 1, newZ);
    }
}