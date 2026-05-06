package dev.ethane.utils.misc;

import net.minecraft.class_2960;
import net.minecraft.class_310;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class ChangelogUtil {
    private ChangelogUtil() {}

    public static List<String> loadChangelogLines(class_310 client, int maxLines) {
        if (client == null) return List.of();
        try {
            var manager = client.method_1478();
            if (manager == null) return List.of();

            // We ship both namespaces in some workspaces; try both.
            var id1 = class_2960.method_60655("dv4d-client", "changelog.txt");
            var id2 = class_2960.method_60655("ethane", "changelog.txt");

            var resOpt = manager.method_14486(id1);
            if (resOpt.isEmpty()) resOpt = manager.method_14486(id2);
            if (resOpt.isEmpty()) return List.of("No changelog found.");

            try (InputStream is = resOpt.get().method_14482();
                 BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                List<String> out = new ArrayList<>();
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.stripTrailing();
                    if (line.isEmpty()) continue;
                    out.add(line);
                    if (out.size() >= maxLines) break;
                }
                if (out.isEmpty()) out.add("Changelog is empty.");
                return out;
            }
        } catch (Throwable t) {
            return List.of("Failed to load changelog.");
        }
    }
}

