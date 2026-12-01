package net.neverandy.moredyes.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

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

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MoreDyes.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MoreDyes.MOD_ID);

    /** One dyed boat or chest boat: its color, entity type and item. */
    public record Entry(MixColor color, boolean chest, DeferredHolder<EntityType<?>, ? extends EntityType<? extends AbstractBoat>> entity,
        DeferredItem<BoatItem> item) {

        /** The registry name of both the entity type and the item, such as {@code chest_boat_c56685}. */
        public String id() {
            return color.id(chest ? "chest_boat" : "boat");
        }
    }

    /** Every dyed boat, boats then chest boats; empty when the config turns boats off. */
    public static final List<Entry> ALL = new ArrayList<>();

    private DyedBoats() {}

    public static void register(IEventBus modBus) {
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
                DeferredItem<BoatItem>[] item = new DeferredItem[1];
                Supplier<Item> drop = () -> item[0].get();
                DeferredHolder<EntityType<?>, ? extends EntityType<? extends AbstractBoat>> entity = chest
                    ? ENTITIES.register(id, () -> EntityType.Builder.<ChestBoat>of((type, level) -> new ChestBoat(type, level, drop),
                        MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(key(id)))
                    : ENTITIES.register(id, () -> EntityType.Builder.<Boat>of((type, level) -> new Boat(type, level, drop),
                        MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(key(id)));
                item[0] = ITEMS.registerItem(id, p -> new BoatItem(entity.get(), p.stacksTo(1)));
                ALL.add(new Entry(color, chest, entity, item[0]));
            }
        }
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
    }

    private static ResourceKey<EntityType<?>> key(String id) {
        return ResourceKey.create(Registries.ENTITY_TYPE, net.minecraft.resources.Identifier.fromNamespaceAndPath(MoreDyes.MOD_ID, id));
    }
}
