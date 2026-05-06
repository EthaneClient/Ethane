package dev.ethane.feature.module.defined.render.elements;

import dev.aether.builders.Msdf;
import dev.aether.builders.Rectangle;
import dev.aether.builders.paint.MgfxPaint;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.feature.drag.DraggableComponent;
import dev.ethane.feature.module.defined.render.InterfaceModule;
import dev.ethane.feature.module.defined.render.TargetHUDModule;
import dev.ethane.utils.misc.TimerUtil;
import dev.ethane.utils.render.ColorUtil;
import dev.ethane.utils.render.animation.Animation;
import dev.ethane.utils.render.animation.ContinualAnimation;
import dev.ethane.utils.render.animation.DecelerateAnimation;
import dev.ethane.utils.render.animation.Direction;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_310;
import net.minecraft.class_408;

import java.awt.*;
import java.lang.reflect.Method;
import java.util.Locale;

public class TargetHUDDraggableElement extends DraggableComponent {
    private static final Color PANEL_COLOR = new Color(12, 12, 18, 120);
    private static final Color PRIMARY_TEXT = new Color(255, 255, 255, 255);
    private static final Color SECONDARY_TEXT = new Color(204, 204, 204, 255);
    private static final Color BAR_BG = new Color(52, 52, 52, 230);
    private static final Color BAR_START = new Color(255, 45, 120, 255);
    private static final Color BAR_END = new Color(255, 111, 168, 255);
    private static final Color AVATAR_SHADOW = new Color(0, 0, 0, 90);
    private static final Color BLOOM_COLOR = new Color(255, 255, 255, 34);
    private ContinualAnimation healthBarAnimation = new ContinualAnimation();
    private ContinualAnimation trailAnimation = new ContinualAnimation();
    private Animation openAnimation = new DecelerateAnimation(250, 1.0);
    private Animation slideAnimation = new DecelerateAnimation(250, 1.0);
    private final TimerUtil targetSwapTimer = new TimerUtil();
    private class_1309 lastTarget = null;
    private class_1309 renderTarget = null;
    private static Method playerHeadRenderMethod;
    private static Method uuidHeadRenderMethod;

    public TargetHUDDraggableElement() {
        super("Target HUD", 100.0F, 100.0F, 136.0F, 34.0F, 7.0F);
    }

