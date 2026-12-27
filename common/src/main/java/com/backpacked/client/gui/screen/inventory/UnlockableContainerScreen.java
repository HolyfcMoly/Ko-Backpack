// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client.gui.screen.inventory;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.backpacked.Config;
import com.backpacked.client.gui.ExperienceCostTooltip;
import com.backpacked.client.gui.ItemCostTooltip;
import com.backpacked.client.gui.particle.Particle2D;
import com.backpacked.client.gui.particle.ScreenParticles;
import com.backpacked.client.gui.screen.widget.popup.CustomContainerScreen;
import com.backpacked.core.ModItems;
import com.backpacked.inventory.container.slot.UnlockableSlot;
import com.backpacked.network.message.MessageUnlockSlot;
import com.backpacked.platform.ClientServices;
import com.backpacked.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2d;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public abstract class UnlockableContainerScreen<T extends AbstractContainerMenu> extends CustomContainerScreen<T>
{
    private static final Component HOLD_TO_UNLOCK = Component.translatable("ko_backpacked.gui.hold_to_unlock");
    private static final Identifier ICON_LOCK = Utils.id("backpack/lock");
    private static final Identifier ICON_LOCK_OUTLINED = Utils.id("backpack/lock_outlined");
    private static final Identifier EXP_ORB = Utils.id("backpack/exp_orb");
    private static final int UNLOCK_TIME = 20;

    private final ScreenParticles screenParticles = new ScreenParticles();
    private final RandomSource random = RandomSource.create();

    private final Player player;
    protected final Set<UnlockableSlot> selectedSlots = new LinkedHashSet<>();
    private @Nullable UnlockableSlot lastAddedUnlockableSlot;
    private @Nullable UnlockableSlot hoveredLockedSlot;
    private int heldUnlockTime;
    private int totalUnlockTime;
    protected boolean hideLockedSlots;
    protected boolean preventNextRelease;

    public UnlockableContainerScreen(T menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title);
        this.player = inventory.player;
    }

    public UnlockableContainerScreen(T menu, Inventory inventory, Component title, int imageWidth, int imageHeight)
    {
        super(menu, inventory, title, imageWidth, imageHeight);
        this.player = inventory.player;
    }

    public void setHideLockedSlots(boolean hideLockedSlots)
    {
        this.hideLockedSlots = hideLockedSlots;
    }

    @Override
    protected void containerTick()
    {
        this.screenParticles.tickParticles();

        if(!this.selectedSlots.isEmpty())
        {
            if(this.hoveredLockedSlot == null)
            {
                this.selectedSlots.clear();
                this.lastAddedUnlockableSlot = null;
                return;
            }

            if(this.heldUnlockTime-- <= 0)
            {
                List<Integer> slotIndexes = this.selectedSlots.stream().map(slot -> slot.index).toList();
                ClientPlayNetworking.send(new MessageUnlockSlot(slotIndexes));
                this.selectedSlots.clear();
                this.lastAddedUnlockableSlot = null;
            }
            else if(this.heldUnlockTime % 2 == 0)
            {
                float pitch = 0.7F + 0.6F * (this.totalUnlockTime - this.heldUnlockTime) / (float) Math.max(1, this.totalUnlockTime);
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.EXPERIENCE_ORB_PICKUP), pitch, 0.25F));
            }
        }
    }

    @Override
    public void extractForeground(GuiGraphicsExtractor extractor)
    {
        this.screenParticles.extract(extractor);
    }

    @Override
    protected void extractSlots(GuiGraphicsExtractor extractor)
    {
        int mouseX = extractor.mouseX();
        int mouseY = extractor.mouseY();
        super.extractSlots(extractor);

        extractor.pose().pushMatrix();
        extractor.pose().translate(this.leftPos, this.topPos);

        if(!this.selectedSlots.isEmpty())
        {
            int progressWidth = (int) (16 * (this.totalUnlockTime - this.heldUnlockTime) / (float) Math.max(1, this.totalUnlockTime));
            for(UnlockableSlot slot : this.selectedSlots)
            {
                int progressX = slot.x;
                int progressY = slot.y;
                extractor.fill(progressX, progressY, progressX + progressWidth, progressY + 16, 0x88A7FF4C);
            }
        }

        this.hoveredLockedSlot = null;

        for(Slot slot : this.menu.slots)
        {
            if(!(slot instanceof UnlockableSlot lockedSlot))
                continue;

            if(this.isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY))
            {
                this.hoveredLockedSlot = lockedSlot;
            }

            if(lockedSlot.isUnlocked())
                continue;

            if(this.selectedSlots.contains(slot))
            {
                extractor.blitSprite(GuiPipeline.TEXTURED, ICON_LOCK_OUTLINED, slot.x + 1, slot.y + 1, 14, 14);
            }
            else
            {
                extractor.blitSprite(GuiPipeline.TEXTURED, ICON_LOCK, slot.x + 2, slot.y + 2, 12, 12);

                if(this.hoveredLockedSlot != lockedSlot || this.hideLockedSlots)
                {
                    extractor.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0x88A89A8A);
                }

                if(this.hideLockedSlots)
                {
                    extractor.fill(slot.x - 1, slot.y - 1, slot.x + 17, slot.y + 17, 0xAAEFDBC4);
                }
            }
        }

        extractor.pose().popMatrix();
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor extractor)
    {
        int mouseX = extractor.mouseX();
        int mouseY = extractor.mouseY();
        if(this.hoveredLockedSlot != null && !this.hoveredLockedSlot.isUnlocked() && this.menu.getCarried().isEmpty() && (!this.hideLockedSlots || !this.selectedSlots.isEmpty()))
        {
            List<ClientTooltipComponent> components = this.createUnlockTooltip(this.hoveredLockedSlot);
            ClientServices.CLIENT.drawTooltip(extractor, this.font, components, mouseX, mouseY, DefaultTooltipPositioner.INSTANCE);
            return;
        }
        super.extractTooltip(extractor);
    }

    protected List<ClientTooltipComponent> createUnlockTooltip(UnlockableSlot slot)
    {
        if(!slot.getController().canUnlock())
            return List.of(new ClientTextTooltip(Component.translatable("ko_backpacked.gui.owner_unlocks").withStyle(ChatFormatting.RED).getVisualOrderText()));

        Component hintText = HOLD_TO_UNLOCK;
        int nextCost = slot.getNextUnlockCost(Math.max(1, this.selectedSlots.size()));
        boolean canAfford = slot.canAffordToUnlock(this.player, Math.max(1, this.selectedSlots.size())); // TODO this call is somewhat expensive if looking for items
        List<ClientTooltipComponent> components = new ArrayList<>();
        switch(slot.getController().getCostModel().getPaymentType())
        {
            case EXPERIENCE ->
            {
                if(!canAfford)
                {
                    hintText = Component.translatable("ko_backpacked.gui.not_enough_exp").withStyle(ChatFormatting.RED);
                }
                components.add(new ExperienceCostTooltip(nextCost));
                components.add(new ClientTextTooltip(hintText.getVisualOrderText()));
            }
            case ITEM ->
            {
                if(!canAfford)
                {
                    hintText = Component.translatable("ko_backpacked.gui.missing_items").withStyle(ChatFormatting.RED);
                }
                components.add(new ItemCostTooltip(slot.getController().getPaymentItem(), nextCost));
                components.add(new ClientTextTooltip(hintText.getVisualOrderText()));
            }
        }
        return components;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        if(!this.hasPopupMenu() && event.button() == InputConstants.MOUSE_BUTTON_LEFT && this.hoveredLockedSlot != null && !this.hoveredLockedSlot.isUnlocked() && !this.hideLockedSlots)
        {
            if(this.isHoldingUnlockToken())
            {
                ClientPlayNetworking.send(new MessageUnlockSlot(List.of(this.hoveredLockedSlot.index)));
                this.preventNextRelease = true;
                return true;
            }
            else if(this.menu.getCarried().isEmpty() && this.hoveredLockedSlot.canAffordToUnlock(this.player, 1))
            {
                this.addSlotToSelected(this.hoveredLockedSlot);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY)
    {
        if(!this.hasPopupMenu() && event.button() == InputConstants.MOUSE_BUTTON_LEFT && this.lastAddedUnlockableSlot != null && this.hoveredLockedSlot != null && this.lastAddedUnlockableSlot != this.hoveredLockedSlot && !this.hoveredLockedSlot.isUnlocked() && !this.isHoldingUnlockToken())
        {
            if(!this.selectedSlots.contains(this.hoveredLockedSlot))
            {
                if(this.hoveredLockedSlot.canAffordToUnlock(this.player, this.selectedSlots.size() + 1))
                {
                    this.addSlotToSelected(this.hoveredLockedSlot);
                }
            }
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    protected void addSlotToSelected(UnlockableSlot slot)
    {
        this.selectedSlots.add(slot);
        this.lastAddedUnlockableSlot = slot;
        this.totalUnlockTime = Math.clamp(UNLOCK_TIME + 4 * (this.selectedSlots.size() - 1), 20, 80);
        this.heldUnlockTime = this.totalUnlockTime;

        float pitch = 0.6F + 0.4F * this.random.nextFloat();
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.COPPER.hitSound().orElseThrow(), pitch, 0.6F));
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        if(this.preventNextRelease)
        {
            this.preventNextRelease = false;
            if(this.isHoldingUnlockToken())
            {
                return true;
            }
        }
        if(event.button() == InputConstants.MOUSE_BUTTON_LEFT && !this.selectedSlots.isEmpty())
        {
            this.selectedSlots.clear();
            this.lastAddedUnlockableSlot = null;
            return true;
        }
        return super.mouseReleased(event);
    }

    public void onSlotUnlocked(List<Integer> slotIndexes)
    {
        boolean playSound = false;
        for(int slotIndex : slotIndexes)
        {
            if(slotIndex < 0 || slotIndex >= this.menu.slots.size())
                continue;

            Slot slot = this.menu.getSlot(slotIndex);
            if(!(slot instanceof UnlockableSlot))
                return;

            int slotX = this.leftPos + slot.x;
            int slotY = this.topPos + slot.y;
            this.spawnSlotUnlockedParticles(slotX, slotY);
            playSound = true;
        }

        if(playSound)
        {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.PLAYER_LEVELUP), 1.3F, 0.25F));
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CHAIN.breakSound().orElseThrow(), 1.3F, 0.7F));
        }
    }

    protected void spawnSlotUnlockedParticles(int slotX, int slotY)
    {
        Particle2D top = new Particle2D(slotX + 2, slotY + 2, 12, 6)
            .setLife(50)
            .setSprite(0F, 0F, 1F, 0.5F, ICON_LOCK)
            .setMotion(new Vector2d(this.random.nextIntBetweenInclusive(-20, 20), -100))
            .setRotationSpeed(this.random.nextIntBetweenInclusive(-180, 180))
            .setGravity(new Vector2d(0, 12))
            .setFriction(0.025)
            .setStartScale(1F, 40)
            .setEndScale(0F);
        this.screenParticles.addParticle(top);

        Particle2D bottom = new Particle2D(slotX + 2, slotY + 8, 12, 6)
            .setLife(50)
            .setSprite(0F, 0.5F, 1F, 1F, ICON_LOCK)
            .setMotion(new Vector2d(this.random.nextIntBetweenInclusive(-20, 20), 50))
            .setRotationSpeed(this.random.nextIntBetweenInclusive(-180, 180))
            .setGravity(new Vector2d(0, 12))
            .setFriction(0.025)
            .setStartScale(1F, 40)
            .setEndScale(0F);
        this.screenParticles.addParticle(bottom);

        for(int i = 0; i < 10; i++)
        {
            Particle2D damageParticle = new Particle2D(slotX + 7, slotY + 7, 2, 2)
                .setLife(20)
                .setSprite(0.45F, 0.5F, 0.55F, 0.6F, ICON_LOCK)
                .setMotion(new Vector2d(Mth.cos(2 * Mth.PI * this.random.nextFloat()), Mth.sin(2 * Mth.PI * this.random.nextFloat())).mul(this.random.nextIntBetweenInclusive(50, 100)))
                .setRotationSpeed(180)
                .setGravity(new Vector2d(0, 12))
                .setFriction(0.05)
                .setStartScale(1F)
                .setEndScale(0F);
            this.screenParticles.addParticle(damageParticle);
        }

        if(Config.CLIENT.glitterBomb.get())
        {
            for(int i = 0; i < 200; i++)
            {
                Particle2D expOrbParticle = new Particle2D(slotX + 6, slotY + 6, 4, 4)
                    .setLife(50)
                    .setSprite(0F, 0F, 1F, 1F, EXP_ORB)
                    .setMotion(new Vector2d(Mth.cos(2 * Mth.PI * this.random.nextFloat()), Mth.sin(2 * Mth.PI * this.random.nextFloat())).mul(this.random.nextIntBetweenInclusive(1, 500)))
                    .setRotationSpeed(180)
                    .setGravity(new Vector2d(0, 20))
                    .setFriction(0.05)
                    .setStartScale(1F)
                    .setEndScale(0F);
                this.screenParticles.addParticle(expOrbParticle);
            }
        }
    }

    protected boolean isHoldingUnlockToken()
    {
        return this.menu.getCarried().is(ModItems.UNLOCK_TOKEN);
    }
}
