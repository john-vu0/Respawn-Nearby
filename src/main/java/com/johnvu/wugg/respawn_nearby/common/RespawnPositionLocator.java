package com.johnvu.wugg.respawn_nearby.common;

import java.util.HashSet;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.johnvu.wugg.respawn_nearby.RespawnNearby;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;

public class RespawnPositionLocator {

    @Nonnull
    public static Vec3 LocateRespawnPosition(
            @Nonnull ServerLevel level,
            Vec3 playerPos,
            float minDistance,
            float maxDistance,
            float maxDepth,
            float maxHeight,
            int attempts) {

        // Finds the best place to respawn at
        HashSet<Vec3i> checkedLocations = new HashSet<>();
        Vec3 bestPosition = null;
        double minValue = Double.MAX_VALUE;
        for (int i = 0; i < attempts; ++i) {
            // Find a random position that we haven't checked already
            int newX = (int) playerPos.x();
            int newZ = (int) playerPos.z();
            do {
                Vec3 randomHorizontalDirection = new Vec3(Math.random() - 0.5f, 0, Math.random() - 0.5f)
                        .normalize()
                        .scale(minDistance + Math.random() * (maxDistance - minDistance));
                newX = (int) (playerPos.x + randomHorizontalDirection.x);
                newZ = (int) (playerPos.z + randomHorizontalDirection.z);
            } while (!checkedLocations.add(new Vec3i(newX, 0, newZ)));

            // Determine if this position is a good enough spot.
            Double y = getRandomFloorY(level, newX, (int) playerPos.y(), newZ, maxDepth, maxHeight);

            if (y == null) {
                continue;
            }
            y += 1; // Position where the player will spawn, not the floor

            double value = Math.abs(playerPos.y() - y) + (Math.random() - 0.5) * (maxHeight + maxDepth);
            if (bestPosition == null || value < minValue) {
                bestPosition = new Vec3(newX, y, newZ);
                minValue = value;

                if (value < 16) {
                    // If we found a good enough spot early
                    RespawnNearby.LOGGER.debug("" + i);
                    break;
                }
            }
            RespawnNearby.LOGGER.debug("" + i);
        }

        if (bestPosition == null)

        {
            // Random surface as fallback
            int newX = (int) playerPos.x();
            int newY = (int) playerPos.y();
            int newZ = (int) playerPos.z();
            do {
                Vec3 randomHorizontalDirection = new Vec3(Math.random() - 0.5f, 0, Math.random() - 0.5f)
                        .normalize()
                        .scale(minDistance + Math.random() * (maxDistance - minDistance));
                newX = (int) (playerPos.x + randomHorizontalDirection.x);
                newZ = (int) (playerPos.z + randomHorizontalDirection.z);
                newY = (int) getSurfaceHeightY(level, newX, (int) playerPos.y(), newZ);

            } while (!isPlayerSpawnBlockSafe(level, newX, newY, newZ));

            return new Vec3(newX + 0.5, newY + 1, newZ + 0.5);
        }

        return bestPosition;
    }

    @Nullable
    private static Double getRandomFloorY(@Nonnull ServerLevel level, int blockX, int playerY, int blockZ,
            double belowRadius, double aboveRadius) {
        ChunkAccess chunk = getChunk(level, blockX, blockZ);
        if (chunk != null) {
            double minY = playerY - belowRadius;
            double randomY = minY + Math.random() * (aboveRadius + belowRadius);

            // Goes down to find a floor
            BlockPos randomBlockPos = new BlockPos(blockX, (int) randomY, blockZ);
            BlockState block = chunk.getBlockState(randomBlockPos);
            while (!isPlayerSpawnBlockSafe(level, block, randomBlockPos) && randomBlockPos.getY() >= minY) {
                randomBlockPos = randomBlockPos.below(1);
                if (randomBlockPos == null)
                    break;
                block = chunk.getBlockState(randomBlockPos);
                level.setBlock(randomBlockPos, Blocks.GLOWSTONE.defaultBlockState(), 0);
            }
            if (randomBlockPos != null && randomBlockPos.getY() >= minY)
                return Double.valueOf(randomBlockPos.getY());
        }

        return null;
    }

    private static boolean isPlayerSpawnBlockSafe(@Nonnull ServerLevel level, int blockX, int blockY, int blockZ) {
        ChunkAccess chunk = getChunk(level, blockX, blockZ);
        BlockPos blockPos = new BlockPos(blockX, blockY, blockZ);
        if (chunk != null)
            return isPlayerSpawnBlockSafe(level, chunk.getBlockState(blockPos), blockPos);
        return false;
    }

    private static boolean isPlayerSpawnBlockSafe(@Nonnull ServerLevel level, BlockState block,
            @Nonnull BlockPos blockPos) {
        if (block.getCollisionShape(level, blockPos).isEmpty()) {
            return false;
        }

        BlockPos oneAbove = blockPos.above(1);
        if (oneAbove != null) {
            if (block.getCollisionShape(level, oneAbove).isEmpty()) {
                BlockPos twoAbove = blockPos.above(2);
                if (twoAbove != null) {
                    return block.getCollisionShape(level, twoAbove).isEmpty();
                }
            }
        }

        return true;
    }

    @Nullable
    private static ChunkAccess getChunk(ServerLevel level, int blockX, int blockZ) {
        ChunkStatus minimalNecessaryChunkStatus = ChunkStatus.FULL;
        if (minimalNecessaryChunkStatus != null) {
            return level.getChunk(
                    SectionPos.blockToSectionCoord(blockX),
                    SectionPos.blockToSectionCoord(blockZ),
                    minimalNecessaryChunkStatus);
        }
        return null;
    }

    private static double getSurfaceHeightY(ServerLevel level, int x, int y, int z) {
        ChunkAccess chunk = getChunk(level, x, z);
        if (chunk != null) {
            return chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15);
        }

        return y;
    }
}
