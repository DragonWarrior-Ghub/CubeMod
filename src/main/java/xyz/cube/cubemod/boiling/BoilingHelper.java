package xyz.cube.cubemod.boiling;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class BoilingHelper {
    public static final TagKey<net.minecraft.block.Block> HEAT_SOURCE_TAG = TagKey.of(RegistryKeys.BLOCK, xyz.cube.cubemod.CubeMod.id("cauldron_heat_sources"));

    private BoilingHelper() {
    }

    public static boolean isHeated(ServerWorld world, BlockPos pos) {
        BlockState below = world.getBlockState(pos.down());
        return below.isIn(HEAT_SOURCE_TAG);
    }

    public static void emitBoilingParticles(ServerWorld world, BlockPos pos, int amount) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.9;
        double z = pos.getZ() + 0.5;
        for (int i = 0; i < amount; i++) {
            double offsetX = (world.random.nextDouble() - 0.5) * 0.4;
            double offsetZ = (world.random.nextDouble() - 0.5) * 0.4;
            double velocity = 0.02 + world.random.nextDouble() * 0.04;
            world.spawnParticles(ParticleTypes.BUBBLE, x + offsetX, y, z + offsetZ, 1, 0.0, velocity, 0.0, 0.0);
        }
    }
}
