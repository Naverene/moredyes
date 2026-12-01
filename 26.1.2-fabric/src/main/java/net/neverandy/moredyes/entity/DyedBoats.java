package net.neverandy.moredyes.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import net.neverandy.moredyes.MoreDyes;
import net.neverandy.moredyes.color.MixColor;
import net.neverandy.moredyes.color.MixColors;
import net.neverandy.moredyes.toggle.Toggles;

/**
 * Boats and chest boats in every mixed color, named {@code boat_<hex>} and {@code chest_boat_<hex>}. Like vanilla's
 * boats of each wood, each color is its own entity type and item: the entities are vanilla boats that drop their own
 * item, and the client draws them with vanilla's boat renderer from a texture tinted in their color
 * (client/DyedBoatTextures).
 */
public final class DyedBoats {

    /** One dyed boat or chest boat: its color, entity type and item. */
    public record Entry(MixColor color, boolean chest, EntityType<? extends AbstractBoat> entity, Item item) {

        /** The registry name of both the entity type and the item, such as {@code chest_boat_c56685}. */
        public String id() {
            return color.id(chest ? "chest_boat" : "boat");
        }
    }

    /** Every dyed boat, boats then chest boats; empty when the config turns boats off. */
    public static final List<Entry> ALL = new ArrayList<>();

    private DyedBoats() {}

    /** Call after {@code ModItems.register()}. */
    public static void register() {
        if (!Toggles.boats) {
            for (MixColor color : MixColors.ALL) {
                Toggles.leftOut(color.id("boat"));
                Toggles.leftOut(color.id("chest_boat"));
            }
            return;
        }
        for (boolean chest : new boolean[] {false, true}) {
            for (MixColor color : MixColors.ALL) {
                String id = color.id(chest ? "chest_boat" : "boat");
                Identifier name = Identifier.fromNamespaceAndPath(MoreDyes.MOD_ID, id);
                ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, name);
                Item[] item = new Item[1];
                EntityType<? extends AbstractBoat> entity = chest
                    ? Registry.register(BuiltInRegistries.ENTITY_TYPE, key, EntityType.Builder.<ChestBoat>of(
                        (type, level) -> new ChestBoat(type, level, () -> item[0]), MobCategory.MISC)
                        .noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(key))
                    : Registry.register(BuiltInRegistries.ENTITY_TYPE, key, EntityType.Builder.<Boat>of(
                        (type, level) -> new Boat(type, level, () -> item[0]), MobCategory.MISC)
                        .noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(key));
                item[0] = Items.registerItem(ResourceKey.create(Registries.ITEM, name), p -> new BoatItem(entity, p),
                    new Item.Properties().stacksTo(1));
                ALL.add(new Entry(color, chest, entity, item[0]));
            }
        }
    }
}
