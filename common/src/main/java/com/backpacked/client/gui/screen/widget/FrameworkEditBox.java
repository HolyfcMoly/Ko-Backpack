// Modified by HolyfcMoly, 2026-12-27. Based on Framework by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.widget;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * An edit box with an icon, which is cleared with a right click.
 */
public final class FrameworkEditBox extends AbstractContainerWidget
{
    private static final int BORDER = 1;
    private static final int ICON_SPACING = 4;

    private final @Nullable Icon icon;
    private final int paddingLeft;
    private final int paddingRight;
    private final WidgetSprites background;
    private final @Nullable Supplier<Boolean> activeSupplier;
    private final EditBox editBox;

    private FrameworkEditBox(Builder builder)
    {
        super(0, 0, builder.width, builder.height, CommonComponents.EMPTY, defaultSettings(0));
        this.icon = builder.icon;
        this.paddingLeft = builder.paddingLeft;
        this.paddingRight = builder.paddingRight;
        this.background = builder.background;
        this.activeSupplier = builder.active;
        this.editBox = new Impl(this);
        this.updateLayout();
        if(builder.maxTextLength != null)
            this.editBox.setMaxLength(builder.maxTextLength);
        this.editBox.setValue(builder.text);
        if(builder.hint != null)
            this.editBox.setHint(builder.hint);
        if(builder.callback != null)
            this.editBox.setResponder(builder.callback); // Add after setting initial text to avoid call
    }

    private void updateLayout()
    {
        int left = BORDER + this.paddingLeft + (this.icon != null ? this.icon.width() + ICON_SPACING : 0);
        this.editBox.setWidth(this.getWidth() - left - this.paddingRight - BORDER);
        this.editBox.setHeight(this.getHeight() - BORDER * 2);
        this.editBox.setPosition(this.getX() + left, this.getY() + BORDER);
    }

    @Override
    public void setX(int x)
    {
        super.setX(x);
        this.updateLayout();
    }

    @Override
    public void setY(int y)
    {
        super.setY(y);
        this.updateLayout();
    }

    @Override
    public void setWidth(int width)
    {
        super.setWidth(width);
        this.updateLayout();
    }

    @Override
    public void setHeight(int height)
    {
        super.setHeight(height);
        this.updateLayout();
    }

    @Override
    public void setSize(int width, int height)
    {
        this.setWidth(width);
        this.setHeight(height);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick)
    {
        if(this.activeSupplier != null)
        {
            this.active = this.activeSupplier.get();
            this.editBox.active = this.active;
        }

        int alpha = ARGB.white(this.editBox.isActive() ? 1.0F : 0.5F);
        Identifier sprite = this.background.get(this.editBox.isActive(), this.editBox.isFocused());
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, this.getX(), this.getY(), this.getWidth(), this.getHeight(), alpha);

        if(this.icon != null)
        {
            int iconY = this.getY() + (this.getHeight() - this.icon.height()) / 2;
            this.icon.draw(extractor, this.getX() + BORDER + this.paddingLeft, iconY, ARGB.white(1.0F), partialTick);
        }
        this.editBox.extractRenderState(extractor, mouseX, mouseY, partialTick);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output)
    {
        this.editBox.updateNarration(output);
    }

    @Override
    public List<? extends GuiEventListener> children()
    {
        return List.of(this.editBox);
    }

    @Override
    public void setFocused(boolean focused)
    {
        super.setFocused(focused);
        this.editBox.setFocused(focused);
    }

    public String getText()
    {
        return this.editBox.getValue();
    }

    @Override
    protected int contentHeight()
    {
        return this.height;
    }

    @Override
    protected double scrollRate()
    {
        return 0;
    }

    public static Builder builder()
    {
        return new Builder();
    }

    public static final class Builder
    {
        private int width = 100;
        private int height = 16;
        private @Nullable Icon icon;
        private int paddingLeft = 4;
        private int paddingRight = 4;
        private WidgetSprites background = new WidgetSprites(
            Identifier.withDefaultNamespace("widget/text_field"),
            Identifier.withDefaultNamespace("widget/text_field_highlighted")
        );
        private String text = "";
        private @Nullable Consumer<String> callback;
        private @Nullable Component hint;
        private @Nullable Supplier<Boolean> active;
        private @Nullable Integer maxTextLength;

        private Builder() {}

        public FrameworkEditBox build()
        {
            return new FrameworkEditBox(this);
        }

        public Builder setWidth(int width)
        {
            this.width = width;
            return this;
        }

        public Builder setHeight(int height)
        {
            this.height = height;
            return this;
        }

        public Builder setSize(int width, int height)
        {
            return this.setWidth(width).setHeight(height);
        }

        public Builder setIcon(Identifier sprite, int width, int height)
        {
            this.icon = Icon.sprite(() -> sprite, width, height);
            return this;
        }

        public Builder setPadding(int left, int right)
        {
            this.paddingLeft = left;
            this.paddingRight = right;
            return this;
        }

        public Builder setBackground(WidgetSprites background)
        {
            this.background = background;
            return this;
        }

        public Builder setInitialText(String text)
        {
            this.text = text;
            return this;
        }

        public Builder setMaxTextLength(int maxTextLength)
        {
            this.maxTextLength = maxTextLength;
            return this;
        }

        public Builder setCallback(Consumer<String> callback)
        {
            this.callback = callback;
            return this;
        }

        public Builder setHint(Component hint)
        {
            this.hint = hint;
            return this;
        }

        public Builder setDependent(Supplier<Boolean> active)
        {
            this.active = active;
            return this;
        }
    }

    /** The text is centered vertically by EditBoxMixin */
    public static final class Impl extends EditBox
    {
        private final FrameworkEditBox parent;

        private Impl(FrameworkEditBox parent)
        {
            super(Minecraft.getInstance().font, 0, 0, CommonComponents.EMPTY);
            this.setBordered(false);
            this.parent = parent;
        }

        @Override
        public boolean isMouseOver(double mouseX, double mouseY)
        {
            return mouseX >= this.parent.getX() && mouseY >= this.parent.getY() && mouseX < this.parent.getX() + this.parent.getWidth() && mouseY < this.parent.getY() + this.parent.getHeight();
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
        {
            if(this.isActive() && event.button() == InputConstants.MOUSE_BUTTON_RIGHT && this.isMouseOver(event.x(), event.y()))
            {
                this.setValue("");
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }
    }
}
