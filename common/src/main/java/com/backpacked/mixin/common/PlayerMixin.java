// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.common.BackpackEvents;
import com.backpacked.BackpackHelper;
import com.backpacked.event.BackpackedEvents;
import com.backpacked.event.BackpackedInteractAccess;
import com.backpacked.inventory.BackpackInventory;
import com.backpacked.inventory.BackpackedInventoryAccess;
import com.backpacked.inventory.ManagementInventory;
import com.backpacked.item.BackpackItem;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

@Mixin(Player.class)
public class PlayerMixin implements BackpackedInventoryAccess
{
    @Unique
    public BackpackInventory[] ko_backpacked$Inventory = null;

    @Unique
    private BackpackInventory[] ko_backpacked$Inventory()
    {
        if(this.ko_backpacked$Inventory == null)
        {
            this.ko_backpacked$Inventory = new BackpackInventory[ManagementInventory.getMaxEquipable()];
        }
        if(this.ko_backpacked$Inventory.length != ManagementInventory.getMaxEquipable())
        {
            BackpackInventory[] old = this.ko_backpacked$Inventory;
            this.ko_backpacked$Inventory = new BackpackInventory[ManagementInventory.getMaxEquipable()];
            System.arraycopy(old, 0, this.ko_backpacked$Inventory, 0, Math.min(old.length, this.ko_backpacked$Inventory.length));
        }
        return this.ko_backpacked$Inventory;
    }

    @Override
    public int ko_backpacked$GetBackpackInventoryCount()
    {
        return this.ko_backpacked$Inventory().length;
    }

    @Override
    @Nullable
    public BackpackInventory ko_backpacked$GetBackpackInventory(int index)
    {
        BackpackInventory[] inventories = this.ko_backpacked$Inventory();
        if(index < 0 || index >= inventories.length)
            return null;

        Player player = (Player) (Object) this;
        ItemStack stack = BackpackHelper.getBackpackStack(player, index);
        if(stack.isEmpty())
        {
            inventories[index] = null;
            return null;
        }

        BackpackItem item = (BackpackItem) stack.getItem();
        BackpackInventory inventory = inventories[index];
        if(inventory != null && inventory.getBackpackStack() == stack && inventory.getState().isInvalid())
        {
            inventory.saveItemsToStack();
        }
        if(inventory == null || !inventory.getBackpackStack().equals(stack) || inventory.getState().isInvalid())
        {
            inventory = new BackpackInventory(index, item.getColumnCount(), item.getRowCount(), player, stack);
            inventories[index] = inventory;
        }
        return inventory;
    }

    @Override
    public Stream<BackpackInventory> ko_backpacked$streamNonNullBackpackInventories()
    {
        Stream.Builder<BackpackInventory> builder = Stream.builder();
        for(int i = 0; i < this.ko_backpacked$GetBackpackInventoryCount(); i++)
        {
            BackpackInventory inventory = this.ko_backpacked$GetBackpackInventory(i);
            if(inventory != null)
            {
                builder.add(inventory);
            }
        }
        return builder.build();
    }

    @Inject(method = "tick", at = @At(value = "HEAD"))
    public void ko_backpacked$TickHead(CallbackInfo ci)
    {
        BackpackEvents.onPlayerTick((Player) (Object) this);
        BackpackInventory[] inventories = this.ko_backpacked$Inventory();
        for(BackpackInventory inventory : inventories)
        {
            if(inventory != null)
            {
                inventory.tick();
            }
        }
    }

    @Override
    public void ko_backpacked$SaveBackpackInventories()
    {
        var backpacks = BackpackHelper.getBackpacks((Player) (Object) this);
        BackpackInventory[] inventories = this.ko_backpacked$Inventory();
        for(int i = 0; i < inventories.length; i++)
        {
            // The inventory is stale if the backpack is no longer equipped in this slot
            if(inventories[i] != null && inventories[i].getBackpackStack() == backpacks.get(i))
            {
                inventories[i].saveItemsToStack();
            }
        }
    }

    @Inject(method = "interactOn", at = @At(value = "HEAD"))
    public void ko_backpacked$InteractHead(Entity entity, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir)
    {
        Player player = (Player) (Object) this;
        if(player instanceof ServerPlayer serverPlayer)
        {
            BackpackedInteractAccess access = (BackpackedInteractAccess) serverPlayer;
            List<Identifier> capturedIds = access.getBackpacked$CapturedInteractIds();
            capturedIds.clear();
            ItemStack stack = serverPlayer.getItemInHand(hand);
            BackpackedEvents.INTERACTED_WITH_ENTITY_CAPTURE.invoker().handle(serverPlayer, stack, entity, capturedIds::add);
        }
    }
}