    @Override
    protected void onRender(MgfxContext context, class_332 graphics, float x, float y, float w, float h) {
        TargetHUDModule module = Ethane.getInstance().getModuleRepository().getModule(TargetHUDModule.class);
        boolean inChat = class_310.method_1551().field_1755 instanceof class_408;
        if (module == null || (!module.isEnabled() && !inChat)) return;

        class_1309 target = module.getTarget();
        boolean preview = false;
        if (target == null) {
            if (!inChat || class_310.method_1551().field_1724 == null) {
                target = null;
            } else {
                target = class_310.method_1551().field_1724;
                preview = true;
            }
        }

        if (target != null) {
            renderTarget = target;
        }

        boolean animationsEnabled = true;
        if (animationsEnabled) {
            openAnimation.setDuration(250);
            slideAnimation.setDuration(250);
            if (target != null) {
                openAnimation.setDirection(Direction.FORWARDS);
                slideAnimation.setDirection(Direction.FORWARDS);
            } else {
                openAnimation.setDirection(Direction.BACKWARDS);
                slideAnimation.setDirection(Direction.BACKWARDS);
            }
        } else {
            openAnimation.jumpToEnd();
            slideAnimation.jumpToEnd();
        }
        if (target == null && openAnimation.finished(Direction.BACKWARDS)) return;
        if (renderTarget == null) return;

        InterfaceModule interfaceModule = Ethane.getInstance().getModuleRepository().getModule(InterfaceModule.class);

        float heal = renderTarget.method_6032();
        float maxHealth = Math.max(1.0F, renderTarget.method_6063());
        float targetHealthPercent = Math.max(0.0F, Math.min(1.0F, heal / maxHealth));
        if (lastTarget != renderTarget) {
            float percent = heal / maxHealth;
            healthBarAnimation.setOutput(percent);
            trailAnimation.setOutput(percent);
            lastTarget = renderTarget;
            targetSwapTimer.reset();
        }
        healthBarAnimation.animate(targetHealthPercent, 300);
        trailAnimation.animate(targetHealthPercent, 600);

        String name = renderTarget.method_5477().getString();
        String healthText = String.format(Locale.US, "%.2f", heal);
        String aliveText = preview ? "2m" : formatAlive(module.getTargetAliveMs());
        String statusText = preview ? "Winning" : getStatusText(renderTarget);

        float scaleAnim = Math.max(openAnimation.getOutput().floatValue(), 0.001f);
        float drawW = w * scaleAnim;
        float drawH = h * scaleAnim;
        float drawX = x + (w - drawW) / 2.0F;
        float drawY = y + (h - drawH) / 2.0F;

        float avatarSize = 23.0F * scaleAnim;
        // Match classic targethud behavior: pop from center of itself, not from screen sides.
        float avatarX = drawX + 6.0F * scaleAnim;
        float avatarY = drawY + 4.0F * scaleAnim;
        float textLeft = avatarX + avatarSize + 6.0F * scaleAnim;
        float textRight = drawX + drawW - 6.0F * scaleAnim;
        float topTextY = drawY + 6.0F * scaleAnim;
        float bottomTextY = drawY + 15.5F * scaleAnim;
        float barX = drawX + 6.0F * scaleAnim;
        float barY = drawY + drawH - 4.5F * scaleAnim;
        float barW = drawW - 12.0F * scaleAnim;
        float barH = Math.max(1.0F, 2.5F * scaleAnim);
        float currentHealthWidth = barW * healthBarAnimation.getOutput();
        float trailWidth = barW * trailAnimation.getOutput();
        float healthColorBlend = (float) ((Math.sin(System.currentTimeMillis() / 420.0) + 1.0) * 0.5);

        Color primary = interfaceModule != null ? interfaceModule.primaryColorProperty.getValue() : BAR_START;
        Color secondary = interfaceModule != null ? interfaceModule.secondaryColorProperty.getValue() : BAR_END;
        Color panelColor = PANEL_COLOR;

        context.drawRectangle(Rectangle.builder().xywh(drawX, drawY, drawW, drawH).radius(7.0F * scaleAnim).color(withScaledAlpha(panelColor, scaleAnim)));
        context.drawRectangle(Rectangle.builder().xywh(avatarX + 1.0F, avatarY + 1.0F, avatarSize, avatarSize).radius(6.0F).color(withScaledAlpha(AVATAR_SHADOW, scaleAnim)));
        drawTargetHead(graphics, renderTarget, (int) avatarX, (int) avatarY, (int) avatarSize);
        long hitElapsed = module.getMillisSinceLastAttack();
        if (hitElapsed < 450L) {
            float hitFade = 1.0F - (hitElapsed / 450.0F);
            int hitAlpha = Math.max(0, Math.min(255, (int) (95.0F * hitFade * scaleAnim)));
            graphics.method_25294(
                    (int) avatarX,
                    (int) avatarY,
                    (int) (avatarX + avatarSize),
                    (int) (avatarY + avatarSize),
                    new Color(255, 40, 40, hitAlpha).getRGB()
            );
        }

        drawText(context, graphics, interfaceModule, name, textLeft, topTextY, 10.8F * scaleAnim, withScaledAlpha(PRIMARY_TEXT, scaleAnim).getRGB());
        drawRightText(context, graphics, interfaceModule, healthText, textRight, topTextY, 10.8F * scaleAnim, withScaledAlpha(PRIMARY_TEXT, scaleAnim).getRGB());
        drawText(context, graphics, interfaceModule, aliveText, textLeft, bottomTextY, 8.8F * scaleAnim, withScaledAlpha(SECONDARY_TEXT, scaleAnim).getRGB());
        drawRightText(context, graphics, interfaceModule, statusText, textRight, bottomTextY, 8.8F * scaleAnim, withScaledAlpha(SECONDARY_TEXT, scaleAnim).getRGB());

        context.drawRectangle(Rectangle.builder().xywh(barX, barY, barW, barH).radius(barH / 2.0F).color(withScaledAlpha(BAR_BG, scaleAnim)));
        if (trailWidth > currentHealthWidth) {
            context.drawRectangle(
                    Rectangle.builder()
                            .xywh(barX, barY, trailWidth, barH)
                            .radius(barH / 2.0F)
                            .color(withScaledAlpha(lerpColor(primary, secondary, 0.5F), scaleAnim * 0.35F))
            );
        }
        drawGradientHealthBar(context, barX, barY, currentHealthWidth, barH, primary, secondary, scaleAnim, healthColorBlend);
    }

