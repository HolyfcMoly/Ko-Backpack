// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.inventory;

import com.backpacked.common.backpack.CosmeticProperties;
import com.backpacked.core.ModAttachments;
import com.backpacked.client.gui.MenuFrame;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.backpacked.client.gui.MouseRestorer;
import com.backpacked.client.gui.screen.widget.BackpackButtons;
import com.backpacked.core.ModKeyMappings;
import com.backpacked.inventory.container.BackpackManagementMenu;
import com.backpacked.network.message.MessageOpenBackpack;
import com.backpacked.util.Utils;
import com.backpacked.client.gui.screen.widget.FrameworkButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;

public class BackpackManagementScreen extends UnlockableContainerScreen<BackpackManagementMenu>
{
    private static final Component LABEL_NO_BACKPACK = Component.translatable("ko_backpacked.gui.no_backpack_equipped");
    private static final Component LABEL_NO_BACKPACK_PLURAL = Component.translatable("ko_backpacked.gui.no_backpack_equipped.plural");
    private static final Component LABEL_OPEN_BACKPACK_INVENTORY = Component.translatable("ko_backpacked.gui.open_backpack_inventory");

    private static final Identifier BACKPACK_BACKGROUND = Utils.id("backpack/background");
    private static final Identifier BACKPACK_SLOT = Utils.id("backpack/slot");
    private static final Identifier INVENTORY_BACKGROUND = Utils.id("backpack/inventory");
    private static final Identifier INVENTORY_SLOT = Utils.id("backpack/inventory_slot");
    private static final Identifier LABEL_BACKGROUND = Utils.id("backpack/label");
    private static final Identifier LABEL_WARNING_BACKGROUND = Utils.id("backpack/label_warning");
    private static final Identifier CHECKERS = Utils.id("backpack/checkers");
    private static final Identifier ARROW_RIGHT = Utils.id("backpack/arrow_right");

    private @Nullable FrameworkButton backButton;

