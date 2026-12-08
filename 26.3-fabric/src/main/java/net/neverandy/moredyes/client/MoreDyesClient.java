package net.neverandy.moredyes.client;

import net.minecraft.server.packs.PackType;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import java.util.List;
import java.util.Set;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityTypes;

import net.neverandy.moredyes.entity.DyedBoats;
import net.neverandy.moredyes.MoreDyes;
import net.neverandy.moredyes.compat.storagedrawers.StorageDrawersCompat;
import net.neverandy.moredyes.compat.storagedrawers.client.StorageDrawersClient;
import net.neverandy.moredyes.registry.ModBlockEntities;
import net.neverandy.moredyes.registry.ModBlocks;

/**
 * The client side: render layers, tints and renderers. The sheep's wool color is drawn by SheepRendererMixin and
 * SheepRenderStateMixin; wolf and cat collar colors by Wolf/CatRendererMixin, CollarRenderStateMixin and
 * Wolf/CatCollarLayerMixin.
 */
public class MoreDyesClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        blockTints();
        // The item tints and the chest's item model have no Fabric API, so they go straight into vanilla's lists of
        // types (made accessible in moredyes.accesswidener). This runs before any resources are loaded.
        ItemTintSources.ID_MAPPER.put(Identifier.fromNamespaceAndPath(MoreDyes.MOD_ID, "dye_color"), Tints.DyeColor.MAP_CODEC);
        ItemTintSources.ID_MAPPER.put(Identifier.fromNamespaceAndPath(MoreDyes.MOD_ID, "dye_glow"), Tints.DyeGlow.MAP_CODEC);
        ItemTintSources.ID_MAPPER.put(Identifier.fromNamespaceAndPath(MoreDyes.MOD_ID, "state_color"), Tints.StateColor.MAP_CODEC);
        ItemTintSources.ID_MAPPER.put(Identifier.fromNamespaceAndPath(MoreDyes.MOD_ID, "wood"), Tints.Wood.MAP_CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Identifier.fromNamespaceAndPath(MoreDyes.MOD_ID, "dyed_chest"),
            DyedChestSpecialRenderer.Unbaked.MAP_CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Identifier.fromNamespaceAndPath(MoreDyes.MOD_ID, "dyed_banner"),
            DyedBannerSpecialRenderer.Unbaked.MAP_CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Identifier.fromNamespaceAndPath(MoreDyes.MOD_ID, "dyed_shulker_box"),
            DyedShulkerBoxSpecialRenderer.Unbaked.MAP_CODEC);
        renderers();
        boats();
        // Optional compat, only touched when the other mod is installed.
        if (FabricLoader.getInstance().isModLoaded(StorageDrawersCompat.MOD_ID)) {
            StorageDrawersClient.register();
        }
    }

    private static void blockTints() {
        Set<Block> beds = Set.copyOf(ModBlocks.beds());
        for (Block block : ModBlocks.entries()) {
            int tint = Tints.blockTint(block);
            if (beds.contains(block)) {
                // Index 0 is the bedding, index 1 a frame made of dyed planks.
                BlockColorRegistry.register(List.of(BlockTintSources.constant(tint), new Tints.BedWood()), block);
            } else if (tint != -1) {
                BlockColorRegistry.register(List.of(BlockTintSources.constant(tint), BlockTintSources.constant(Tints.glow(tint))), block);
            }
        }
    }

    private static void renderers() {
        BlockEntityRendererRegistry.register(ModBlockEntities.CHEST, DyedChestRenderer::new);
        // Replaces vanilla's renderer for moving pistons, so dyed pistons draw their own head while retracting.
        BlockEntityRendererRegistry.register(BlockEntityTypes.PISTON, context -> new DyedPistonRenderer());
        // Replaces vanilla's renderers for banners and shulker boxes, which dyed ones share, so they are drawn in
        // their colors. Dyed signs and beds are drawn by vanilla.
        BlockEntityRendererRegistry.register(BlockEntityTypes.BANNER, DyedBannerRenderer::new);
        BlockEntityRendererRegistry.register(BlockEntityTypes.SHULKER_BOX, DyedShulkerBoxRenderer::new);
    }

    /**
     * Dyed boats are drawn by vanilla's boat renderer, each with a model layer of its own (vanilla's boat or chest boat
     * model) whose texture DyedBoatTextures makes in its color.
     */
    private static void boats() {
        for (DyedBoats.Entry boat : DyedBoats.ALL) {
            ModelLayerLocation layer = DyedBoatTextures.layer(boat);
            ModelLayerRegistry.registerModelLayer(layer, boat.chest() ? BoatModel::createChestBoatModel : BoatModel::createBoatModel);
            EntityRendererRegistry.register(boat.entity(), context -> new BoatRenderer(context, layer));
        }
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
            Identifier.fromNamespaceAndPath(MoreDyes.MOD_ID, "dyed_boat_textures"), DyedBoatTextures.INSTANCE);
    }
}
