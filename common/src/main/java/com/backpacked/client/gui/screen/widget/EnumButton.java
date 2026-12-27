// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.widget;

import com.backpacked.client.SpriteProvider;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;

import java.util.List;
import java.util.function.BiConsumer;

public class EnumButton<T extends Enum<T> & SpriteProvider> extends Button
{
    private final List<T> values;
    private final BiConsumer<EnumButton<T>, T> callback;
    private T value;

    public EnumButton(int x, int y, int width, int height, T initialValue, BiConsumer<EnumButton<T>, T> callback)
    {
        super(x, y, width, height, CommonComponents.EMPTY, button -> ((EnumButton<?>) button).nextValue(), DEFAULT_NARRATION);
        this.values = List.of(initialValue.getDeclaringClass().getEnumConstants());
        this.value = initialValue;
        this.callback = callback;
    }

    private void nextValue()
    {
        int nextValueIndex = (this.value.ordinal() + 1) % this.values.size();
        this.value = this.values.get(nextValueIndex);
        this.callback.accept(this, this.value);
    }

    public void set(T value)
    {
        this.value = value;
        this.callback.accept(this, this.value);
    }

    public T getValue()
    {
        return this.value;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick)
    {
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, this.value.getSprite(this.active, this.isHoveredOrFocused()), this.getX(), this.getY(), this.width, this.height);
        if(this.isHovered && this.active)
        {
            extractor.fillGradient(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, -2130706433, -2130706433);
        }
    }
}
