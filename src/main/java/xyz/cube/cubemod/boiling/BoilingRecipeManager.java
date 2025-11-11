package xyz.cube.cubemod.boiling;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import xyz.cube.cubemod.CubeMod;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

public final class BoilingRecipeManager implements SimpleSynchronousResourceReloadListener {
    private static final List<BoilingRecipe> RECIPES = new CopyOnWriteArrayList<>();
    private static final Identifier RELOAD_ID = CubeMod.id("cauldron_boiling_recipes");

    private BoilingRecipeManager() {
    }

    public static void registerReloadListener() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new BoilingRecipeManager());
    }

    public static Optional<BoilingRecipe> match(ItemStack stack) {
        for (BoilingRecipe recipe : RECIPES) {
            if (recipe.matches(stack)) {
                return Optional.of(recipe);
            }
        }
        return Optional.empty();
    }

    @Override
    public Identifier getFabricId() {
        return RELOAD_ID;
    }

    @Override
    public void reload(ResourceManager manager) {
        List<BoilingRecipe> loaded = new ArrayList<>();
        Map<Identifier, Resource> resources = manager.findResources("cauldron_boiling", id -> id.getPath().endsWith(".json"));
        resources.forEach((id, resource) -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                JsonObject json = JsonHelper.deserialize(reader);
                JsonElement ingredientJson = json.get("ingredient");
                if (ingredientJson == null) {
                    throw new IllegalStateException("Missing ingredient in cauldron boiling recipe " + id);
                }
                Set<Item> ingredients = parseIngredient(ingredientJson);
                if (ingredients.isEmpty()) {
                    throw new IllegalStateException("No valid items listed in cauldron boiling recipe " + id);
                }
                JsonObject resultObject = JsonHelper.getObject(json, "result");
                ItemStack output = ShapedRecipe.outputFromJson(resultObject, false);
                loaded.add(new BoilingRecipe(ingredients, output));
            } catch (Exception e) {
                CubeMod.LOGGER.error("Failed to load cauldron boiling recipe {}", id, e);
            }
        });
        RECIPES.clear();
        RECIPES.addAll(loaded);
        CubeMod.LOGGER.info("Loaded {} cauldron boiling recipes", RECIPES.size());
    }

    private static Set<Item> parseIngredient(JsonElement element) {
        Set<Item> items = new HashSet<>();
        if (element.isJsonPrimitive()) {
            BoilingRecipe.resolveItem(element.getAsString()).ifPresent(items::add);
        } else if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("item")) {
                BoilingRecipe.resolveItem(object.get("item").getAsString()).ifPresent(items::add);
            }
            if (object.has("items")) {
                JsonHelper.getArray(object, "items").forEach(entry ->
                        BoilingRecipe.resolveItem(entry.getAsString()).ifPresent(items::add));
            }
        } else if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(entry ->
                    BoilingRecipe.resolveItem(entry.getAsString()).ifPresent(items::add));
        }
        return items;
    }
}
