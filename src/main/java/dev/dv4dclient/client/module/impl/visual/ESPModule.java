package dev.dv4dclient.client.module.impl.visual;

import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.client.module.property.impl.BooleanProperty;
import dev.dv4dclient.client.module.property.impl.ColorProperty;
import dev.dv4dclient.client.module.property.impl.GroupProperty;
import dev.dv4dclient.event.impl.render.RenderScreenEvent;
import dev.dv4dclient.event.subscriber.Subscribe;
import dev.dv4dclient.utility.helper.defined.render.WorldToScreenHelper;
import dev.dv4dclient.utility.render.nanoVG.NanoVGRenderer;
import dev.dv4dclient.utility.render.openGL.MinecraftRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.PiglinEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.joml.Vector4f;
import org.lwjgl.nanovg.NanoVGGL3;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.lwjgl.nanovg.NanoVG.*;
import static org.lwjgl.nanovg.NanoVGGL3.NVG_IMAGE_NODELETE;

public class ESPModule extends Module {
    private final HashMap<LivingEntity, Vector4f> cache = new HashMap<>();

    private final BooleanProperty boxEnabled = new BooleanProperty("Enabled", true),
                healthEnabled = new BooleanProperty("Enabled", true),
                armorEnabled = new BooleanProperty("Enabled", true);

    private final ColorProperty healthColor = new ColorProperty("Color", new Color(255, 255, 255, 255).getRGB()),
            armorColor = new ColorProperty("Color", new Color(255, 255, 255, 255).getRGB());

    public ESPModule() {
        super("ESP", ModuleCategory.VISUAL);

        this.addProperties(
                new GroupProperty("Box", boxEnabled),
                new GroupProperty("Health", healthEnabled, healthColor),
                new GroupProperty("Armor", armorEnabled, armorColor)
        );
    }

