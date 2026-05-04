package dev.dv4dclient.event.impl.render;

import net.minecraft.client.gui.DrawContext;

public record RenderScreenEvent(DrawContext context, float delta, double mouseX, double mouseY) {
}
