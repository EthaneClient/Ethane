// File: CompactClickGUI.java

package dev.ethane.click.compact;

import dev.aether.MgfxQueueRenderer;
import dev.aether.builders.Msdf;
import dev.aether.builders.Rectangle;
import dev.aether.builders.paint.MgfxPaint;
import dev.aether.font.MgfxFont;
import dev.aether.font.MgfxFontRepository;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.click.compact.components.CompactCategoryComponent;
import dev.ethane.click.compact.components.CompactModuleComponent;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.render.ClickGUIModule;
import dev.ethane.feature.module.defined.render.InterfaceModule;
import dev.ethane.utils.render.animation.Animation;
import dev.ethane.utils.render.animation.DecelerateAnimation;
import dev.ethane.utils.render.animation.Direction;
import lombok.Getter;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CompactClickGUI — a Kirk-inspired compact sidebar GUI built on Ethane's MGFX rendering stack.
 *
 * <pre>
 * Layout:
 *   ┌─────────────────────────────────────────────────┐
 *   │  HEADER  (title + search)                       │
 *   ├──────────┬──────────────────────────────────────┤
 *   │ SIDEBAR  │  CONTENT (scrollable module list)    │
 *   │ categories│                                     │
 *   └──────────┴──────────────────────────────────────┘
 * </pre>
 *
 * Open/close animation mirrors DropdownClickGUI: OUT_QUART open, IN_BACK close.
 */
public class CompactClickGUI extends class_437 {

    // ── Layout ────────────────────────────────────────────────────────────────
    public static final float GUI_W     = 480;
    public static final float GUI_H     = 310;
    public static final float SIDEBAR_W = 90;
    public static final float HEADER_H  = 46;
    public static final float SEARCH_H  = 13;
    public static final float SEARCH_Y  = 28;

    // ── Colours ───────────────────────────────────────────────────────────────
    // Shared palette — consumed by CompactModuleComponent and CompactCategoryComponent.
    public static final int BG         = 0xFF181818;
    public static final int BG_SIDE    = 0xFF101010;
    public static final int BG_MOD     = 0xFF1E1E1E;
    public static final int BG_MOD_ON  = 0xFF252530;
    public static final int BG_MOD_HOV = 0xFF232323;
    public static final int BORDER_COL = 0xFF2A2A2A;
    public static final int TEXT_PRI   = 0xFFEBEBF2;
    public static final int TEXT_SEC   = 0xFF969696;
    public static final int TEXT_MUT   = 0xFF5A5A6C;
    public static final int SLIDER_BG  = 0xFF242430;

    // ── State ─────────────────────────────────────────────────────────────────
    private float guiX, guiY;
    private boolean draggingWindow;
    private float dragOffX, dragOffY;

    @Getter
    private ModuleCategory selectedCategory = ModuleCategory.COMBAT;
    private final List<CompactCategoryComponent> sidebarEntries = new ArrayList<>();
    private CompactModuleComponent hoveredModule = null;

    private float scrollTarget  = 0;
    private float scrollCurrent = 0;

    // Search state — typed via keyPressed (method_25404), same approach as the rest
    // of the codebase which does not override charTyped on class_437.
    private String  searchText  = "";
    private boolean searchFocus = false;

    // Open/close animation (overall GUI scale-in)
    private final Animation openAnimation = new DecelerateAnimation(350, 1.0, Direction.FORWARDS);
    private boolean closing     = false;
    private boolean initialized = false;

    // Font handles
    private MgfxFont fontTitle;
    private MgfxFont fontSm;

    // Module component cache
    private final Map<Module, CompactModuleComponent> moduleComponentCache = new LinkedHashMap<>();

    public CompactClickGUI() {
        super(class_2561.method_43473());
    }