    public BackpackManagementScreen(BackpackManagementMenu menu, Inventory inventory, Component title)
    {
        // Label + Header height + Slot Height + Footer Height + Gap + Inventory Height
        int slotsWidth = menu.getContainer().getContainerSize() * 18;
        int imageWidth = Math.max(176, 11 + slotsWidth + 11);
        int imageHeight = 16 + 8 + 18 + 15 + 3 + 101;
        super(menu, inventory, title, imageWidth, imageHeight);
        this.titleLabelX = 17;
        this.titleLabelY = 6;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    // Note: For JEI extra areas
    @Nullable
    public ScreenRectangle getBackButtonArea()
    {
        if(this.backButton != null)
        {
            int x = this.backButton.getX() - 28;
            int y = this.backButton.getY() - 5;
            return new ScreenRectangle(x, y, 50, 26);
        }
        return null;
    }

    @Override
    protected void init()
    {
        MouseRestorer.loadCapturedPosition();
        super.init();

        if(this.menu.showInventoryButton())
        {
            this.backButton = this.addRenderableWidget(BackpackButtons.builder()
                .setPosition(this.leftPos + this.imageWidth + 4, this.topPos + (41 - 16) / 2 + 17)
                .setSize(16, 16)
                .setIcon(ARROW_RIGHT, 4, 6)
                .setAction(btn -> {
                    ClientPlayNetworking.send(new MessageOpenBackpack());
                }).build()
            );
            this.backButton.setTooltip(Tooltip.create(LABEL_OPEN_BACKPACK_INVENTORY));
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor extractor)
    {
        int titleWidth = this.font.width(this.title);
        extractor.text(this.font, this.title, (this.imageWidth - titleWidth) / 2, this.titleLabelY, MenuFrame.titleColour(), false);
        extractor.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF404040, false);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor)
    {
        MenuFrame.set(this.minecraft.player.getAttachedOrCreate(ModAttachments.COSMETIC_PROPERTIES).flatMap(CosmeticProperties::frame));
        super.extractBackground(extractor);

        if(this.menu.hadNoBackpacksEquippedOnInitialOpen())
        {
            boolean plural = this.menu.getContainer().getContainerSize() > 1;
            Component message = plural ? LABEL_NO_BACKPACK_PLURAL : LABEL_NO_BACKPACK;
            int messageWidth = this.font.width(message);
            int messageBgWidth = 7 + messageWidth + 7;
            int messageY = 8;
            extractor.fillGradient(0, 0, this.width, 50, 0xAA000000, 0x00000000);
            extractor.blitSprite(GuiPipeline.TEXTURED, LABEL_WARNING_BACKGROUND, (this.width - messageBgWidth) / 2, messageY, messageBgWidth, 20);
            extractor.text(this.font, message, (this.width - messageWidth) / 2, messageY + 6, 0xFFFFFFFF);
        }

        if(this.menu.showInventoryButton() && this.backButton != null)
        {
            this.backButton.active = this.menu.getContainer().hasAnyMatching(stack -> !stack.isEmpty());
            int backPanelX = this.backButton.getX() - 28;
            int backPanelY = this.backButton.getY() - 5;
            extractor.blitSprite(GuiPipeline.TEXTURED, LABEL_BACKGROUND, backPanelX, backPanelY, 50, 26);
        }

        int slotsWidth = this.menu.getContainer().getContainerSize() * 18;
        int backgroundWidth = Math.max(this.imageWidth, 11 + slotsWidth + 11); // Padding + Width + Padding
        int titleWidth = this.font.width(this.title);
        int headerWidth = 20 + titleWidth + 20;
        int labelX = this.leftPos + (this.imageWidth - headerWidth) / 2;
        extractor.blitSprite(GuiPipeline.TEXTURED, LABEL_BACKGROUND, labelX, this.topPos, headerWidth, 20);

        int titleX = this.leftPos + (this.imageWidth - titleWidth) / 2;
        int titleCheckersX = labelX + 5;
        int titleCheckersWidth = titleX - titleCheckersX - 2;
        if(titleCheckersWidth > 0)
        {
            extractor.blitSprite(GuiPipeline.TEXTURED, CHECKERS, titleCheckersX, this.topPos + 7, titleCheckersWidth, 5);
            extractor.blitSprite(GuiPipeline.TEXTURED, CHECKERS, titleX + titleWidth + 1, this.topPos + 7, titleCheckersWidth, 5);
        }

        int backgroundX = (this.imageWidth - backgroundWidth) / 2;
        int backgroundY = 16;
        int backgroundHeight = 8 + 18 + 15; // Header height + Slot Height + Footer Height
        extractor.blitSprite(GuiPipeline.TEXTURED, BACKPACK_BACKGROUND, this.leftPos + backgroundX, this.topPos + backgroundY, backgroundWidth, backgroundHeight);

        MenuFrame.extractDecorations(extractor, this.leftPos + backgroundX, this.topPos + backgroundY, backgroundWidth, backgroundHeight, labelX, this.topPos, headerWidth);

        Slot backpackSlot = this.getMenu().slots.getFirst();
        extractor.blitSprite(GuiPipeline.TEXTURED, BACKPACK_SLOT, this.leftPos + backpackSlot.x - 1, this.topPos + backpackSlot.y - 1, slotsWidth, 18);

        int checkersX = this.leftPos + 10;
        int checkersWidth = (backgroundWidth - 11 - 11 - slotsWidth) / 2 - 1;
        if(checkersWidth > 0)
        {
            extractor.blitSprite(GuiPipeline.TEXTURED, CHECKERS, checkersX, this.topPos + backpackSlot.y - 1, checkersWidth, 18);
            extractor.blitSprite(GuiPipeline.TEXTURED, CHECKERS, checkersX + checkersWidth + slotsWidth + 4, this.topPos + backpackSlot.y - 1, checkersWidth, 18);
        }

        int inventoryY = this.topPos + backgroundY + backgroundHeight + 3;
        extractor.blitSprite(GuiPipeline.TEXTURED, INVENTORY_BACKGROUND, this.leftPos, inventoryY, 176, 101);
        extractor.blitSprite(GuiPipeline.TEXTURED, INVENTORY_SLOT, this.leftPos + 1 + 6, inventoryY + 18, 162, 54);
        extractor.blitSprite(GuiPipeline.TEXTURED, INVENTORY_SLOT, this.leftPos + 1 + 6, inventoryY + 76, 162, 18);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY)
    {
        // The game handles a click on a button as a click on the container too, which would drop the carried item
        return super.hasClickedOutside(mouseX, mouseY) && (this.backButton == null || !this.backButton.isMouseOver(mouseX, mouseY));
    }

    @Override
    public boolean keyPressed(KeyEvent event)
    {
        if(ModKeyMappings.KEY_BACKPACK.matches(event) && this.menu.getContainer().hasAnyMatching(stack -> !stack.isEmpty()))
        {
            ClientPlayNetworking.send(new MessageOpenBackpack());
            return true;
        }
        if(ModKeyMappings.KEY_MANAGEMENT.matches(event))
        {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void removed()
    {
        super.removed();
        MouseRestorer.capturePosition();
    }
}
