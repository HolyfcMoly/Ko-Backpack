// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.widget;

import com.backpacked.client.LabelAndDescription;
import com.backpacked.util.Utils;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class BackpackButtons
{
    public static final WidgetSprites DEFAULT_SPRITES = new WidgetSprites(
        Utils.id("backpack/button_enabled"),
        Utils.id("backpack/button_disabled"),
        Utils.id("backpack/button_enabled_focused")
    );

    public static FrameworkButton.Builder builder()
    {
        return FrameworkButton.builder().setTexture(DEFAULT_SPRITES);
    }

    public static FrameworkButton.Builder onOff(Supplier<Boolean> getter, Consumer<Boolean> setter)
    {
        return onOff(getter, setter, newValue -> {});
    }

    public static FrameworkButton.Builder onOff(Supplier<Boolean> getter, Consumer<Boolean> setter, Consumer<Boolean> onChanged)
    {
        return state(getter, setter, onChanged).setLabel(() -> CommonComponents.optionStatus(getter.get())).setTexture(DEFAULT_SPRITES);
    }

    public static FrameworkButton.Builder toggle(Supplier<Boolean> getter, Consumer<Boolean> setter, Consumer<Boolean> onChanged)
    {
        return state(getter, setter, onChanged).setContentRenderer(FrameworkButton.toggleRenderer(getter)).setTexture(DEFAULT_SPRITES);
    }

    public static FrameworkButton.Builder state(Supplier<Boolean> getter, Consumer<Boolean> setter, Consumer<Boolean> onChanged)
    {
        return FrameworkButton.builder().setAction(btn -> {
            boolean newValue = !getter.get();
            setter.accept(newValue);
            onChanged.accept(newValue);
        });
    }

    public static <T extends Enum<T> & LabelAndDescription>FrameworkButton.Builder values(Supplier<T> getter, Consumer<T> setter, Consumer<T> onChanged)
    {
        return builder()
            .setLabel(() -> getter.get().label())
            .setTooltip(btn -> {
                Component description = getter.get().description();
                return description != null ? Tooltip.create(description) : null;
            })
            .setAction(btn -> {
                T value = getter.get();
                T[] values = value.getDeclaringClass().getEnumConstants();
                T next = values[(value.ordinal() + 1) % values.length];
                setter.accept(next);
                onChanged.accept(next);
            });
    }
}
