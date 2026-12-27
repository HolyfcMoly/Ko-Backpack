package com.backpacked.client.gui;

import com.backpacked.Constants;
import com.backpacked.common.backpack.Backpack;
import com.backpacked.util.Utils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** The look of the backpack menus. The sprites and the colours come from tools/menus.js */
public final class MenuFrame
{
    public static final Identifier DEFAULT = Utils.id(Backpack.FRAME_PREFIX + "default");
    private static final Style DEFAULT_STYLE = new Style("default", 0xFF61503D, 0xFFE0CDB7);
    private static final Map<Identifier, Style> STYLES = new HashMap<>();
    private static final Map<Identifier, Identifier> SPRITES = new HashMap<>();
    private static Style current = DEFAULT_STYLE;

    static
    {
        add("new_year", 0xFF35563F, 0xFFE1D5C3);
        add("halloween", 0xFF443350, 0xFFE3C8A3);
        add("chinese_new_year", 0xFF7C241D, 0xFFEBD19F);
        add("sakura", 0xFF6B4034, 0xFFEBCAC5);
        add("end", 0xFF4D335C, 0xFFDBD8AA);
        add("deep_dark", 0xFF264049, 0xFFBFCCC7);
        add("ocean", 0xFF2B6365, 0xFFD5DBBF);
        add("nether", 0xFF522327, 0xFFE1BE98);
        add("copper", 0xFF834A30, 0xFFC5D7C5);
    }

    private MenuFrame() {}

    private static void add(String name, int title, int divider)
    {
        STYLES.put(Utils.id(Backpack.FRAME_PREFIX + name), new Style(name, title, divider));
    }

    /** Sets the frame of everything that is drawn from now on. An unknown frame looks like the default one */
    public static void set(Optional<Identifier> frame)
    {
        set(frame.map(STYLES::get).orElse(DEFAULT_STYLE));
    }

    private static void set(Style style)
    {
        if(current != style)
        {
            current = style;
            SPRITES.clear();
        }
    }

    public static int titleColour()
    {
        return current.title;
    }

    public static int dividerColour()
    {
        return current.divider;
    }

    /** Every frame has its own copy of the menu sprites */
    public static Identifier sprite(Identifier id)
    {
        if(current == DEFAULT_STYLE || !id.getNamespace().equals(Constants.MOD_ID))
            return id;
        String path = id.getPath();
        if(!path.startsWith("backpack/") && !path.equals("augment/menu_background"))
            return id;
        return SPRITES.computeIfAbsent(id, key -> key.withPrefix("theme/" + current.name + "/"));
    }

    /** Draws the decorations around a window. The label is the title above it */
    public static void extractDecorations(GuiGraphicsExtractor extractor, int x, int y, int width, int height, int labelX, int labelY, int labelWidth)
    {
        extractCap(extractor, labelX, labelY, labelWidth);
        extractCap(extractor, x + 1, y, labelX - x - 2);
        extractCap(extractor, labelX + labelWidth + 1, y, x + width - labelX - labelWidth - 2);
        extractDecoration(extractor, "bottom", x + 8, y + height - 12, width - 16, 12);
        extractDecoration(extractor, "bottom_left", x - 6, y + height - 22, 40, 28);
        extractDecoration(extractor, "bottom_right", x + width - 34, y + height - 22, 40, 28);
        extractDecoration(extractor, "centre", x + width / 2 - 16, y + height - 12, 32, 14);
        extractDecoration(extractor, "top_left", x - 6, y - 30, 48, 36);
        extractDecoration(extractor, "top_right", x + width - 42, y - 30, 48, 36);
    }

    /** What lies on the upper edge of a panel, such as snow */
    public static void extractCap(GuiGraphicsExtractor extractor, int x, int y, int width)
    {
        if(width > 10)
        {
            extractDecoration(extractor, "cap", x + 1, y - 4, width - 2, 8);
        }
    }

    private static void extractDecoration(GuiGraphicsExtractor extractor, String name, int x, int y, int width, int height)
    {
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, Utils.id("theme/" + current.name + "/deco/" + name), x, y, width, height);
    }

    /** A small picture of a frame for lists */
    public static void extractIcon(GuiGraphicsExtractor extractor, Identifier frame, int x, int y, int size)
    {
        Style previous = current;
        set(Optional.of(frame));
        extractor.pose().pushMatrix();
        extractor.pose().translate(x, y);
        extractor.pose().scale(0.5F, 0.5F);
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, Utils.id("backpack/background"), 0, 0, size * 2, size * 2);
        extractor.pose().popMatrix();
        set(previous);
    }

    /** The current frame at half the size: 65x58 */
    public static void extractPreview(GuiGraphicsExtractor extractor, int x, int y)
    {
        extractor.pose().pushMatrix();
        extractor.pose().translate(x, y);
        extractor.pose().scale(0.5F, 0.5F);
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, Utils.id("backpack/label"), 31, 3, 68, 21);
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, Utils.id("backpack/checkers"), 36, 10, 58, 5);
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, Utils.id("backpack/background"), 0, 19, 130, 97);
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, Utils.id("backpack/slot"), 11, 30, 108, 72);
        extractDecorations(extractor, 0, 19, 130, 97, 31, 3, 68);
        extractor.pose().popMatrix();
    }

    private record Style(String name, int title, int divider) {}
}
