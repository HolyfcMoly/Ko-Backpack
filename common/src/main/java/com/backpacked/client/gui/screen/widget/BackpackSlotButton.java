package com.backpacked.client.gui.screen.widget;

import com.backpacked.common.backpack.CosmeticProperties;
import com.backpacked.core.ModAttachments;
import com.backpacked.core.ModDataComponents;
import com.backpacked.core.ModItems;
import com.backpacked.network.message.MessageOpenBackpack;
import com.backpacked.util.Utils;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/** Shows the worn backpack above the shield slot of the player inventory and opens it */
public final class BackpackSlotButton extends Button
{
    private static final Component LABEL = Component.translatable("ko_backpacked.button.open_backpack");
    private static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");
    private static final Identifier EMPTY_SLOT = Utils.id("item/empty_backpack_slot");

    private final InventoryScreen screen;
    private final Player player;

    public BackpackSlotButton(InventoryScreen screen, Player player)
    {
        super(0, 0, 18, 18, LABEL, button -> open(player), DEFAULT_NARRATION);
        this.screen = screen;
        this.player = player;
        this.setTooltip(Tooltip.create(LABEL));
        this.updatePosition();
    }

    private static void open(Player player)
    {
        // An item on the cursor would only be put back by the server
        if(!player.containerMenu.getCarried().isEmpty())
            return;
        // Returns the items of the crafting grid, as if the inventory was closed normally
        Minecraft.getInstance().getConnection().send(new ServerboundContainerClosePacket(player.containerMenu.containerId));
        ClientPlayNetworking.send(new MessageOpenBackpack());
    }

    /** The recipe book moves the inventory, or covers it if the window is too narrow for both */
    public void updatePosition()
    {
        this.setPosition(this.screen.leftPos + 76, this.screen.topPos + 43);
        this.visible = !this.screen.widthTooNarrow || !this.screen.recipeBookComponent.isVisible();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick)
    {
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT, this.getX(), this.getY(), this.width, this.height);
        Optional<CosmeticProperties> properties = this.player.getAttachedOrCreate(ModAttachments.COSMETIC_PROPERTIES);
        if(properties.isPresent())
        {
            ItemStack stack = new ItemStack(ModItems.BACKPACK);
            stack.set(ModDataComponents.COSMETIC_PROPERTIES, properties.get());
            extractor.fakeItem(stack, this.getX() + 1, this.getY() + 1);
        }
        else
        {
            extractor.blitSprite(RenderPipelines.GUI_TEXTURED, EMPTY_SLOT, this.getX() + 1, this.getY() + 1, 16, 16);
        }
        if(this.isHoveredOrFocused())
        {
            extractor.fill(this.getX() + 1, this.getY() + 1, this.getX() + 17, this.getY() + 17, 0x80FFFFFF);
        }
    }
}
