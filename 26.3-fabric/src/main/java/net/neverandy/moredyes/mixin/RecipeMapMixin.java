package net.neverandy.moredyes.mixin;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.google.gson.JsonElement;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeMap;

import net.neverandy.moredyes.registry.DataMaps;

/**
 * Recipe priorities, which NeoForge reads from {@code data/neoforge/recipe_priorities.json} and Fabric has no
 * equivalent of. Dyed planks are in {@code #minecraft:planks}, so the vanilla chest, crafting table, sign, bookshelf,
 * piston and fence recipes also take them; the dyed versions of those recipes are listed there so they win. The game
 * uses the first recipe that matches, and in 26.3 RecipeMap lists the recipes in the order of the recipe registry, so
 * this sorts the listed recipes first (highest priority first) as the map is built.
 */
@Mixin(RecipeMap.class)
abstract class RecipeMapMixin {

    @Unique
    private static Map<Identifier, Integer> moredyes$priorities;

    @Redirect(
        method = "create(Lnet/minecraft/core/HolderLookup;)Lnet/minecraft/world/item/crafting/RecipeMap;",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/core/HolderLookup;listElements()Ljava/util/stream/Stream;"))
    private static Stream<Holder.Reference<Recipe<?>>> moredyes$prioritize(HolderLookup<Recipe<?>> recipes) {
        Map<Identifier, Integer> priorities = moredyes$priorities();
        // A stable sort, so recipes of the same priority keep the game's order.
        return recipes.listElements().sorted(Comparator.comparingInt(
            holder -> -priorities.getOrDefault(holder.key().identifier(), 0)));
    }

    @Unique
    private static Map<Identifier, Integer> moredyes$priorities() {
        if (moredyes$priorities == null) {
            Map<Identifier, Integer> priorities = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : DataMaps.read("recipe_priorities.json")
                .getAsJsonObject("entries").entrySet()) {
                priorities.put(Identifier.parse(entry.getKey()), entry.getValue().getAsInt());
            }
            moredyes$priorities = priorities;
        }
        return moredyes$priorities;
    }
}