    // ── Init ──────────────────────────────────────────────────────────────────
    @Override
    protected void method_25426() {
        initialized  = true;
        closing      = false;
        sidebarEntries.clear();
        scrollTarget = scrollCurrent = 0;
        searchText   = "";
        searchFocus  = false;

        fontTitle = MgfxFontRepository.fetch("product_sans_bold", 9.0F);
        fontSm    = MgfxFontRepository.fetch("product_sans_bold", 6.5F);

        if (guiX == 0 && guiY == 0) {
            guiX = field_22789 / 2f - GUI_W / 2f;
            guiY = field_22790 / 2f - GUI_H / 2f;
        }

        for (ModuleCategory cat : ModuleCategory.values()) {
            sidebarEntries.add(new CompactCategoryComponent(cat, this));
        }

        openAnimation.setDirection(Direction.FORWARDS);
        openAnimation.jumpToEnd();
    }

    // ── Render ────────────────────────────────────────────────────────────────
    @Override
    public void method_25394(@NonNull class_332 guiGraphics, int mouseX, int mouseY, float delta) {
        if (!initialized || sidebarEntries.isEmpty()) method_25426();
        
        // Ensure we don't process tooltips if we're just drawing for bloom
        if (!ClickGUIModule.drawingBloom) {
            // Placeholder for future tooltip clearing if needed
        }

        MgfxQueueRenderer.request(() -> renderInternal(mouseX, mouseY));
        MgfxQueueRenderer.flush();
    }

    @Override
    public void method_25420(@NonNull class_332 guiGraphics, int i, int j, float f) {
        // Dim the background
        guiGraphics.method_25294(0, 0, field_22789, field_22790, 0x70000000);
    }

    private void renderInternal(int mouseX, int mouseY) {
        openAnimation.setDirection(closing ? Direction.BACKWARDS : Direction.FORWARDS);

        if (closing && (openAnimation.finished(Direction.BACKWARDS) || openAnimation.getOutput() <= 0.01)) {
            field_22787.method_1507(null);
            Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class).setEnabled(false);
            return;
        }

        MgfxContext ctx = Ethane.getInstance().getRenderer().getContext();
        float scale     = openAnimation.getOutput().floatValue();
        if (scale <= 0f) return;

        if (draggingWindow) {
            guiX = Math.max(0, Math.min(field_22789 - GUI_W, mouseX + dragOffX));
            guiY = Math.max(0, Math.min(field_22790 - GUI_H, mouseY + dragOffY));
        }

        scrollCurrent += (scrollTarget - scrollCurrent) * 0.18f;
        if (Math.abs(scrollTarget - scrollCurrent) < 0.05f) scrollCurrent = scrollTarget;

        float gs = ctx.getScale();

        ctx.push();
        ctx.translate((guiX + GUI_W / 2f) * gs, (guiY + GUI_H / 2f) * gs);
        ctx.scale(scale);
        ctx.translate(-(guiX + GUI_W / 2f) * gs, -(guiY + GUI_H / 2f) * gs);

        // Outer glow / Shadow
        int primaryRgb = getPrimaryRgb();
        int glowAlpha  = (int) (40 * scale);
        int glowColor  = (glowAlpha << 24) | (primaryRgb & 0x00FFFFFF);
        
        // Soft drop shadow
        ctx.drawRectangle(Rectangle.builder()
                .xywh(guiX + 4, guiY + 4, GUI_W, GUI_H)
                .radius(10f)
                .color(0x80000000));

        for (int ring = 4; ring >= 1; ring--) {
            float off = ring * 1.5f;
            ctx.drawRectangle(Rectangle.builder()
                    .xywh(guiX - off, guiY - off, GUI_W + off * 2, GUI_H + off * 2)
                    .radius(9f + ring)
                    .color(glowColor));
        }

        ctx.drawRectangle(Rectangle.builder()
                .xywh(guiX, guiY, GUI_W, GUI_H)
                .radius(9f)
                .color(BG));

