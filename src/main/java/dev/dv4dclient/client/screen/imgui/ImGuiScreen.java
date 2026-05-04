// File: ImGuiScreen.java
package dev.dv4dclient.client.screen.imgui;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.client.module.binding.BindingService;
import dev.dv4dclient.client.module.binding.type.InputType;
import dev.dv4dclient.client.module.property.Property;
import dev.dv4dclient.client.module.property.impl.BooleanProperty;
import dev.dv4dclient.client.module.property.impl.ColorProperty;
import dev.dv4dclient.client.module.property.impl.GroupProperty;
import dev.dv4dclient.client.module.property.impl.NumberProperty;
import dev.dv4dclient.client.module.property.impl.mode.ModeProperty;
import dev.dv4dclient.utility.interfaces.IRenderImGui;
import imgui.ImColor;
import imgui.ImDrawList;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.ImVec2;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiColorEditFlags;
import imgui.flag.ImGuiInputTextFlags;
import imgui.flag.ImGuiMouseButton;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImString;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.input.KeyInput;

import java.awt.*;
import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class ImGuiScreen extends Screen implements IRenderImGui {

    // ── Layout ────────────────────────────────────────────────────────────────
    private static final float GUI_W      = 580f;
    private static final float GUI_H      = 380f;
    private static final float SIDEBAR_W  = 110f;
    private static final float HEADER_H   = 54f;
    private static final float MOD_H      = 26f;
    private static final float SET_H      = 22f;
    private static final float SET_SL_H   = 28f;
    private static final float SET_INDENT = 10f;

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final int C_BG         = color(10,  10,  16,  252);
    private static final int C_BG_SIDE    = color(14,  14,  20,  252);
    private static final int C_BG_MOD     = color(18,  18,  26,  245);
    private static final int C_BG_MOD_ON  = color(22,  22,  36,  245);
    private static final int C_BG_MOD_HOV = color(28,  28,  42,  245);
    private static final int C_BG_SET     = color(16,  16,  24,  245);
    private static final int C_BG_SET_HOV = color(24,  24,  36,  245);
    private static final int C_BG_CAT_SEL = color(22,  22,  36,  220);
    private static final int C_BG_CAT_HOV = color(18,  18,  28,  180);
    private static final int C_ACCENT     = color(255,   0, 153, 255);
    private static final int C_ACCENT_DIM = color(204,   0, 114, 255);
    private static final int C_ACCENT_HOV = color(255,  65, 144, 255);
    private static final int C_TEXT_PRI   = color(235, 235, 242, 255);
    private static final int C_TEXT_SEC   = color(150, 150, 165, 255);
    private static final int C_TEXT_MUT   = color( 90,  90, 108, 255);
    private static final int C_BORDER     = color( 28,  28,  40,  255);
    private static final int C_SLIDER_BG  = color( 36,  36,  52,  255);

    private static final int[] CAT_COLORS = {
            color(255,  80,  80, 255),
            color( 80, 200, 255, 255),
            color( 80, 255, 130, 255),
            color(255, 200,  80, 255),
            color(180,  80, 255, 255),
            color(255, 140,  40, 255),
    };

    // ── State ─────────────────────────────────────────────────────────────────
    private ModuleCategory selectedCategory = ModuleCategory.COMBAT;
    private final Set<String> openModules   = new HashSet<>();
    private final ImString searchBuf        = new ImString(64);

    /**
     * The module currently waiting for a key to be pressed.
     * Replaces the removed KeybindHandler.listeningModule static field.
     */
    private Module listeningModule = null;

    // ── Scroll ────────────────────────────────────────────────────────────────
    private float scrollTarget   = 0f;
    private float scrollCurrent  = 0f;
    private float totalContentH  = 0f;

    public ImGuiScreen() {
        super(Text.empty());
    }

    // ── Key capture for rebinding ─────────────────────────────────────────────
    /**
     * Called by Minecraft when a physical key is pressed.
     * If we are listening for a new bind, capture the key here,
     * re-register it in BindingService, then stop listening.
     * ESC clears the existing bind instead of assigning it.
     */
    @Override
    public boolean keyPressed(KeyInput input) {
        if (listeningModule != null) {
            BindingService bs = Client.getInstance()
                    .getBindingRepository()
                    .getBindingService();

            bs.clearBindings(listeningModule);

            if (input.key() != GLFW.GLFW_KEY_ESCAPE) {
                bs.register(input.key(), listeningModule, InputType.KEYBOARD);
            }

            listeningModule = null;
            return true;
        }
        return super.keyPressed(input);
    }

    // ── IRenderImGui entry point ───────────────────────────────────────────────
    @Override
    public void render(ImGuiIO io) {
        final float displayW = io.getDisplaySizeX();
        final float displayH = io.getDisplaySizeY();

        float fpsDiv = Math.max(io.getFramerate() * 0.1f, 2f);
        scrollCurrent += (scrollTarget - scrollCurrent) / fpsDiv;
        if (Math.abs(scrollTarget - scrollCurrent) < 0.5f) scrollCurrent = scrollTarget;

        float wheelDelta = io.getMouseWheel();
        if (wheelDelta != 0f) {
            ImVec2 mousePos = ImGui.getMousePos();
            float estWinX = displayW / 2f - GUI_W / 2f;
            float estWinY = displayH / 2f - GUI_H / 2f;
            float cx = estWinX + SIDEBAR_W;
            float cy = estWinY + HEADER_H;
            if (mousePos.x >= cx && mousePos.x < estWinX + GUI_W
                    && mousePos.y >= cy && mousePos.y < estWinY + GUI_H) {
                scrollTarget += wheelDelta * 20f;
            }
        }

        float contentH = GUI_H - HEADER_H;
        float minScroll = Math.min(0f, -(totalContentH - contentH));
        scrollTarget  = Math.max(minScroll, Math.min(0f, scrollTarget));
        scrollCurrent = Math.max(minScroll, Math.min(0f, scrollCurrent));

        ImGui.setNextWindowPos(
                displayW / 2f - GUI_W / 2f,
                displayH / 2f - GUI_H / 2f,
                imgui.flag.ImGuiCond.FirstUseEver
        );
        ImGui.setNextWindowSize(GUI_W, GUI_H, imgui.flag.ImGuiCond.Always);

        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding,    0f, 0f);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowRounding,   8f);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowBorderSize, 0f);
        ImGui.pushStyleColor(ImGuiCol.WindowBg, C_BG);

        final int windowFlags = ImGuiWindowFlags.NoCollapse
                | ImGuiWindowFlags.NoResize
                | ImGuiWindowFlags.NoScrollbar
                | ImGuiWindowFlags.NoScrollWithMouse
                | ImGuiWindowFlags.NoTitleBar;

        boolean open = ImGui.begin("##d4vd_gui", windowFlags);
        ImGui.popStyleVar(3);
        ImGui.popStyleColor();

        if (!open) { ImGui.end(); return; }

        ImVec2 winPos = ImGui.getWindowPos();
        ImDrawList dl = ImGui.getWindowDrawList();

        drawBackground(dl, winPos);
        drawHeader(dl, winPos);
        drawSidebar(dl, winPos);
        drawContent(winPos);

        ImGui.end();
    }

    // ── Background / border ───────────────────────────────────────────────────
    private void drawBackground(ImDrawList dl, ImVec2 p) {
        for (int i = 3; i >= 1; i--) {
            float off = i * 1.5f;
            dl.addRectFilled(
                    p.x - off, p.y - off,
                    p.x + GUI_W + off, p.y + GUI_H + off,
                    color(255, 0, 153, 4 * i), 8f + i
            );
        }
        dl.addRectFilled(p.x, p.y, p.x + GUI_W, p.y + GUI_H, C_BG, 8f);
        dl.addRect(p.x + 0.5f, p.y + 0.5f, p.x + GUI_W - 0.5f, p.y + GUI_H - 0.5f,
                color(255, 255, 255, 5), 7.5f, 0, 1f);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private void drawHeader(ImDrawList dl, ImVec2 p) {
        dl.addRectFilledMultiColor(
                p.x, p.y, p.x + GUI_W, p.y + HEADER_H,
                color(16, 16, 22, 252), color(16, 16, 22, 252),
                color(12, 12, 18, 252), color(12, 12, 18, 252)
        );
        dl.addRectFilledMultiColor(
                p.x, p.y, p.x + GUI_W * 0.55f, p.y + 2f,
                C_ACCENT, C_ACCENT, color(255, 0, 153, 0), color(255, 0, 153, 0)
        );
        dl.addLine(p.x, p.y + HEADER_H - 1f, p.x + GUI_W, p.y + HEADER_H - 1f, C_BORDER, 1f);

        dl.addText(p.x + 12f, p.y + 10f, C_TEXT_PRI, "D4VD v0.0.0");
        dl.addText(p.x + 60f, p.y + 13f, C_ACCENT,   "");

        ImGui.setCursorPos(10f, 34f);
        ImGui.pushStyleColor(ImGuiCol.FrameBg,        color(18, 18, 28, 240));
        ImGui.pushStyleColor(ImGuiCol.FrameBgHovered, color(22, 22, 34, 240));
        ImGui.pushStyleColor(ImGuiCol.FrameBgActive,  color(22, 22, 34, 240));
        ImGui.pushStyleColor(ImGuiCol.Text,           C_TEXT_PRI);
        ImGui.pushStyleVar(ImGuiStyleVar.FrameRounding, 4f);
        ImGui.pushStyleVar(ImGuiStyleVar.FramePadding,  14f, 2f);
        ImGui.setNextItemWidth(GUI_W - 20f);

        if (ImGui.inputTextWithHint("##search", "search modules...", searchBuf, ImGuiInputTextFlags.None)) {
            scrollTarget = scrollCurrent = 0f;
        }

        ImGui.popStyleVar(2);
        ImGui.popStyleColor(4);

        if (ImGui.isItemActive()) {
            dl.addRectFilled(p.x + 10f, p.y + 34f, p.x + 12f, p.y + 34f + 16f, C_ACCENT, 2f);
        }
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private void drawSidebar(ImDrawList dl, ImVec2 p) {
        float x = p.x;
        float y = p.y + HEADER_H;
        float h = GUI_H - HEADER_H;

        dl.addRectFilled(x, y, x + SIDEBAR_W, y + h, C_BG_SIDE, 0f);
        dl.addLine(x + SIDEBAR_W - 1f, y, x + SIDEBAR_W - 1f, y + h, C_BORDER, 1f);

        ModuleCategory[] cats = ModuleCategory.values();
        float cy = y + 8f;
        for (int i = 0; i < cats.length; i++) {
            ModuleCategory cat = cats[i];
            boolean sel = cat == selectedCategory;
            int catColor = catColor(i);

            ImGui.setCursorScreenPos(x + 4f, cy);
            ImGui.invisibleButton("##cat_" + cat.name(), SIDEBAR_W - 8f, 26f);
            boolean hov = ImGui.isItemHovered();

            if (ImGui.isItemClicked(ImGuiMouseButton.Left)) {
                if (selectedCategory != cat) {
                    selectedCategory = cat;
                    searchBuf.set("");
                    openModules.clear();
                    scrollTarget = scrollCurrent = 0f;
                }
            }

            if (sel) {
                dl.addRectFilled(x + 4f, cy, x + SIDEBAR_W - 4f, cy + 26f, C_BG_CAT_SEL, 4f);
                dl.addRectFilled(x + 4f, cy + 5f, x + 6f, cy + 21f, catColor, 1f);
            } else if (hov) {
                dl.addRectFilled(x + 4f, cy, x + SIDEBAR_W - 4f, cy + 26f, C_BG_CAT_HOV, 4f);
            }

            int dotColor = sel ? catColor
                    : hov ? color(
                    (catColor >> 16) & 0xFF,
                    (catColor >> 8)  & 0xFF,
                    catColor        & 0xFF,
                    140)
                    : color(40, 40, 56, 255);
            dl.addCircleFilled(x + 16f, cy + 13f, 3.5f, dotColor);

            int textColor = sel ? C_TEXT_PRI : hov ? C_TEXT_SEC : C_TEXT_MUT;
            String label = cat.getName().toLowerCase();
            if (label.length() > 8) label = label.substring(0, 7) + ".";
            dl.addText(x + 26f, cy + 7f, textColor, label);

            cy += 28f;
        }
    }

    // ── Content area ──────────────────────────────────────────────────────────
    private void drawContent(ImVec2 p) {
        float cx = p.x + SIDEBAR_W;
        float cy = p.y + HEADER_H;
        float cw = GUI_W - SIDEBAR_W;
        float ch = GUI_H - HEADER_H;

        ImGui.pushClipRect(cx, cy, cx + cw, cy + ch, true);

        ImGui.setCursorScreenPos(cx, cy + scrollCurrent);
        ImGui.pushStyleColor(ImGuiCol.ChildBg, 0);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 0f, 0f);
        ImGui.beginChild("##content", cw, Math.max(ch, totalContentH + 20f), false,
                ImGuiWindowFlags.NoScrollbar | ImGuiWindowFlags.NoBackground);
        ImGui.popStyleVar();
        ImGui.popStyleColor();

        ImDrawList cdl = ImGui.getWindowDrawList();
        ImVec2 childPos = ImGui.getWindowPos();

        // Grab the BindingService once for keybind lookups this frame
        BindingService bs = Client.getInstance()
                .getBindingRepository()
                .getBindingService();

        String search = searchBuf.get().trim().toLowerCase();
        Collection<Module> modules = Client.getInstance()
                .getModuleRepository()
                .getModulesInCategory(selectedCategory);

        float pad  = 6f;
        float modW = cw - pad * 2f;
        float drawY = 6f;

        for (Module mod : modules) {
            if (!search.isEmpty() && !mod.getName().toLowerCase().contains(search)) continue;

            ImGui.setCursorPos(pad, drawY);
            ImGui.invisibleButton("##mod_" + mod.getName(), modW, MOD_H);

            boolean mHov       = ImGui.isItemHovered();
            boolean leftClick  = ImGui.isItemClicked(ImGuiMouseButton.Left);
            boolean rightClick = ImGui.isItemClicked(ImGuiMouseButton.Right);
            boolean midClick   = ImGui.isItemClicked(ImGuiMouseButton.Middle);

            if (leftClick)  mod.setEnabled(!mod.isEnabled());

            if (rightClick && !mod.getProperties().isEmpty()) {
                String key = mod.getName();
                if (openModules.contains(key)) openModules.remove(key);
                else openModules.add(key);
            }

            // Middle-click → start listening for a new keybind
            if (midClick) {
                listeningModule = (listeningModule == mod) ? null : mod;
            }

            int rowBg = mod.isEnabled() ? C_BG_MOD_ON : mHov ? C_BG_MOD_HOV : C_BG_MOD;
            float ax  = childPos.x + pad;
            float ay  = childPos.y + drawY;

            cdl.addRectFilled(ax, ay, ax + modW, ay + MOD_H, rowBg, 4f);

            int catIdx = catIndex(mod);
            int catCol = catColor(catIdx);
            if (mod.isEnabled()) {
                cdl.addRectFilled(ax, ay + 5f, ax + 2f, ay + MOD_H - 5f, catCol, 1f);
            }

            int dotColor = mod.isEnabled() ? catCol : color(36, 36, 52, 255);
            cdl.addCircleFilled(ax + 14f, ay + MOD_H / 2f, 3.5f, dotColor);

            int nameColor = (mod.isEnabled() || mHov) ? C_TEXT_PRI : C_TEXT_SEC;
            cdl.addText(ax + 26f, ay + MOD_H / 2f - 5f, nameColor, mod.getName());

            // ── Keybind display ────────────────────────────────────────────
            float rightX = ax + modW - 6f;

            if (listeningModule == mod) {
                // Actively waiting for a key — show [?] in accent colour
                String kb = "[?]";
                float kbW = kb.length() * 6f;
                rightX -= kbW;
                cdl.addText(rightX, ay + MOD_H / 2f - 5f, C_ACCENT, kb);
            } else {
                // Look up the current binding from BindingService
                Optional<com.ibm.icu.impl.Pair<Integer, dev.dv4dclient.client.module.binding.type.InputType>>
                        binding = bs.getKey(mod);

                if (binding.isPresent()) {
                    int keyCode = binding.get().first;
                    String kbName = GLFW.glfwGetKeyName(keyCode, 0);
                    if (kbName == null) kbName = "KEY_" + keyCode;
                    String kb = "[" + kbName.toUpperCase() + "]";
                    float kbW = kb.length() * 6f;
                    rightX -= kbW;
                    cdl.addText(rightX, ay + MOD_H / 2f - 5f, C_TEXT_MUT, kb);
                }
            }

            // Arrow indicator (has settings)
            boolean isOpen = openModules.contains(mod.getName());
            if (!mod.getProperties().isEmpty()) {
                String arrow = isOpen ? "▾" : "▸";
                cdl.addText(rightX - 12f, ay + MOD_H / 2f - 5f, C_TEXT_MUT, arrow);
            }

            drawY += MOD_H + 3f;

            // ── Settings panel ─────────────────────────────────────────────
            if (isOpen && !mod.getProperties().isEmpty()) {
                for (Property<?> property : mod.getProperties()) {
                    drawY = drawProperty(cdl, childPos, property, mod.getName(), pad, modW, drawY);
                }
                float sepY = childPos.y + drawY;
                cdl.addLine(childPos.x + pad + SET_INDENT, sepY,
                        childPos.x + pad + modW, sepY, C_BORDER, 1f);
                drawY += 4f;
            }
        }

        totalContentH = drawY + 8f;
        ImGui.endChild();
        ImGui.popClipRect();
    }

    // ── Property dispatcher ───────────────────────────────────────────────────
    private float drawProperty(ImDrawList dl, ImVec2 origin, Property<?> property,
                               String modKey, float pad, float modW, float drawY) {
        return switch (property) {
            case BooleanProperty b -> drawBooleanProperty(dl, origin, b,  modKey, pad, modW, drawY);
            case NumberProperty  n -> drawNumberProperty (dl, origin, n,  modKey, pad, modW, drawY);
            case ModeProperty<?> m -> drawModeProperty   (dl, origin, m,  modKey, pad, modW, drawY);
            case GroupProperty   g -> drawGroupProperty  (dl, origin, g,  modKey, pad, modW, drawY);
            case ColorProperty   c -> drawColorProperty  (dl, origin, c,  modKey, pad, modW, drawY);
            default                -> drawY;
        };
    }

    // ── Boolean ───────────────────────────────────────────────────────────────
    private float drawBooleanProperty(ImDrawList dl, ImVec2 origin, BooleanProperty prop,
                                      String modKey, float pad, float modW, float drawY) {
        float sx = pad + SET_INDENT;
        float sw = modW - SET_INDENT;
        float ax = origin.x + sx;
        float ay = origin.y + drawY;

        ImGui.setCursorPos(sx, drawY);
        ImGui.invisibleButton("##bool_" + modKey + prop.getName(), sw, SET_H);
        boolean hov = ImGui.isItemHovered();
        if (ImGui.isItemClicked()) prop.setValue(!prop.getValue());

        dl.addRectFilled(ax, ay, ax + sw, ay + SET_H, hov ? C_BG_SET_HOV : C_BG_SET, 3f);
        dl.addText(ax + 6f, ay + SET_H / 2f - 5f, hov ? C_TEXT_PRI : C_TEXT_SEC, prop.getName());

        boolean val  = prop.getValue();
        float pillX  = ax + sw - 30f;
        float pillY  = ay + SET_H / 2f - 5f;
        dl.addRectFilled(pillX, pillY, pillX + 24f, pillY + 10f, val ? C_ACCENT_DIM : C_SLIDER_BG, 5f);
        float knobX = val ? pillX + 15f : pillX + 1f;
        dl.addRectFilled(knobX, pillY + 1f, knobX + 8f, pillY + 9f, val ? C_ACCENT_HOV : C_TEXT_SEC, 4f);

        return drawY + SET_H + 2f;
    }

    // ── Number ────────────────────────────────────────────────────────────────
    private float drawNumberProperty(ImDrawList dl, ImVec2 origin, NumberProperty prop,
                                     String modKey, float pad, float modW, float drawY) {
        float sx = pad + SET_INDENT;
        float sw = modW - SET_INDENT;
        float ax = origin.x + sx;
        float ay = origin.y + drawY;

        ImGui.setCursorPos(sx, drawY);
        dl.addRectFilled(ax, ay, ax + sw, ay + SET_SL_H, C_BG_SET, 3f);
        dl.addText(ax + 6f, ay + 4f, C_TEXT_SEC, prop.getName());

        String valStr = String.format("%.2f", prop.getValue().floatValue());
        float valW    = valStr.length() * 6f;
        dl.addText(ax + sw - valW - 4f, ay + 4f, C_TEXT_PRI, valStr);

        float barX = ax + 6f;
        float barY = ay + SET_SL_H - 9f;
        float barW = sw - 12f;
        float minV = prop.getMinValue().floatValue();
        float maxV = prop.getMaxValue().floatValue();
        float pct  = (prop.getValue().floatValue() - minV) / (maxV - minV);

        dl.addRectFilled(barX, barY, barX + barW,       barY + 3f, C_SLIDER_BG, 2f);
        dl.addRectFilled(barX, barY, barX + barW * pct, barY + 3f, C_ACCENT,    2f);
        float thumbX = barX + barW * pct - 3f;
        dl.addRectFilled(thumbX, barY - 2f, thumbX + 6f, barY + 5f, C_ACCENT_HOV, 3f);

        final float[] value = { prop.getValue().floatValue() };
        ImGui.setCursorPos(sx + 4f, drawY + SET_SL_H - 12f);
        ImGui.pushStyleColor(ImGuiCol.SliderGrab,       0);
        ImGui.pushStyleColor(ImGuiCol.SliderGrabActive, 0);
        ImGui.pushStyleColor(ImGuiCol.FrameBg,          0);
        ImGui.pushStyleColor(ImGuiCol.FrameBgHovered,   0);
        ImGui.pushStyleColor(ImGuiCol.FrameBgActive,    0);
        ImGui.pushStyleVar(ImGuiStyleVar.GrabMinSize,  1f);
        ImGui.pushStyleVar(ImGuiStyleVar.FramePadding, 0f, 0f);
        ImGui.setNextItemWidth(sw - 8f);

        if (ImGui.sliderFloat("##sl_" + modKey + prop.getName(), value, minV, maxV, "")) {
            float step = prop.getIncrement().floatValue();
            prop.setValue((double)(Math.round(value[0] / step) * step));
        }

        ImGui.popStyleVar(2);
        ImGui.popStyleColor(5);

        return drawY + SET_SL_H + 2f;
    }

    // ── Mode ──────────────────────────────────────────────────────────────────
    private <T extends Enum<T>> float drawModeProperty(ImDrawList dl, ImVec2 origin,
                                                       ModeProperty<T> prop,
                                                       String modKey, float pad, float modW, float drawY) {
        float sx = pad + SET_INDENT;
        float sw = modW - SET_INDENT;
        float ax = origin.x + sx;
        float ay = origin.y + drawY;

        ImGui.setCursorPos(sx, drawY);
        ImGui.invisibleButton("##mode_" + modKey + prop.getName(), sw, SET_H);
        boolean hov = ImGui.isItemHovered();

        if (ImGui.isItemClicked(ImGuiMouseButton.Left)) {
            T[] vals = prop.getValues();
            prop.setValueOrdinal((prop.getValue().ordinal() + 1) % vals.length);
        }
        if (ImGui.isItemClicked(ImGuiMouseButton.Right)) {
            T[] vals = prop.getValues();
            prop.setValueOrdinal((prop.getValue().ordinal() - 1 + vals.length) % vals.length);
        }

        dl.addRectFilled(ax, ay, ax + sw, ay + SET_H, hov ? C_BG_SET_HOV : C_BG_SET, 3f);
        dl.addText(ax + 6f, ay + 4f, C_TEXT_SEC, prop.getName());

        String enumVal = prop.getValue().toString().replace("_", " ");
        dl.addText(ax + 6f, ay + SET_H - 11f, hov ? C_TEXT_PRI : C_TEXT_SEC, enumVal);
        dl.addText(ax + sw - 12f, ay + SET_H / 2f - 5f, C_TEXT_MUT, "◄►");

        return drawY + SET_H + 2f;
    }

    // ── Group ─────────────────────────────────────────────────────────────────
    private float drawGroupProperty(ImDrawList dl, ImVec2 origin, GroupProperty group,
                                    String modKey, float pad, float modW, float drawY) {
        if (group.enabledSupplier != null && !group.enabledSupplier.getAsBoolean()) return drawY;

        float sx = pad + SET_INDENT;
        float sw = modW - SET_INDENT;
        float ax = origin.x + sx;
        float ay = origin.y + drawY;

        String groupKey = modKey + "." + group.getName();
        boolean isOpen  = openModules.contains(groupKey);

        ImGui.setCursorPos(sx, drawY);
        ImGui.invisibleButton("##grp_" + groupKey, sw, SET_H);
        boolean hov = ImGui.isItemHovered();
        if (ImGui.isItemClicked()) {
            if (isOpen) openModules.remove(groupKey);
            else        openModules.add(groupKey);
        }

        dl.addRectFilled(ax, ay, ax + sw, ay + SET_H, color(12, 12, 20, 245), 0f);
        dl.addLine(ax, ay + SET_H - 1f, ax + sw, ay + SET_H - 1f, C_BORDER, 1f);

        float labelW = group.getName().length() * 6f;
        dl.addText(ax + sw / 2f - labelW / 2f, ay + SET_H / 2f - 5f,
                hov ? C_TEXT_PRI : C_TEXT_SEC, group.getName());
        dl.addText(ax + sw - 10f, ay + SET_H / 2f - 5f, C_TEXT_MUT, isOpen ? "▾" : "▸");

        drawY += SET_H + 2f;

        if (isOpen) {
            for (Property<?> child : group.getProperties()) {
                drawY = drawProperty(dl, origin, child, groupKey, pad + SET_INDENT, modW - SET_INDENT, drawY);
            }
        }

        return drawY;
    }

    // ── Color ─────────────────────────────────────────────────────────────────
    private float drawColorProperty(ImDrawList dl, ImVec2 origin, ColorProperty prop,
                                    String modKey, float pad, float modW, float drawY) {
        float sx = pad + SET_INDENT;
        float sw = modW - SET_INDENT;
        float ax = origin.x + sx;
        float ay = origin.y + drawY;

        ImGui.setCursorPos(sx, drawY);
        dl.addRectFilled(ax, ay, ax + sw, ay + SET_H, C_BG_SET, 3f);

        int colorValue = prop.getValue();
        float[] colorArray = {
                ((colorValue >> 16) & 0xFF) / 255.0f,
                ((colorValue >>  8) & 0xFF) / 255.0f,
                (colorValue         & 0xFF) / 255.0f,
                ((colorValue >> 24) & 0xFF) / 255.0f
        };

        dl.addText(ax + 6f, ay + SET_H / 2f - 5f, C_TEXT_SEC, prop.getName());

        float swX = ax + sw - 20f;
        float swY = ay + SET_H / 2f - 5f;
        int swatchColor = color(
                (int)(colorArray[0] * 255),
                (int)(colorArray[1] * 255),
                (int)(colorArray[2] * 255),
                (int)(colorArray[3] * 255)
        );
        dl.addRectFilled(swX, swY, swX + 14f, swY + 10f, swatchColor, 3f);
        dl.addRect(swX, swY, swX + 14f, swY + 10f, C_BORDER, 2f, 0, 1f);

        drawY += SET_H + 2f;

        ImGui.setCursorPos(sx, drawY);
        ImGui.pushStyleVar(ImGuiStyleVar.FrameRounding, 4f);
        ImGui.setNextItemWidth(sw);

        if (ImGui.colorEdit4(
                "##col_" + modKey + prop.getName(), colorArray,
                ImGuiColorEditFlags.AlphaPreview | ImGuiColorEditFlags.NoLabel
                        | ImGuiColorEditFlags.NoBorder)) {
            int newColor = ((int)(colorArray[3] * 255) << 24)
                    | ((int)(colorArray[0] * 255) << 16)
                    | ((int)(colorArray[1] * 255) <<  8)
                    |  (int)(colorArray[2] * 255);
            prop.setValue(newColor);
            float[] hsb = Color.RGBtoHSB(
                    (int)(colorArray[0] * 255),
                    (int)(colorArray[1] * 255),
                    (int)(colorArray[2] * 255), null
            );
            prop.setHue(hsb[0]);
            prop.setSaturation(hsb[1]);
            prop.setBrightness(hsb[2]);
        }

        ImGui.popStyleVar();
        return ImGui.getCursorPosY() + 2f;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static int color(int r, int g, int b, int a) {
        return ImColor.rgba(r, g, b, a);
    }

    private int catIndex(Module mod) {
        ModuleCategory[] cats = ModuleCategory.values();
        for (int i = 0; i < cats.length; i++) {
            if (mod.getCategory() == cats[i]) return i;
        }
        return 0;
    }

    private int catColor(int idx) {
        return CAT_COLORS[idx % CAT_COLORS.length];
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}