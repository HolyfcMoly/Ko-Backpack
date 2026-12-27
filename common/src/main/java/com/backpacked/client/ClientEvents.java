// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.backpacked.Config;
import com.backpacked.client.renderer.backpack.advanced.function.SpawnParticleFunction;
import com.backpacked.common.backpack.CosmeticProperties;
import com.backpacked.core.ModDataComponents;
import com.backpacked.core.ModKeyMappings;
import com.backpacked.core.ModAttachments;
import com.backpacked.data.pickpocket.TraderPickpocketing;
import com.backpacked.network.message.MessageOpenBackpack;
import com.backpacked.network.message.MessagePickpocketBackpack;
import com.backpacked.network.message.MessageRequestManagement;
import com.backpacked.util.PickpocketUtil;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.backpacked.client.gui.screen.widget.BackpackSlotButton;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientEvents
{
    public static void init()
    {
        ClientTickEvents.END_CLIENT_TICK.register(client -> SpawnParticleFunction.clearSpawned());
        ClientTickEvents.END_CLIENT_TICK.register(ClientEvents::handleKeys);
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if(screen instanceof InventoryScreen inventory && client.player != null && !client.player.hasInfiniteMaterials()) {
                BackpackSlotButton button = new BackpackSlotButton(inventory, client.player);
                Screens.getWidgets(screen).add(button);
                // The group of the armour slots covers the button, and only the first child under the mouse gets the click
                List<GuiEventListener> children = (List<GuiEventListener>) screen.children();
                children.remove(button);
                children.addFirst(button);
                ScreenEvents.beforeExtract(screen).register((s, graphics) -> button.updatePosition());
            }
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> Config.updateBannedItemsList());
    }

    // Opens the backpack screen
    private static void handleKeys(Minecraft mc)
    {
        if(mc.player != null && mc.gui.screen() == null)
        {
            if(ModKeyMappings.KEY_BACKPACK.consumeClick())
            {
                ClientPlayNetworking.send(new MessageOpenBackpack());
            }
            if(ModKeyMappings.KEY_MANAGEMENT.consumeClick())
            {
                ClientPlayNetworking.send(new MessageRequestManagement());
            }
        }
    }

    public static boolean canShowBackpackEffects(ItemStack stack)
    {
        return stack.getOrDefault(ModDataComponents.COSMETIC_PROPERTIES, CosmeticProperties.DEFAULT).showEffects();
    }

    public static boolean onUse(InteractionHand hand)
    {
        if(hand != InteractionHand.MAIN_HAND)
            return false;

        Minecraft mc = Minecraft.getInstance();
        if(mc.level == null || mc.player == null || mc.gameMode == null)
            return false;

        double range = Config.PICKPOCKETING.maxReachDistance.get();
        List<LivingEntity> entities = new ArrayList<>();
        if(Config.PICKPOCKETING.enabled.get()) {
            entities.addAll(mc.level.getEntities(EntityTypes.PLAYER, mc.player.getBoundingBox().inflate(range), player -> {
                Optional<CosmeticProperties> optional = player.getAttachedOrCreate(ModAttachments.COSMETIC_PROPERTIES); // Just use properties to determine if backpack is equipped on client
                return !player.equals(mc.player) && optional.isPresent() && PickpocketUtil.canPickpocketEntity(player, mc.player);
            }));
        }
        entities.addAll(mc.level.getEntities(EntityTypes.WANDERING_TRADER, mc.player.getBoundingBox().inflate(mc.player.entityInteractionRange()), entity -> {
            return TraderPickpocketing.get(entity).map(TraderPickpocketing::isBackpackEquipped).orElse(false) && PickpocketUtil.canPickpocketEntity(entity, mc.player, mc.player.entityInteractionRange());
        }));

        if(entities.isEmpty())
            return false;

        Vec3 start = mc.player.getEyePosition(1.0F);
        Vec3 end = mc.player.getViewVector(1.0F).scale(mc.player.entityInteractionRange()).add(start);

        double closestDistance = Double.MAX_VALUE;
        LivingEntity hitEntity = null;
        for(LivingEntity entity : entities)
        {
            AABB box = PickpocketUtil.getBackpackBox(entity, 1.0F);
            Optional<Vec3> optionalHitVec = box.clip(start, end);
            if(optionalHitVec.isEmpty())
                continue;

            double distance = start.distanceTo(optionalHitVec.get());
            if(distance < closestDistance)
            {
                closestDistance = distance;
                hitEntity = entity;
            }
        }

        if(hitEntity != null)
        {
            if(PickpocketUtil.canSeeBackpack(hitEntity, mc.player))
            {
                ClientPlayNetworking.send(new MessagePickpocketBackpack(hitEntity.getId()));
                mc.player.swing(hand, SwingAnimation.DEFAULT, false);
            }
            return true;
        }
        return false;
    }
}