        drawHeader(ctx, mouseX, mouseY);
        drawSidebar(ctx, mouseX, mouseY);
        drawContent(ctx, mouseX, mouseY);

        ctx.pop();
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private void drawHeader(MgfxContext ctx, int mouseX, int mouseY) {
        float x = guiX, y = guiY;

        ctx.drawRectangle(Rectangle.builder()
                .xywh(x, y, GUI_W, HEADER_H)
                .radius(9f, 9f, 0f, 0f)
                .paint(MgfxPaint.builder().verticalGradient(0xFF151515, 0xFF101010)));

        ctx.drawRectangle(Rectangle.builder()
                .xywh(x, y + HEADER_H - 0.5f, GUI_W, 0.5f)
                .color(BORDER_COL));

        int primaryRgb = getPrimaryRgb();
        ctx.drawRectangle(Rectangle.builder()
                .xywh(x, y, GUI_W * 0.55f, 1.5f)
                .paint(MgfxPaint.builder().horizontalGradient(primaryRgb, 0x00000000)));

        ctx.drawFont(Msdf.builder()
                .font(fontTitle.getFont())
                .text("ethane")
                .xy(x + 11, y + 8)
                .size(fontTitle.getSize())
                .color(TEXT_PRI));

        float titleW = fontTitle.getFont().width("ethane", fontTitle.getSize());
        ctx.drawFont(Msdf.builder()
                .font(fontSm.getFont())
                .text("compact")
                .xy(x + 11 + titleW + 5, y + 11)
                .size(fontSm.getSize())
                .color(primaryRgb));

        // Search bar
        float sx = x + 10, sy = y + SEARCH_Y, sw = GUI_W - 20;
        boolean searchHovered = mouseX >= sx && mouseX < sx + sw
                && mouseY >= sy && mouseY < sy + SEARCH_H;
        ctx.drawRectangle(Rectangle.builder()
                .xywh(sx, sy, sw, SEARCH_H)
                .radius(4.5f)
                .color(searchHovered ? 0xFF1E1E2E : 0xFF191928));

        if (searchFocus) {
            ctx.drawRectangle(Rectangle.builder()
                    .xywh(sx, sy, 1.5f, SEARCH_H)
                    .color(primaryRgb));
        }

        // Placeholder
        if (searchText.isEmpty()) {
            ctx.drawFont(Msdf.builder()
                    .font(fontSm.getFont())
                    .text("search")
                    .xy(sx + 5, sy + 2.5f)
                    .size(fontSm.getSize())
                    .color(TEXT_MUT));
        }

        if (!searchText.isEmpty() || searchFocus) {
            String cursor  = (searchFocus && (System.currentTimeMillis() / 530) % 2 == 0) ? "|" : "";
            String display = searchText + cursor;
            ctx.startScissor(sx + 5, sy, sw - 10, SEARCH_H);
            ctx.drawFont(Msdf.builder()
                    .font(fontSm.getFont())
                    .text(display)
                    .xy(sx + 5, sy + 2.5f)
                    .size(fontSm.getSize())
                    .color(TEXT_PRI));
            ctx.endScissor();
        }
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private void drawSidebar(MgfxContext ctx, int mouseX, int mouseY) {
        float x = guiX, y = guiY + HEADER_H;
        float h = GUI_H - HEADER_H;

        ctx.drawRectangle(Rectangle.builder()
                .xywh(x, y, SIDEBAR_W, h)
                .color(BG_SIDE)
                .radius(0f, 0f, 0f, 9f));

        ctx.drawRectangle(Rectangle.builder()
                .xywh(x + SIDEBAR_W - 0.5f, y, 0.5f, h)
                .color(BORDER_COL));

        float drawY = y + 8f;
        for (CompactCategoryComponent entry : sidebarEntries) {
            entry.render(ctx, x, drawY, SIDEBAR_W, mouseX, mouseY);
            drawY += entry.getHeight() + 2f;
        }
    }

    // ── Content ───────────────────────────────────────────────────────────────
    private void drawContent(MgfxContext ctx, int mouseX, int mouseY) {
        float cx = guiX + SIDEBAR_W;
        float cy = guiY + HEADER_H;
        float cw = GUI_W - SIDEBAR_W;
        float ch = GUI_H - HEADER_H;

        hoveredModule = null;

        ctx.startScissor(cx, cy, cw, ch);
        ctx.push();

        final float pad  = 6f;
        final float modW = cw - pad * 2;
        float drawY      = cy + 6f + scrollCurrent;

        // getModulesInCategory returns Collection — copy into List explicitly.
        List<Module> modules;
        if (searchText.isEmpty()) {
            modules = new ArrayList<>(
                    Ethane.getInstance().getModuleRepository().getModulesInCategory(selectedCategory));
        } else {
            String query = searchText.toLowerCase();
            modules = Ethane.getInstance().getModuleRepository().getModules().stream()
                    .filter(m -> m.getName().toLowerCase().contains(query))
                    .toList();
        }

        for (Module mod : modules) {
            CompactModuleComponent comp = getOrCreateModuleComponent(mod);
            float compHeight = comp.getTotalHeight();

            if (drawY + compHeight > cy && drawY < cy + ch) {
                comp.setBounds(cx + pad, drawY, modW, CompactModuleComponent.MOD_H);
                comp.render(ctx, mouseX, mouseY);
                if (comp.isHovered(mouseX, mouseY)) hoveredModule = comp;
            }

            drawY += compHeight + 3f;
        }

        float totalH    = drawY - (cy + 6f + scrollCurrent);
        float minScroll = Math.min(0f, -(totalH - ch + 12f));
        scrollTarget  = Math.max(minScroll, Math.min(0, scrollTarget));
        scrollCurrent = Math.max(minScroll, Math.min(0, scrollCurrent));

        ctx.pop();
        ctx.endScissor();
    }

    private CompactModuleComponent getOrCreateModuleComponent(Module mod) {
        return moduleComponentCache.computeIfAbsent(mod, CompactModuleComponent::new);
    }

    // ── Selected category ─────────────────────────────────────────────────────
    public void selectCategory(ModuleCategory cat) {
        if (selectedCategory != cat) {
            selectedCategory = cat;
            scrollTarget     = 0;
            scrollCurrent    = 0;
        }
    }

    // ── Close ─────────────────────────────────────────────────────────────────
    public void exit() {
        if (!closing) {
            closing = true;
            openAnimation.setDuration(250L);
            openAnimation.setDirection(Direction.BACKWARDS);
        }
    }

    // ── Input — keyPressed ────────────────────────────────────────────────────
    //
    // charTyped is not overridden here — DropdownClickGUI (the reference implementation
    // on the same class_437 superclass) does not override it either, confirming the
    // method does not exist under a stable intermediary name in this mapping set.
    // All text input is handled here via key codes instead.
    //
    // Printable ASCII range (32–126): append to searchText directly.
    // For full Unicode support, expose a public append(char) method and call it from
    // a Mixin on the Screen charTyped event if needed in future.
    @Override
    public boolean method_25404(class_11908 event) {
        int key = event.comp_4795();

        switch (key) {
            case 256 -> {
                // ESC: close GUI (or force-disable if already animating out)
                if (!closing) {
                    exit();
                } else {
                    Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class).setEnabled(false);
                }
                return true;
            }
            case 259 -> {
                // BACKSPACE
                if (searchFocus && !searchText.isEmpty()) {
                    searchText = searchText.substring(0, searchText.length() - 1);
                    scrollTarget = 0;
                    return true;
                }
            }
            default -> {
                // Append printable characters to the search bar when focused.
                // key codes 32–96 map 1:1 to ASCII for standard keyboard input.
                if (searchFocus && key >= 32 && key <= 126 && searchText.length() < 50) {
                    boolean shift = (event.comp_4796() & 1) != 0; // GLFW_MOD_SHIFT = 0x1
                    char ch = resolveKeyChar(key, shift);
                    if (ch != 0) {
                        searchText += ch;
                        scrollTarget = 0;
                        return true;
                    }
                }
            }
        }

        return super.method_25404(event);
    }

