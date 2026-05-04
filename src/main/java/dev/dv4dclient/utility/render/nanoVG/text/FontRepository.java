package dev.dv4dclient.utility.render.nanoVG.text;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

public final class FontRepository {

    private static final HashMap<String, NanoVGTextRenderer> TEXT_RENDERER_MAP = new HashMap<>();

    @SuppressWarnings("all")
    public static NanoVGTextRenderer getFont(final String name) {
        if (TEXT_RENDERER_MAP.containsKey(name))
            return TEXT_RENDERER_MAP.get(name);

        final Path pathURL = FabricLoader.getInstance().getModContainer("dv4d-client")
                .flatMap(c -> c.findPath("assets/dv4dclient/fonts/" + name + ".ttf"))
                .orElse(null);

        try {
            if (pathURL != null) {
                TEXT_RENDERER_MAP.put(name, new NanoVGTextRenderer(name, Files.newInputStream(pathURL)));

                return TEXT_RENDERER_MAP.get(name);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        throw new RuntimeException("Font not found: " + name);
    }
}
