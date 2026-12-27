// Modified by HolyfcMoly, 2026-12-27. Based on Framework by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.widget;

import com.mojang.blaze3d.platform.InputConstants;
import com.backpacked.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class FrameworkButton extends AbstractButton
{
    private static final WidgetSprites DEFAULT_SPRITES = new WidgetSprites(
        Identifier.withDefaultNamespace("widget/button"),
        Identifier.withDefaultNamespace("widget/button_disabled"),
        Identifier.withDefaultNamespace("widget/button_highlighted")
    );
    private static final int TOGGLE_SIZE = 6;
    private static final WidgetSprites TOGGLE_SPRITES = new WidgetSprites(
        Utils.id("widget/button/toggle_on"),
        Utils.id("widget/button/toggle_off"),
        Utils.id("widget/button/toggle_on")
    );

    private final Supplier<Component> label;
    private final @Nullable Icon icon;
    private final int spacing;
    private final Map<Integer, Action> actions;
    private final @Nullable Supplier<WidgetSprites> texture;
    private final @Nullable Supplier<Boolean> activeSupplier;
    private final @Nullable Function<FrameworkButton, Tooltip> tooltip;
    private final int tooltipOptions;
    private final ContentRenderer contentRenderer;
    private @Nullable Tooltip currentTooltip;
    private boolean shiftWasDown;

    private FrameworkButton(Builder builder)
    {
        super(builder.x, builder.y, builder.width, builder.height, CommonComponents.EMPTY);
        this.label = builder.label;
        this.icon = builder.icon.apply(this);
        this.spacing = builder.spacing;
        this.actions = builder.actions;
        this.texture = builder.texture;
        this.activeSupplier = builder.active;
        this.tooltip = builder.tooltip;
        this.tooltipOptions = builder.tooltipOptions;
        this.contentRenderer = builder.contentRenderer;
        this.updateActiveState();
        this.rebuildTooltip();
        this.setTooltipDelay(Duration.ofMillis(builder.tooltipDelay));
    }

    @Override
    public Component getMessage()
    {
        return this.label.get();
    }

    @Nullable
    public Icon getIcon()
    {
        return this.icon;
    }

    private void onAction(int button)
    {
        Action action = this.actions.get(button);
        if(action != null)
        {
            action.handler.accept(this);
        }
        Holder<SoundEvent> sound = action != null ? action.sound : SoundEvents.UI_BUTTON_CLICK;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound));
        this.rebuildTooltip();
    }

    private void updateActiveState()
    {
        if(this.activeSupplier != null)
        {
            this.active = this.activeSupplier.get();
        }
    }

    public void rebuildTooltip()
    {
        if(this.tooltip != null)
        {
            this.currentTooltip = this.tooltip.apply(this);
        }
    }

    private void updateTooltip()
    {
        boolean shiftDown = Minecraft.getInstance().hasShiftDown();
        if(!this.shiftWasDown && shiftDown && this.isHovered() && (this.tooltipOptions & TooltipOptions.REBUILD_TOOLTIP_ON_SHIFT) != 0)
        {
            this.rebuildTooltip();
            this.shiftWasDown = true;
        }
        else if(this.shiftWasDown && !shiftDown)
        {
            this.rebuildTooltip();
            this.shiftWasDown = false;
        }
        boolean hidden = !this.active && (this.tooltipOptions & TooltipOptions.DISABLE_TOOLTIP_WHEN_WIDGET_INACTIVE) != 0;
        this.setTooltip(hidden ? null : this.currentTooltip);
    }

    @Override
    public void onPress(InputWithModifiers input)
    {
        // The input of a keyboard press is a key code, which must run the primary action
        this.onAction(input instanceof MouseButtonEvent event ? event.button() : InputConstants.MOUSE_BUTTON_LEFT);
    }

    @Override
    public void playDownSound(SoundManager manager) {}

    @Override
    protected void extractContents(GuiGraphicsExtractor extractor)
    {
        int mouseX = extractor.mouseX();
        int mouseY = extractor.mouseY();
        float partialTick = extractor.partialTicks();
        this.updateActiveState();
        this.updateTooltip();
        this.contentRenderer.extractContents(this, extractor, mouseX, mouseY, partialTick);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output)
    {
        this.defaultButtonNarrationText(output);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        if(this.isActive() && this.isValidClickButton(event.buttonInfo()) && this.isMouseOver(event.x(), event.y()))
        {
            this.onAction(event.button());
            return true;
        }
        return false;
    }

    @Override
    protected boolean isValidClickButton(MouseButtonInfo info)
    {
        return info.button() == InputConstants.MOUSE_BUTTON_LEFT || this.actions.containsKey(info.button());
    }

    private void drawTexture(GuiGraphicsExtractor extractor)
    {
        if(this.texture != null)
        {
            Identifier sprite = this.texture.get().get(this.active, this.isHighlighted() && this.active);
            extractor.blitSprite(GuiPipeline.TEXTURED, sprite, this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.alphaColour());
        }
    }

    private void drawLabel(GuiGraphicsExtractor extractor, int x, int y)
    {
        extractor.text(Minecraft.getInstance().font, this.label.get(), x, y, this.active ? 0xFFFFFFFF : 0xFF666666, this.active);
    }

    private int alphaColour()
    {
        return ARGB.white(this.active ? 1.0F : 0.5F);
    }

    private static void drawDefault(FrameworkButton button, GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick)
    {
        button.drawTexture(extractor);

        Font font = Minecraft.getInstance().font;
        Icon icon = button.icon;
        int contentWidth = font.width(button.label.get());
        int contentHeight = contentWidth > 0 ? font.lineHeight + 1 : 0;
        if(icon != null)
        {
            // Only add gap if the message is not empty
            if(contentWidth > 0)
            {
                contentWidth += button.spacing;
            }
            contentWidth += icon.width();
            contentHeight = Math.max(contentHeight, icon.height());
        }

        int contentLeft = button.getX() + (button.getWidth() - contentWidth) / 2;
        int contentTop = button.getY() + (button.getHeight() - contentHeight) / 2;
        int textX = contentLeft + (icon != null ? button.spacing + icon.width() : 0);
        int textY = contentTop + (contentHeight - font.lineHeight) / 2 + 1;
        button.drawLabel(extractor, textX, textY);
        if(icon != null)
        {
            icon.draw(extractor, contentLeft, contentTop + (contentHeight - icon.height()) / 2, button.alphaColour(), partialTick);
        }
    }

    /**
     * Draws the label on the left and an on/off indicator on the right
     */
    static ContentRenderer toggleRenderer(Supplier<Boolean> state)
    {
        return (button, extractor, mouseX, mouseY, partialTick) -> {
            button.drawTexture(extractor);
            int textY = button.getY() + (button.getHeight() - Minecraft.getInstance().font.lineHeight) / 2 + 1;
            button.drawLabel(extractor, button.getX() + TOGGLE_SIZE, textY);
            int offset = (button.getHeight() - TOGGLE_SIZE) / 2;
            int toggleX = button.getX() + button.getWidth() - TOGGLE_SIZE - offset;
            extractor.blitSprite(GuiPipeline.TEXTURED, TOGGLE_SPRITES.get(state.get(), button.isHovered()), toggleX, button.getY() + offset, TOGGLE_SIZE, TOGGLE_SIZE, button.alphaColour());
        };
    }

    public static Builder builder()
    {
        return new Builder();
    }

    public static final class Builder
    {
        private int x;
        private int y;
        private int width = 20;
        private int height = 20;
        private Supplier<Component> label = () -> CommonComponents.EMPTY;
        private Function<FrameworkButton, @Nullable Icon> icon = btn -> null;
        private int spacing = 4;
        private final Map<Integer, Action> actions = new HashMap<>();
        private @Nullable Supplier<WidgetSprites> texture = () -> DEFAULT_SPRITES;
        private @Nullable Supplier<Boolean> active;
        private @Nullable Function<FrameworkButton, Tooltip> tooltip;
        private int tooltipDelay = 350;
        private int tooltipOptions;
        private ContentRenderer contentRenderer = FrameworkButton::drawDefault;

        private Builder() {}

        public FrameworkButton build()
        {
            return new FrameworkButton(this);
        }

        public Builder setPosition(int x, int y)
        {
            this.x = x;
            this.y = y;
            return this;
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

        public Builder setLabel(Component text)
        {
            return this.setLabel(() -> text);
        }

        public Builder setLabel(Supplier<Component> supplier)
        {
            this.label = supplier;
            return this;
        }

        public Builder setIcon(Identifier sprite, int width, int height)
        {
            return this.setIcon(btn -> () -> sprite, width, height);
        }

        public Builder setIcon(Function<FrameworkButton, Supplier<Identifier>> sprite, int width, int height)
        {
            return this.setIcon(btn -> Icon.sprite(sprite.apply(btn), width, height));
        }

        public Builder setIcon(Function<FrameworkButton, Icon> icon)
        {
            this.icon = icon;
            return this;
        }

        public Builder setSpacing(int spacing)
        {
            this.spacing = spacing;
            return this;
        }

        public Builder setAction(Consumer<FrameworkButton> action)
        {
            this.actions.put(InputConstants.MOUSE_BUTTON_LEFT, new Action(action, SoundEvents.UI_BUTTON_CLICK));
            return this;
        }

        public Builder setMiddleClickAction(Consumer<FrameworkButton> action, Holder<SoundEvent> sound)
        {
            this.actions.put(InputConstants.MOUSE_BUTTON_MIDDLE, new Action(action, sound));
            return this;
        }

        public Builder setTexture(WidgetSprites texture)
        {
            return this.setTexture(() -> texture);
        }

        public Builder setTexture(Supplier<WidgetSprites> texture)
        {
            this.texture = texture;
            return this;
        }

        public Builder noTexture()
        {
            this.texture = null;
            return this;
        }

        public Builder setDependent(Supplier<Boolean> active)
        {
            this.active = active;
            return this;
        }

        public Builder setTooltip(Function<FrameworkButton, Tooltip> tooltip)
        {
            this.tooltip = tooltip;
            return this;
        }

        public Builder setTooltipDelay(int delay)
        {
            this.tooltipDelay = delay;
            return this;
        }

        public Builder setTooltipOptions(int options)
        {
            this.tooltipOptions = options;
            return this;
        }

        public Builder setContentRenderer(ContentRenderer renderer)
        {
            this.contentRenderer = renderer;
            return this;
        }
    }

    private record Action(Consumer<FrameworkButton> handler, Holder<SoundEvent> sound) {}

    public interface ContentRenderer
    {
        void extractContents(FrameworkButton button, GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick);
    }
}
