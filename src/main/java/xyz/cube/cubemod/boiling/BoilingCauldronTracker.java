package xyz.cube.cubemod.boiling;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class BoilingCauldronTracker {
    private static final Map<ServerWorld, LongSet> ACTIVE = new ConcurrentHashMap<>();

    private BoilingCauldronTracker() {
    }

    public static void init() {
        ServerWorldEvents.LOAD.register((server, world) -> ACTIVE.put(world, new LongOpenHashSet()));
        ServerWorldEvents.UNLOAD.register((server, world) -> ACTIVE.remove(world));

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            LongSet positions = ACTIVE.get(world);
            if (positions == null || positions.isEmpty()) {
                return;
            }

            LongIterator iterator = positions.iterator();
            LongSet invalid = new LongOpenHashSet();

            while (iterator.hasNext()) {
                long rawPos = iterator.nextLong();
                BlockPos blockPos = BlockPos.fromLong(rawPos);
                BlockState state = world.getBlockState(blockPos);
                if (!state.isOf(Blocks.WATER_CAULDRON) || !BoilingHelper.isHeated(world, blockPos)) {
                    invalid.add(rawPos);
                    continue;
                }

                if (world.random.nextFloat() < 0.4f) {
                    BoilingHelper.emitBoilingParticles(world, blockPos, 2 + world.random.nextInt(3));
                }
            }

            if (!invalid.isEmpty()) {
                invalid.forEach((long value) -> {
                    positions.remove(value);
                    return true;
                });
            }
        });
    }

    public static void handleStateChange(ServerWorld world, BlockPos pos, BlockState state) {
        LongSet positions = ACTIVE.computeIfAbsent(world, w -> new LongOpenHashSet());
        if (state.isOf(Blocks.WATER_CAULDRON) && BoilingHelper.isHeated(world, pos)) {
            positions.add(pos.asLong());
        } else {
            positions.remove(pos.asLong());
        }
    }
}
