// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.integrations.jei;

import com.backpacked.client.gui.screen.inventory.BackpackScreen;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import net.minecraft.client.renderer.Rect2i;

import java.util.List;

public class BackpackScreenHandler implements IGuiContainerHandler<BackpackScreen>
{
    @Override
    public List<Rect2i> getGuiExtraAreas(BackpackScreen screen)
    {
        return screen.getLayouts().stream().map(layoutArea -> {
            int x = layoutArea.getX() - BackpackScreen.LABEL_PADDING;
            int y = layoutArea.getY() - BackpackScreen.LABEL_PADDING;
            int width = layoutArea.getWidth() + BackpackScreen.LABEL_PADDING * 2;
            int height = layoutArea.getHeight() + BackpackScreen.LABEL_PADDING * 2;
            return new Rect2i(x, y, width, height);
        }).toList();
    }
}
