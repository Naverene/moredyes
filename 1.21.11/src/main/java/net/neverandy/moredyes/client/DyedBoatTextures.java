package net.neverandy.moredyes.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

import com.mojang.blaze3d.platform.NativeImage;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

import net.neverandy.moredyes.MoreDyes;
import net.neverandy.moredyes.entity.DyedBoats;

/**
 * The textures dyed boats are drawn with. Vanilla's boat renderer draws a boat from one texture, named after its model
 * layer ({@code textures/entity/<layer>.png}), and can't tint it. So each dyed boat gets a model layer of its own
 * ({@link #layer}), and this makes its texture when resources load: the grey boat (textures/entity/boat/dyed.png, or
 * chest_boat/dyed.png) multiplied by its color, with a chest boat's chest (chest_boat/dyed_chest.png) drawn over it as
 * it is. Being made from the loaded textures, they follow resource packs.
 */
public final class DyedBoatTextures implements ResourceManagerReloadListener {

    public static final DyedBoatTextures INSTANCE = new DyedBoatTextures();

    private DyedBoatTextures() {}

    /** The model layer of a dyed boat, such as moredyes:chest_boat/dyed_c56685; its texture is named after it. */
    public static ModelLayerLocation layer(DyedBoats.Entry boat) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(MoreDyes.MOD_ID,
            (boat.chest() ? "chest_boat" : "boat") + "/dyed_" + boat.color().hex()), "main");
    }

    @Override
    public void onResourceManagerReload(ResourceManager resources) {
        NativeImage boat = read(resources, "boat/dyed");
        NativeImage chestBoat = read(resources, "chest_boat/dyed");
        NativeImage chest = read(resources, "chest_boat/dyed_chest");
        for (DyedBoats.Entry entry : DyedBoats.ALL) {
            NativeImage grey = entry.chest() ? chestBoat : boat;
            if (grey == null) {
                continue;
            }
            int argb = Tints.argb(entry.color());
            NativeImage image = new NativeImage(grey.getWidth(), grey.getHeight(), true);
            for (int y = 0; y < grey.getHeight(); y++) {
                for (int x = 0; x < grey.getWidth(); x++) {
                    int pixel = multiply(grey.getPixel(x, y), argb);
                    if (entry.chest() && chest != null && x < chest.getWidth() && y < chest.getHeight()
                        && (chest.getPixel(x, y) >>> 24) != 0) {
                        pixel = chest.getPixel(x, y);
                    }
                    image.setPixel(x, y, pixel);
                }
            }
            Identifier id = layer(entry).model().withPath(path -> "textures/entity/" + path + ".png");
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, image));
        }
        for (NativeImage image : new NativeImage[] {boat, chestBoat, chest}) {
            if (image != null) {
                image.close();
            }
        }
    }

    /** Multiplies an ARGB pixel by an RGB color, keeping its alpha. */
    private static int multiply(int pixel, int argb) {
        int r = (pixel >> 16 & 255) * (argb >> 16 & 255) / 255;
        int g = (pixel >> 8 & 255) * (argb >> 8 & 255) / 255;
        int b = (pixel & 255) * (argb & 255) / 255;
        return pixel & 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static @Nullable NativeImage read(ResourceManager resources, String name) {
        Identifier location = Identifier.fromNamespaceAndPath(MoreDyes.MOD_ID, "textures/entity/" + name + ".png");
        Optional<Resource> resource = resources.getResource(location);
        if (resource.isEmpty()) {
            MoreDyes.LOGGER.warn("Missing {}, so dyed boats can't be drawn", location);
            return null;
        }
        try (InputStream stream = resource.get().open()) {
            return NativeImage.read(stream);
        } catch (IOException e) {
            MoreDyes.LOGGER.warn("Couldn't read {}", location, e);
            return null;
        }
    }
}