    @Subscribe
    private void onRenderScreen(final RenderScreenEvent e) {
        cache.clear();

        assert mc.world != null;
        mc.world.getEntities().forEach(entity -> {
            if (entity instanceof PlayerEntity) {
                if (mc.options.getPerspective().isFirstPerson() && entity == mc.player) {
                    return;
                }

                final Vector4f bounds = WorldToScreenHelper.calculateEntityScreenBounds(entity);
                if (bounds != null) {
                    this.cache.put((LivingEntity) entity, bounds);
                }
            }
        });

        for (final Map.Entry<LivingEntity, Vector4f> entry : this.cache.entrySet()) {
            final Vector4f bounds = entry.getValue();

            final int x = (int) bounds.x, y = (int) bounds.y,
                    width = (int) (bounds.z - bounds.x), height = (int) (bounds.w - bounds.y);

            {
                final float nameTagX = x + width / 2f - (mc.textRenderer.getWidth(entry.getKey().getDisplayName()) * 0.65f) / 2f;

                NanoVGRenderer.rect(nameTagX - 2f, y - 10f, (mc.textRenderer.getWidth(entry.getKey().getDisplayName()) * 0.65f) + 3f, 8f, new Color(0, 0, 0, 130).getRGB());

                final int skinTextureGlId = this.getSkinTextureGlId(entry.getKey());

                renderHead:
                {
                    if (skinTextureGlId == -1) {
                        break renderHead;
                    }

                    final float nameTagY = y - 10f;
                    final float size = 8f;
                    final float headX = nameTagX - 2f - 9f;

                    final int skinTextureHandle = getSkinTextureHandle(skinTextureGlId);

                    nvgBeginPath(NanoVGRenderer.VG);

                    final float faceU = 8f, faceV = 8f;
                    final float faceSize = 8f;
                    final float textureSize = 64f;

                    nvgImagePattern(
                            NanoVGRenderer.VG,
                            headX - faceU * (size / faceSize),
                            nameTagY - faceV * (size / faceSize),
                            textureSize * (size / faceSize),
                            textureSize * (size / faceSize),
                            0f,
                            skinTextureHandle,
                            1f,
                            NanoVGRenderer.NVG_PAINT
                    );

                    if (entry.getKey().hurtTime > 0) {
                        final float damageFactor = entry.getKey().hurtTime / (float) entry.getKey().maxHurtTime;
                        final float reductionFactor = 0.6F;
                        final float r = Math.min(1, 1 + ((1 - reductionFactor) * damageFactor));
                        final float g = 1 - (damageFactor * reductionFactor);
                        final float b = 1 - (damageFactor * reductionFactor);
                        NanoVGRenderer.applyColor(new Color(r, g, b).getRGB(), NanoVGRenderer.NVG_COLOR_1);
                        NanoVGRenderer.NVG_PAINT.innerColor(NanoVGRenderer.NVG_COLOR_1);
                    }

                    nvgFillPaint(NanoVGRenderer.VG, NanoVGRenderer.NVG_PAINT);
                    nvgRect(NanoVGRenderer.VG, headX, nameTagY, size, size);
                    nvgFill(NanoVGRenderer.VG);
                    nvgClosePath(NanoVGRenderer.VG);
                }

                MinecraftRenderer.addToQueue(() -> {
                    e.context().getMatrices().pushMatrix();
                    e.context().getMatrices().translate((int) nameTagX, (int) (y - 8f));
                    e.context().getMatrices().scale(0.65f, 0.65f);
                    e.context().getMatrices().translate((int) -nameTagX, (int) -(y - 8f));

                    e.context().drawText(mc.textRenderer, entry.getKey().getDisplayName(), (int) nameTagX, (int) (y - 8f), Color.WHITE.getRGB(), true);
                    e.context().getMatrices().popMatrix();
                });
            }

            if (boxEnabled.getValue()) {
                NanoVGRenderer.rect(x, y, width, 1.5f, Color.BLACK.getRGB());
                NanoVGRenderer.rect(x, y, 1.5f, height + 0.5f + 1.0f, Color.BLACK.getRGB());
                NanoVGRenderer.rect(width + x, y, 1.5f, height + 0.5f + 1.0f, Color.BLACK.getRGB());
                NanoVGRenderer.rect(x, y + height, width + 1.5f, 1.5f, Color.BLACK.getRGB());

                NanoVGRenderer.rect(x + 0.5f, y + 0.5f, width, 0.5f, Color.WHITE.getRGB());
                NanoVGRenderer.rect(x + 0.5f, y + 0.5f, 0.5f, height + 0.5f, Color.WHITE.getRGB());
                NanoVGRenderer.rect(width + x + 0.5f, y + 0.5f, 0.5f, height + 0.5f, Color.WHITE.getRGB());
                NanoVGRenderer.rect(x + 0.5f, height + y + 0.5f, width, 0.5f, Color.WHITE.getRGB());
            }

            {
                if (!healthEnabled.getValue()) {
                    continue;
                }

                final float health = entry.getKey().getHealth() / entry.getKey().getMaxHealth();
                NanoVGRenderer.rect((float) (x - 2.0 - 0.5), y, 2.f, height + 1.5f, new Color(0, 0, 0, 178).getRGB());

                NanoVGRenderer.rect((float) (x - 2.0), (float) (y + 0.5 + (height - height * health)), 1.0f, (height + 0.5f) * health, healthColor.getValue());
            }

            {
                if (!armorEnabled.getValue()) {
                    continue;
                }

                final List<ItemStack> equipment = new ArrayList<>();

                for (final EquipmentSlot equipmentSlot : AttributeModifierSlot.ARMOR) {
                    if (equipmentSlot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
                        continue;
                    }

                    final ItemStack stack = entry.getKey().getEquippedStack(equipmentSlot);

                    if (stack.isEmpty()) {
                        continue;
                    }

                    equipment.add(stack);
                }

                int armorCount = equipment.size();
                float armorRatio = armorCount / 4.0f;
                float armorWidth = (width + 0.5f) * armorRatio;

                if (armorWidth == 0) {
                    continue;
                }

                NanoVGRenderer.rect(x, y + height + 2.0f, width + 1.5f, 2.f, Color.BLACK.getRGB());
                NanoVGRenderer.rect(x + 0.5f, y + height + 2.5f, armorWidth, 1.0f, armorColor.getValue());
            }
        }
    }

    private int getSkinTextureHandle(final int skinTextureGlId) {
        return NanoVGGL3.nvglCreateImageFromHandle(NanoVGRenderer.VG, skinTextureGlId, 64, 64, NVG_IMAGE_NODELETE);
    }

    private int getSkinTextureGlId(final LivingEntity entity) {
        final Identifier identifier = switch (entity) {
            case AbstractClientPlayerEntity player -> player.getSkin().body().texturePath();
            case SkeletonEntity ignored -> Identifier.ofVanilla("textures/entity/skeleton/skeleton.png");
            case ZombieEntity ignored -> Identifier.ofVanilla("textures/entity/zombie/zombie.png");
            case CreeperEntity ignored -> Identifier.ofVanilla("textures/entity/creeper/creeper.png");
            case PiglinEntity ignored -> Identifier.ofVanilla("textures/entity/piglin/piglin.png");
            default -> null;
        };
        if (identifier == null) {
            return -1;
        }
        return Integer.parseInt(mc.getTextureManager().getTexture(identifier).getGlTexture().getLabel());
    }
}
