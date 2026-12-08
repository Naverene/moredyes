package net.neverandy.moredyes.registry;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.neverandy.moredyes.MoreDyes;

/**
 * NeoForge-only data files that this build copies into the jar under {@code moredyes/fabric/}: in 26.3 that is just
 * the recipe priorities (see mixin/RecipeMapMixin). Furnace fuels and compost chances are item components in 26.3
 * (see ModItems), so they need no data maps.
 */
public final class DataMaps {

    private DataMaps() {}

    /** One of the NeoForge data files copied into the jar under moredyes/fabric. */
    public static JsonObject read(String name) {
        String path = "/" + MoreDyes.MOD_ID + "/fabric/" + name;
        try (InputStream in = DataMaps.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing " + path + " in the More Dyes jar");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + path, e);
        }
    }
}