    @Override
    protected void onRenderBloom(class_332 graphics, float x, float y, float w, float h) {
        TargetHUDModule module = Ethane.getInstance().getModuleRepository().getModule(TargetHUDModule.class);
        boolean inChat = class_310.method_1551().field_1755 instanceof class_408;
        if (module == null || (!module.isEnabled() && !inChat)) {
            return;
        }

        InterfaceModule interfaceModule = Ethane.getInstance().getModuleRepository().getModule(InterfaceModule.class);
        Color glow = interfaceModule != null ? interfaceModule.primaryColorProperty.getValue() : BLOOM_COLOR;
        Ethane.getInstance().getRenderer().getContext().drawRectangle(
                Rectangle.builder()
                        .xywh(x - 3.0F, y - 3.0F, w + 6.0F, h + 6.0F)
                        .radius(10.0F)
                        .color(new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), 30))
        );
    }

    private void drawTargetHead(class_332 graphics, class_1309 target, int x, int y, int size) {
        if (target instanceof class_1657 player) {
            if (tryRenderPlayerHead(graphics, player, x, y, size)) {
                return;
            }
            if (tryRenderPlayerHeadByUuid(graphics, player, x, y, size)) {
                return;
            }
        }
        graphics.method_25294(x, y, x + size, y + size, new Color(60, 60, 60, 255).getRGB());
    }

    private boolean tryRenderPlayerHead(class_332 graphics, class_1657 player, int x, int y, int size) {
        try {
            if (playerHeadRenderMethod == null) {
                // Mapping variants expose different helper signatures.
                for (Method method : class_329.class.getDeclaredMethods()) {
                    Class<?>[] p = method.getParameterTypes();
                    if (p.length >= 4
                            && p[0] == class_332.class
                            && p[1] == class_1657.class
                            && p[2] == int.class
                            && p[3] == int.class) {
                        method.setAccessible(true);
                        playerHeadRenderMethod = method;
                        break;
                    }
                }
            }

            if (playerHeadRenderMethod != null) {
                Object invokeTarget = java.lang.reflect.Modifier.isStatic(playerHeadRenderMethod.getModifiers()) ? null : getHudRendererInstance();
                if (invokeTarget == null && !java.lang.reflect.Modifier.isStatic(playerHeadRenderMethod.getModifiers())) {
                    return false;
                }
                if (playerHeadRenderMethod.getParameterCount() == 4) {
                    playerHeadRenderMethod.invoke(invokeTarget, graphics, player, x, y);
                } else if (playerHeadRenderMethod.getParameterCount() == 5) {
                    playerHeadRenderMethod.invoke(invokeTarget, graphics, player, x, y, size);
                } else if (playerHeadRenderMethod.getParameterCount() == 6 && playerHeadRenderMethod.getParameterTypes()[5] == int.class) {
                    playerHeadRenderMethod.invoke(invokeTarget, graphics, player, x, y, size, 0);
                } else {
                    return false;
                }
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private boolean tryRenderPlayerHeadByUuid(class_332 graphics, class_1657 player, int x, int y, int size) {
        try {
            if (uuidHeadRenderMethod == null) {
                Class<?> skinDrawer = Class.forName("net.minecraft.class_4448");
                for (Method method : skinDrawer.getDeclaredMethods()) {
                    Class<?>[] p = method.getParameterTypes();
                    if (p.length == 4
                            && p[0] == class_332.class
                            && p[1] == int.class
                            && p[2] == int.class
                            && p[3] == int.class) {
                        continue;
                    }
                    if (p.length == 4) {
                        continue;
                    }
                    if (p.length == 5
                            && p[0] == class_332.class
                            && p[1] == int.class
                            && p[2] == int.class
                            && p[3] == int.class
                            && p[4] == java.util.UUID.class) {
                        method.setAccessible(true);
                        uuidHeadRenderMethod = method;
                        break;
                    }
                }
            }
            if (uuidHeadRenderMethod != null) {
                Object invokeTarget = java.lang.reflect.Modifier.isStatic(uuidHeadRenderMethod.getModifiers())
                        ? null : getFieldInstance(uuidHeadRenderMethod.getDeclaringClass());
                if (invokeTarget == null && !java.lang.reflect.Modifier.isStatic(uuidHeadRenderMethod.getModifiers())) {
                    return false;
                }
                uuidHeadRenderMethod.invoke(invokeTarget, graphics, x, y, size, player.method_5667());
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private Object getHudRendererInstance() {
        try {
            Object mc = class_310.method_1551();
            for (java.lang.reflect.Field f : mc.getClass().getDeclaredFields()) {
                if (class_329.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object value = f.get(mc);
                    if (value != null) {
                        return value;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private Object getFieldInstance(Class<?> fieldType) {
        try {
            Object mc = class_310.method_1551();
            for (java.lang.reflect.Field f : mc.getClass().getDeclaredFields()) {
                if (fieldType.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object value = f.get(mc);
                    if (value != null) {
                        return value;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private void drawText(MgfxContext context, class_332 graphics, InterfaceModule interfaceModule, String text, float x, float y, float size, int color) {
        if (interfaceModule != null && interfaceModule.font != null) {
            context.drawFont(
                    Msdf.builder()
                            .font(interfaceModule.font.getFont())
                            .text(text)
                            .size(size)
                            .xy(x, y)
                            .color(color)
            );
            return;
        }
        graphics.method_25303(class_310.method_1551().field_1772, text, (int) x, (int) y, color);
    }

    private void drawRightText(MgfxContext context, class_332 graphics, InterfaceModule interfaceModule, String text, float rightEdge, float y, float size, int color) {
        float width = getTextWidth(interfaceModule, text, size);
        drawText(context, graphics, interfaceModule, text, rightEdge - width, y, size, color);
    }

    private float getTextWidth(InterfaceModule interfaceModule, String text, float size) {
        if (interfaceModule != null && interfaceModule.font != null) {
            return interfaceModule.font.getFont().width(text, size);
        }
        return class_310.method_1551().field_1772.method_1727(text);
    }

    private void drawGradientHealthBar(MgfxContext context, float x, float y, float width, float height, Color start, Color end, float scaleAnim, float blend) {
        if (width <= 0.0F) return;
        int faded = ColorUtil.interpolate(start.getRGB(), end.getRGB(), blend);
        context.drawRectangle(
                Rectangle.builder()
                        .xywh(x, y, width, height)
                        .radius(height / 2.0F)
                        .color(ColorUtil.applyOpacity(faded, scaleAnim))
        );
    }

    private Color withScaledAlpha(Color color, float alphaScale) {
        int alpha = Math.max(0, Math.min(255, (int) (color.getAlpha() * alphaScale)));
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    private Color lerpColor(Color a, Color b, float t) {
        int r = (int) (a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        int al = (int) (a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t);
        return new Color(r, g, bl, al);
    }

    private String formatAlive(long aliveMs) {
        long minutes = aliveMs / 60000L;
        if (minutes > 0) {
            return minutes + "m";
        }
        long seconds = Math.max(1L, aliveMs / 1000L);
        return seconds + "s";
    }

    private String getStatusText(class_1309 target) {
        if (class_310.method_1551().field_1724 == null) {
            return "Unknown";
        }
        float selfHealth = class_310.method_1551().field_1724.method_6032();
        float targetHealth = target.method_6032();
        return selfHealth >= targetHealth ? "Winning" : "Losing";
    }
}
