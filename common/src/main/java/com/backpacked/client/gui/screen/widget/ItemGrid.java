// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.widget;

import com.mojang.blaze3d.platform.InputConstants;
import com.google.common.collect.ImmutableList;
import com.backpacked.client.gui.StateSprites;
import com.backpacked.common.FilterableItems;
import com.backpacked.util.ScreenUtil;
import com.backpacked.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class ItemGrid<T extends FilterableItems<T>> extends ObjectSelectionList<ItemGrid.Row<T>>
{
    private static final Identifier LIST_BACKGROUND_SPRITE = Utils.id("backpack/list/background");
    private static final StateSprites ITEM_SPRITES = new StateSprites(
        Utils.id("backpack/list/item"),
        Utils.id("backpack/list/item_hovered"),
        Utils.id("backpack/list/item_selected"),
        Utils.id("backpack/list/item_selected")
    );
    private static final Identifier SCROLLER_SPRITE = Utils.id("backpack/list/scroll_bar");
    private static final Identifier SCROLLER_HOVERED_SPRITE = Utils.id("backpack/list/scroll_bar_hovered");
    private static final Identifier SCROLLER_SELECTED_SPRITE = Utils.id("backpack/list/scroll_bar_selected");
    private static final int BORDER = 1;
    private static final int SCROLLER_WIDTH = 10;
    private static final int MIN_SCROLLER_HEIGHT = 32;

    private final Supplier<T> supplier;
    private final Consumer<T> updater;
    private final int itemSize;
    private final int spacing;
    private final List<Item> items;
    private String searchQuery;
    private boolean selectedOnly;
    private @Nullable ItemStack hoveredStack;
    private @Nullable Supplier<Boolean> activeSupplier;
    private boolean ignoreReposition;

    private ItemGrid(Supplier<T> supplier, Consumer<T> updater, int width, int height, int itemSize, int spacing, String lastQuery, Predicate<Item> predicate)
    {
        super(Minecraft.getInstance(), width, height, 0, itemSize);
        this.supplier = supplier;
        this.updater = updater;
        this.itemSize = itemSize;
        this.spacing = spacing;
        this.items = BuiltInRegistries.ITEM.stream().filter(predicate).collect(ImmutableList.toImmutableList());
        this.searchQuery = lastQuery;
        this.updateList();
    }

    private void updateList()
    {
        String search = this.searchQuery.toLowerCase().trim();
        boolean empty = search.trim().isBlank();
        this.clearEntries();

        // Gather the items that should be visible
        List<Item> visibleItems = new ArrayList<>();
        this.items.forEach(item -> {
            if(item == Items.AIR)
                return;
            if(!this.selectedOnly || this.supplier.get().isFilteringItem(item)) {
                String name = item.components().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY).getString().toLowerCase(Locale.ROOT);
                if(empty || name.contains(search)) {
                    visibleItems.add(item);
                }
            }
        });

        // Sorts all items based on name
        if(!empty)
        {
            visibleItems.sort(Comparator.<Item>comparingInt(item -> {
                String name = item.components().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY).getString().toLowerCase(Locale.ROOT);
                if(name.equals(search)) {
                    return 0;
                } else if(name.startsWith(search)) {
                    return 1;
                }
                return 2;
            }).thenComparing(item -> item.components().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY).getString()));
        }
        else
        {
            visibleItems.sort(Comparator.comparing(item -> item.components().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY).getString()));
        }


        // Pull chunks of items from the list and distribute them into a row item
        int chunkSize = (this.getRowWidth() + this.spacing) / (this.itemSize + this.spacing);
        for(int i = 0; i < Mth.positiveCeilDiv(visibleItems.size(), chunkSize); i++)
        {
            int start = i * chunkSize;
            int end = Math.min(start + chunkSize, visibleItems.size());
            this.addEntry(new Row<>(this, visibleItems.subList(start, end), this.supplier, this.updater));
        }
    }

    public void setSelectedOnly(boolean selectedOnly)
    {
        this.selectedOnly = selectedOnly;
        this.updateList();
        this.refreshScrollAmount();
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick)
    {
        this.hoveredStack = null;
        if(this.activeSupplier != null)
        {
            this.active = this.activeSupplier.get();
        }
        int listWidth = this.getRowRight() + this.inset() - this.getX();
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, LIST_BACKGROUND_SPRITE, this.getX(), this.getY(), listWidth, this.getHeight());
        this.extractListItems(extractor, mouseX, mouseY, partialTick);
        this.extractScrollbar(extractor, mouseX, mouseY);
        if(ScreenUtil.isPointInArea(mouseX, mouseY, this.getX(), this.getY() + BORDER, this.getWidth(), this.getHeight() - BORDER * 2) && this.hoveredStack != null)
        {
            extractor.setTooltipForNextFrame(Minecraft.getInstance().font, this.hoveredStack, mouseX, mouseY);
        }
    }

    @Override
    public void setSelected(@Nullable Row<T> row) {}

    public void setSearchQuery(String searchQuery)
    {
        if(!this.searchQuery.equals(searchQuery))
        {
            this.searchQuery = searchQuery;
            this.updateList();
            this.refreshScrollAmount();
        }
    }

    public void setActive(Supplier<Boolean> activeSupplier)
    {
        this.activeSupplier = activeSupplier;
    }

    // Layout and scrolling

    /** Border and padding of both the list and the scroll bar */
    private int inset()
    {
        return BORDER + this.spacing;
    }

    // Called from AbstractSelectionListMixin
    public int getFirstRowY()
    {
        return this.getY() + this.inset();
    }

    // Called from AbstractSelectionListMixin
    public void repositionRows()
    {
        if(this.ignoreReposition)
            return;

        int nextY = this.getFirstRowY() - (int) this.scrollAmount();
        for(Row<T> row : this.children())
        {
            row.setX(this.getRowLeft());
            row.setY(nextY);
            row.setWidth(this.getRowWidth());
            nextY += row.getHeight() + this.spacing;
        }
    }

    @Override
    public int getNextY()
    {
        return this.getFirstRowY() - (int) this.scrollAmount() + this.children().size() * (this.itemSize + this.spacing);
    }

    @Override
    public void setPosition(int x, int y)
    {
        this.ignoreReposition = true;
        super.setPosition(x, y);
        this.ignoreReposition = false;
        this.repositionRows();
    }

    @Override
    public void setX(int x)
    {
        super.setX(x);
        this.repositionRows();
    }

    @Override
    public void setY(int y)
    {
        super.setY(y);
        this.repositionRows();
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY)
    {
        return mouseY >= this.getY() && mouseY <= this.getY() + this.getHeight() && mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth();
    }

    @Override
    public int getRowWidth()
    {
        return this.getRowRight() - this.getRowLeft();
    }

    @Override
    public int getRowLeft()
    {
        return this.getX() + this.inset();
    }

    @Override
    public int getRowRight()
    {
        return this.scrollBarX() - this.inset() - this.spacing - this.inset();
    }

    @Override
    protected int scrollBarX()
    {
        return this.getX() + this.getWidth() - SCROLLER_WIDTH - this.inset();
    }

    private int getScrollAreaHeight()
    {
        return this.getHeight() - this.inset() * 2;
    }

    private int getScrollerHeight()
    {
        if(this.maxScrollAmount() <= 0)
            return MIN_SCROLLER_HEIGHT;
        int areaHeight = this.getScrollAreaHeight();
        return Mth.clamp((int) (Mth.square(areaHeight) / (float) this.contentHeight()), MIN_SCROLLER_HEIGHT, areaHeight);
    }

    @Override
    public int maxScrollAmount()
    {
        return Math.max(0, this.contentHeight() - this.getScrollAreaHeight());
    }

    @Override
    protected int contentHeight()
    {
        return Math.max(0, this.children().size() * (this.itemSize + this.spacing) - this.spacing);
    }

    @Override
    protected void extractListItems(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick)
    {
        extractor.enableScissor(this.getRowLeft(), this.getY() + BORDER, this.getRowRight(), this.getY() + this.getHeight() - BORDER);
        for(Row<T> row : this.children())
        {
            if(row.getY() + row.getHeight() >= this.getY() && row.getY() <= this.getBottom())
            {
                row.extractContent(extractor, mouseX, mouseY, false, partialTick);
            }
        }
        extractor.disableScissor();
    }

    @Override
    protected void extractScrollbar(GuiGraphicsExtractor extractor, int mouseX, int mouseY)
    {
        int left = this.scrollBarX();
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, LIST_BACKGROUND_SPRITE, left - this.inset(), this.getY(), SCROLLER_WIDTH + this.inset() * 2, this.getHeight());

        int maxScroll = this.maxScrollAmount();
        int height = this.getScrollerHeight();
        int top = (int) (this.getFirstRowY() + (this.getScrollAreaHeight() - height) * (this.scrollAmount() / Math.max(maxScroll, 1)));
        Identifier sprite = SCROLLER_SPRITE;
        if(maxScroll > 0 && this.isActive())
        {
            if(ScreenUtil.isPointInArea(mouseX, mouseY, left, top, SCROLLER_WIDTH, height))
                sprite = SCROLLER_HOVERED_SPRITE;
            else if(this.scrolling)
                sprite = SCROLLER_SELECTED_SPRITE;
        }
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, left, top, SCROLLER_WIDTH, height, ARGB.white(this.active ? 1.0F : 0.5F));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        if(!this.isActive() || !this.isValidClickButton(event.buttonInfo()))
            return false;

        this.updateScrolling(event);
        if(!this.isMouseOver(event.x(), event.y()))
            return false;

        Row<T> row = this.getEntryAtPosition(event.x(), event.y());
        if(row != null && row.mouseClicked(event, doubleClick))
        {
            this.setFocused(row);
            this.setDragging(true);
            return true;
        }
        return this.scrolling;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        this.scrolling = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY)
    {
        if(event.button() == InputConstants.MOUSE_BUTTON_LEFT && this.scrolling)
        {
            double unitsPerScroll = (double) this.maxScrollAmount() / Math.max(1, this.getScrollAreaHeight() - this.getScrollerHeight());
            this.setScrollAmount(this.scrollAmount() + deltaY * unitsPerScroll);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY)
    {
        return this.active && super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    @Override
    public boolean updateScrolling(MouseButtonEvent event)
    {
        this.scrolling = this.scrollable() && event.button() == InputConstants.MOUSE_BUTTON_LEFT && ScreenUtil.isPointInArea((int) event.x(), (int) event.y(), this.scrollBarX(), this.getFirstRowY(), SCROLLER_WIDTH, this.getScrollAreaHeight());
        return this.scrolling;
    }

    protected static final class Row<R extends FilterableItems<R>> extends ObjectSelectionList.Entry<Row<R>>
    {
        private final ItemGrid<R> parent;
        private final List<ItemStack> display;
        private final Supplier<R> supplier;
        private final Consumer<R> updater;

        private Row(ItemGrid<R> parent, List<Item> items, Supplier<R> augment, Consumer<R> updater)
        {
            this.parent = parent;
            this.display = items.stream().map(ItemStack::new).collect(ImmutableList.toImmutableList());
            this.supplier = augment;
            this.updater = updater;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor extractor, int mouseX, int mouseY, boolean hovered, float partialTick)
        {
            int itemSize = this.parent.itemSize;
            int spacing = this.parent.spacing;
            int halfSpacing = spacing / 2;
            boolean active = this.parent.isActive();
            for(int i = 0; i < this.display.size(); i++)
            {
                ItemStack stack = this.display.get(i);
                int offset = i * (itemSize + spacing);
                boolean itemSelected = this.supplier.get().isFilteringItem(stack.getItem());
                boolean itemHovered = active && ScreenUtil.isPointInArea(mouseX, mouseY, this.getX() + offset - halfSpacing, this.getY() - halfSpacing, itemSize + spacing, itemSize + spacing);
                int alpha = ARGB.white(active ? 1.0F : 0.5F);
                extractor.blitSprite(RenderPipelines.GUI_TEXTURED, ITEM_SPRITES.get(itemSelected, itemHovered), this.getX() + offset, this.getY(), itemSize, itemSize, alpha);
                extractor.fakeItem(stack, this.getX() + offset + (itemSize - 16) / 2, this.getY() + (itemSize - 16) / 2);
                if(itemHovered)
                {
                    this.parent.hoveredStack = stack;
                }
            }
        }

        @Override
        public Component getNarration()
        {
            return CommonComponents.EMPTY;
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
        {
            if(event.button() == InputConstants.MOUSE_BUTTON_LEFT)
            {
                int itemSize = this.parent.itemSize;
                int spacing = this.parent.spacing;
                int halfSpacing = spacing / 2;
                R augment = this.supplier.get();
                for(int i = 0; i < this.display.size(); i++)
                {
                    int offset = i * (itemSize + spacing);
                    if(!ScreenUtil.isPointInArea((int) event.x(), (int) event.y(), this.getX() + offset - halfSpacing, this.getY() - halfSpacing, itemSize + spacing, itemSize + spacing))
                        continue;

                    ItemStack stack = this.display.get(i);
                    if(!augment.isFilteringItem(stack.getItem()))
                    {
                        if(!augment.isFilterFull())
                        {
                            this.updater.accept(augment.addItemFilter(stack.getItem()));
                            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                            return true;
                        }
                    }
                    else
                    {
                        this.updater.accept(augment.removeItemFilter(stack.getItem()));
                        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                        return true;
                    }
                }
            }
            return false;
        }
    }

    public static <T extends FilterableItems<T>> Builder<T> builder(Supplier<T> supplier, Consumer<T> updater)
    {
        return new Builder<>(supplier, updater);
    }

    public static class Builder<T extends FilterableItems<T>>
    {
        private final Supplier<T> supplier;
        private final Consumer<T> updater;
        private int width = 64;
        private int height = 64;
        private int itemSize = 18;
        private int spacing = 2;
        private String initialQuery = "";
        private Predicate<Item> predicate = item -> true;

        private Builder(Supplier<T> supplier, Consumer<T> updater)
        {
            this.supplier = supplier;
            this.updater = updater;
        }

        public Builder<T> setWidth(int width)
        {
            this.width = width;
            return this;
        }

        public Builder<T> setHeight(int height)
        {
            this.height = height;
            return this;
        }

        public Builder<T> setItemSize(int itemSize)
        {
            this.itemSize = itemSize;
            return this;
        }

        public Builder<T> setSpacing(int spacing)
        {
            this.spacing = spacing;
            return this;
        }

        public Builder<T> setInitialQuery(String initialQuery)
        {
            this.initialQuery = initialQuery;
            return this;
        }

        public Builder<T> setPredicate(Predicate<Item> predicate)
        {
            this.predicate = predicate;
            return this;
        }

        public ItemGrid<T> build()
        {
            return new ItemGrid<>(this.supplier, this.updater, this.width, this.height, this.itemSize, this.spacing, this.initialQuery, this.predicate);
        }
    }
}
