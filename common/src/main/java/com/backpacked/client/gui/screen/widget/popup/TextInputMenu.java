// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.widget.popup;

import com.backpacked.client.gui.screen.layout.PaddedLinearLayout;
import com.backpacked.client.gui.screen.widget.BackpackButtons;
import com.backpacked.client.gui.screen.widget.Divider;
import com.backpacked.client.gui.screen.widget.TitleWidget;
import com.backpacked.util.Utils;
import com.backpacked.client.gui.screen.widget.FrameworkEditBox;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class TextInputMenu extends PopupMenu
{
    private static final int WIDTH = 160;

    private final PaddedLinearLayout layout = (PaddedLinearLayout) PaddedLinearLayout.vertical().padding(8).spacing(2);

    public TextInputMenu(PopupMenuHandler handler, String initialInput, int maxLength, Consumer<String> onSave)
    {
        super(handler);
        this.setAlignment(Alignment.CENTERED);
        this.setBackground(Utils.id("augment/menu_background"));
        TitleWidget title = new TitleWidget(Component.translatable("ko_backpacked.gui.rename"), Minecraft.getInstance().font);
        title.setWidth(WIDTH);
        this.layout.addChild(title);
        this.layout.addChild(Divider.horizontal(WIDTH));

        FrameworkEditBox editBox = this.layout.addChild(FrameworkEditBox.builder()
            .setSize(WIDTH, 16)
            .setInitialText(initialInput)
            .setMaxTextLength(maxLength)
            .setBackground(new WidgetSprites(
                Utils.id("backpack/editbox/background"),
                Utils.id("backpack/editbox/background_focused")
            )).build()
        );
        this.layout.addChild(BackpackButtons.builder()
            .setSize(64, 18)
            .setLabel(Component.translatable("ko_backpacked.button.save"))
            .setAction(btn -> {
                onSave.accept(editBox.getText());
            }).build(), LayoutSettings::alignHorizontallyRight);
    }

    @Override
    protected Layout layout()
    {
        return this.layout;
    }
}