    /**
     * Maps a GLFW key code to its printable character, respecting shift.
     * Handles A–Z, 0–9, and common symbols. Returns 0 for unhandled keys.
     */
    private static char resolveKeyChar(int key, boolean shift) {
        // A–Z (GLFW key codes 65–90 = uppercase letters)
        if (key >= 65 && key <= 90) {
            return shift ? (char) key : (char) (key + 32);
        }
        // 0–9 (GLFW key codes 48–57)
        if (key >= 48 && key <= 57) {
            if (!shift) return (char) key;
            // Shifted number row (US layout)
            return switch (key) {
                case 48 -> ')'; case 49 -> '!'; case 50 -> '@'; case 51 -> '#';
                case 52 -> '$'; case 53 -> '%'; case 54 -> '^'; case 55 -> '&';
                case 56 -> '*'; case 57 -> '('; default -> 0;
            };
        }
        // Common symbols
        return switch (key) {
            case 32  -> ' ';
            case 45  -> shift ? '_' : '-';
            case 61  -> shift ? '+' : '=';
            case 91  -> shift ? '{' : '[';
            case 93  -> shift ? '}' : ']';
            case 59  -> shift ? ':' : ';';
            case 39  -> shift ? '"' : '\'';
            case 44  -> shift ? '<' : ',';
            case 46  -> shift ? '>' : '.';
            case 47  -> shift ? '?' : '/';
            case 96  -> shift ? '~' : '`';
            case 92  -> shift ? '|' : '\\';
            default  -> 0;
        };
    }

