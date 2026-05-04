package dev.dv4dclient.client.module.impl.visual;

import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.client.module.property.impl.mode.ModeProperty;
import lombok.Getter;
import net.minecraft.util.Identifier;

@Getter
public class CapeModule extends Module {
    private final ModeProperty<CapeType> type = new ModeProperty<>("Type", CapeType.COBALT);

    public CapeModule() {
        super("Cape", ModuleCategory.VISUAL);

        this.addProperties(type);
    }

    @Override
    public String getSuffix() {
        return type.getValue().toString();
    }

    @Getter
    public enum CapeType {
        COBALT("Cobalt"),
        MIGRATOR("Migrator"),
        MINECON_2011("2011"),
        MINECON_2012("2012"),
        MINECON_2013("2013"),
        MINECON_2015("2015"),
        MINECON_2016("2016"),
        MOJANG_STUDIOS("Mojang studios"),
        MOJANG("Mojang");

        private final String name, slug;
        private final Identifier identifier;

        CapeType(final String name) {
            this.name = name;
            this.slug = name.replace(' ', '-').toLowerCase();
            this.identifier = Identifier.of("dv4d-client", "capes/" + this.slug + ".png");
        }

        @Override
        public String toString() {
            return name;
        }

        public static CapeType fromSlug(final String slug) {
            return java.util.Arrays.stream(values())
                    .filter(type -> type.slug.equals(slug))
                    .findFirst()
                    .orElse(null);
        }
    }
}
