package xyz.cube.cubemod;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.slf4j.Logger;
import xyz.cube.cubemod.boiling.BoilingCauldronTracker;
import xyz.cube.cubemod.boiling.BoilingHelper;
import xyz.cube.cubemod.boiling.BoilingRecipe;
import xyz.cube.cubemod.boiling.BoilingRecipeManager;

import java.util.Optional;

public class CubeMod implements ModInitializer {
    public static final String MOD_ID = "cubemod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        BoilingRecipeManager.registerReloadListener();
        BoilingCauldronTracker.init();

        UseBlockCallback.EVENT.register(this::onUseBlock);

        ServerBlockEvents.AFTER_PLACE.register((world, pos, state, entity) ->
                BoilingCauldronTracker.handleStateChange(world, pos, state));
        ServerBlockEvents.STATE_REPLACED.register((world, pos, oldState, newState) ->
                BoilingCauldronTracker.handleStateChange(world, pos, newState));
        ServerBlockEvents.AFTER_BROKEN.register((world, player, pos, state, blockEntity) ->
                BoilingCauldronTracker.handleStateChange(world, pos, Blocks.AIR.getDefaultState()));
    }

    private ActionResult onUseBlock(PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {
        if (world.isClient()) {
            return ActionResult.PASS;
        }

        BlockPos pos = hitResult.getBlockPos();
        BlockState state = world.getBlockState(pos);
        if (!state.isOf(Blocks.WATER_CAULDRON)) {
            return ActionResult.PASS;
        }

        ServerWorld serverWorld = (ServerWorld) world;
        if (!BoilingHelper.isHeated(serverWorld, pos)) {
            return ActionResult.PASS;
        }

        ItemStack stack = player.getStackInHand(hand);
        if (stack.isEmpty()) {
            BoilingHelper.emitBoilingParticles(serverWorld, pos, 3);
            return ActionResult.PASS;
        }

        Optional<BoilingRecipe> recipe = BoilingRecipeManager.match(stack);
        if (recipe.isEmpty()) {
            BoilingHelper.emitBoilingParticles(serverWorld, pos, 2);
            return ActionResult.PASS;
        }

        ItemStack result = recipe.get().craft(stack);

        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }

        if (!player.getInventory().insertStack(result.copy())) {
            ItemEntity entity = new ItemEntity(serverWorld, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, result.copy());
            entity.setVelocity(0, 0.1, 0);
            serverWorld.spawnEntity(entity);
        }

        serverWorld.playSound(null, pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 0.8f, 1.2f);
        BoilingHelper.emitBoilingParticles(serverWorld, pos, 6);
        return ActionResult.SUCCESS;
    }
}
