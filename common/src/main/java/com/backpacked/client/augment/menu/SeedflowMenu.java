// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.augment.menu;

import com.backpacked.client.augment.AugmentHolder;
import com.backpacked.client.augment.AugmentSettingsMenu;
import com.backpacked.client.gui.screen.widget.BackpackButtons;
import com.backpacked.client.gui.screen.widget.Divider;
import com.backpacked.client.gui.screen.widget.ItemGrid;
import com.backpacked.client.gui.screen.widget.TitleWidget;
import com.backpacked.client.gui.screen.widget.popup.PopupMenuHandler;
import com.backpacked.common.augment.impl.SeedflowAugment;
import com.backpacked.util.Utils;
import com.backpacked.client.gui.screen.widget.FrameworkButton;
import com.backpacked.client.gui.screen.widget.FrameworkEditBox;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.chat.Component;

public class SeedflowMenu extends AugmentSettingsMenu
{
    private static final Component OPTIONS_LABEL = Component.translatable("ko_backpacked.gui.options");
    private static final Component SEARCH_HINT = Component.translatable("ko_backpacked.gui.search_hint").withStyle(ChatFormatting.WHITE);
    private static final Component RANDOMISE_SEEDS_LABEL = Component.translatable("augment.ko_backpacked.seedflow.randomize_seeds");
    private static final Component RANDOMISE_SEEDS_TOOLTIP = Component.translatable("augment.ko_backpacked.seedflow.randomize_seeds.tooltip");
    private static final Component USE_FILTERS_LABEL = Component.translatable("augment.ko_backpacked.seedflow.use_filters");
    private static final Component USE_FILTERS_TOOLTIP = Component.translatable("augment.ko_backpacked.seedflow.use_filters.tooltip");

    private static final int MIN_CONTENT_WIDTH = 162;

    private static String lastQuery = "";

    public SeedflowMenu(PopupMenuHandler handler, AugmentHolder<SeedflowAugment> holder)
    {
        super(handler, menu -> {
            LinearLayout layout = LinearLayout.vertical().spacing(2);
            TitleWidget optionsTitle = layout.addChild(new TitleWidget(OPTIONS_LABEL, Minecraft.getInstance().font));
            Divider divider1 = layout.addChild(Divider.horizontal(Math.max(MIN_CONTENT_WIDTH, optionsTitle.getWidth())));
            optionsTitle.setWidth(divider1.getWidth());

            FrameworkButton randomizeBtn = BackpackButtons.onOff(() -> {
                    return holder.get().randomizeSeeds();
                }, newValue -> {
                    holder.update(holder.get().setRandomizeSeeds(newValue));
                })
                .setSize(60, 18).build();
            layout.addChild(createOption(RANDOMISE_SEEDS_LABEL, RANDOMISE_SEEDS_TOOLTIP, randomizeBtn, divider1.getWidth()));

            FrameworkButton useFiltersBtn = BackpackButtons.onOff(() -> {
                    return holder.get().useFilters();
                }, newValue -> {
                    holder.update(holder.get().setUseFilters(newValue));
                })
                .setSize(60, 18).build();
            layout.addChild(createOption(USE_FILTERS_LABEL, USE_FILTERS_TOOLTIP, useFiltersBtn, divider1.getWidth()));

            layout.addChild(Divider.horizontal(MIN_CONTENT_WIDTH));

            ItemGrid<SeedflowAugment> list = ItemGrid.builder(holder::get, holder::update)
                .setWidth(divider1.getWidth())
                .setHeight(64)
                .setInitialQuery(lastQuery)
                .setPredicate(SeedflowAugment.ITEM_PLACES_AGEABLE_CROP)
                .build();
            list.setActive(() -> holder.get().useFilters());

            layout.addChild(FrameworkEditBox.builder()
                .setSize(divider1.getWidth(), 16)
                .setPadding(2, 2)
                .setIcon(Utils.id("backpack/editbox/search"), 12, 12)
                .setInitialText(lastQuery)
                .setHint(SEARCH_HINT)
                .setDependent(() -> holder.get().useFilters())
                .setCallback(s -> {
                    list.setSearchQuery(s);
                    lastQuery = s;
                })
                .setBackground(new WidgetSprites(
                        Utils.id("backpack/editbox/background"),
                        Utils.id("backpack/editbox/background_disabled"),
                        Utils.id("backpack/editbox/background_focused")
                )).build());

            layout.addChild(list);
            return layout;
        });
    }

}