    // ── Input — mouse buttons ─────────────────────────────────────────────────
    @Override
    public boolean method_25402(@NonNull class_11909 event, boolean bl) {
        double mx = event.comp_4798(), my = event.comp_4799();

        // Search bar click — focus / unfocus
        float sx = guiX + 10, sy = guiY + SEARCH_Y, sw = GUI_W - 20;
        if (mx >= sx && mx < sx + sw && my >= sy && my < sy + SEARCH_H) {
            searchFocus = true;
            return true;
        }
        searchFocus = false;

        // Header drag
        if (event.method_74245() == 0
                && mx >= guiX && mx < guiX + GUI_W
                && my >= guiY && my < guiY + HEADER_H) {
            draggingWindow = true;
            dragOffX = (float) (guiX - mx);
            dragOffY = (float) (guiY - my);
            return true;
        }

        // Sidebar category selection
        float catY = guiY + HEADER_H + 8f;
        for (CompactCategoryComponent entry : sidebarEntries) {
            if (mx >= guiX && mx < guiX + SIDEBAR_W
                    && my >= catY && my < catY + entry.getHeight()) {
                selectCategory(entry.getCategory());
                return true;
            }
            catY += entry.getHeight() + 2f;
        }

        // Module area
        if (hoveredModule != null) {
            hoveredModule.mouseClicked(event);
        }

        return super.method_25402(event, bl);
    }

    @Override
    public boolean method_25406(@NonNull class_11909 event) {
        draggingWindow = false;
        for (CompactModuleComponent comp : moduleComponentCache.values()) {
            comp.mouseReleased(event);
        }
        return super.method_25406(event);
    }

    // ── Misc ──────────────────────────────────────────────────────────────────
    @Override
    public boolean method_25421() {
        return false;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Returns the current primary accent colour from InterfaceModule. */
    private int getPrimaryRgb() {
        return Ethane.getInstance().getModuleRepository()
                .getModule(InterfaceModule.class)
                .primaryColorProperty.getValue().getRGB();
    }
}