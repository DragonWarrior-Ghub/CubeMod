package xyz.cube.cubemod.boiling;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import xyz.cube.cubemod.CubeMod;

import java.util.Optional;
import java.util.Set;

public final class BoilingRecipe {
    private final Set<Item> ingredientItems;
    private final ItemStack result;

    public BoilingRecipe(Set<Item> ingredientItems, ItemStack result) {
        this.ingredientItems = Set.copyOf(ingredientItems);
        this.result = result;
    }

    public boolean matches(ItemStack stack) {
        return ingredientItems.contains(stack.getItem());
    }

    public ItemStack craft(ItemStack stack) {
        return result.copy();
    }

    public static Optional<Item> resolveItem(String value) {
        Identifier id = Identifier.tryParse(value);
        if (id == null) {
            CubeMod.LOGGER.warn("Не удалось разобрать идентификатор предмета '{}'.", value);
            return Optional.empty();
        }
        return Registries.ITEM.getOrEmpty(id);
    }
}
