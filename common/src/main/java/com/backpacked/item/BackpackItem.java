// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.item;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import com.backpacked.BackpackHelper;
import com.backpacked.Config;
import com.backpacked.core.ModContainers;
import com.backpacked.core.ModKeyMappings;
import com.backpacked.common.Pagination;
import com.backpacked.common.augment.Augments;
import com.backpacked.common.backpack.CosmeticProperties;
import com.backpacked.common.backpack.UnlockableSlots;
import com.backpacked.core.ModDataComponents;
import com.backpacked.core.ModAttachments;
import com.backpacked.inventory.BackpackInventory;
import com.backpacked.inventory.BackpackedInventoryAccess;
import com.backpacked.inventory.ManagementInventory;
import com.backpacked.inventory.container.BackpackManagementMenu;
import com.backpacked.inventory.container.data.ManagementContainerData;
import com.backpacked.network.message.MessageShowEquipHint;
import com.backpacked.platform.Services;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class BackpackItem extends Item
{
    // Not UnlockableSlots.ALL: it has no count, and the backpack screen creates a button for each bay
    private static final UnlockableSlots ALL_AUGMENT_BAYS = new UnlockableSlots(3).unlockSlots(List.of(0, 1, 2));

    public static final Component BACKPACK_TRANSLATION = Component.translatable("container.backpack");
    public static final Component BACKPACK_MANAGEMENT_TRANSLATION = Component.translatable("container.backpack_management");
    public static final Component NO_MORE_BACKPACK_SLOTS_TRANSLATION = Component.translatable("ko_backpacked.gui.no_more_backpack_slots");

    public BackpackItem(Properties properties)
    {
        super(properties
            .component(ModDataComponents.COSMETIC_PROPERTIES, CosmeticProperties.DEFAULT)
            .component(ModDataComponents.UNLOCKABLE_SLOTS, new UnlockableSlots(0))
            .component(ModDataComponents.UNLOCKABLE_AUGMENT_BAYS, new UnlockableSlots(0))
            .component(ModDataComponents.AUGMENTS, Augments.EMPTY)
        );
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        if(!level.isClientSide())
        {
            if(BackpackHelper.equipBackpack(player, stack))
            {
                ServerPlayNetworking.send((ServerPlayer) player, new MessageShowEquipHint());
                level.playSeededSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), player.getSoundSource(), 1.0F, 1.0F, player.getRandom().nextLong());
                return InteractionResult.SUCCESS;
            }
            else
            {
                player.sendOverlayMessage(NO_MORE_BACKPACK_SLOTS_TRANSLATION);
            }
        }
        return InteractionResult.SUCCESS;
    }

    public int getColumnCount()
    {
        return Config.BACKPACK.inventory.size.columns.get();
    }

    public int getRowCount()
    {
        return Config.BACKPACK.inventory.size.rows.get();
    }

    public int getMaxAugmentBays(ItemStack stack)
    {
        return ALL_AUGMENT_BAYS.getMaxSlots();
    }

    @Override
    public boolean canFitInsideContainerItems()
    {
        return false;
    }

    public static boolean openBackpack(ServerPlayer ownerPlayer, ServerPlayer openingPlayer, int backpackIndex)
    {
        BackpackInventory inventory = ((BackpackedInventoryAccess) ownerPlayer).ko_backpacked$GetBackpackInventory(backpackIndex);
        if(inventory != null)
        {
            ItemStack backpack = inventory.getBackpackStack();
            if(!(backpack.getItem() instanceof BackpackItem item))
                return false;

            // Remember last opened backpack index
            if(Objects.equals(ownerPlayer, openingPlayer))
            {
                ownerPlayer.setAttached(ModAttachments.SELECTED_BACKPACK, backpackIndex);
            }

            Component title = backpack.has(DataComponents.CUSTOM_NAME) ? backpack.getHoverName() : BACKPACK_TRANSLATION;
            int cols = item.getColumnCount();
            int rows = item.getRowCount();
            boolean owner = ownerPlayer.equals(openingPlayer);
            UnlockableSlots slots = item.getUnlockableSlots(backpack);
            Pagination pagination = BackpackHelper.createPaginationInfo(ownerPlayer, backpackIndex);
            Augments augments = Augments.get(backpack);
            UnlockableSlots bays = item.getUnlockableAugmentBays(backpack);
            Services.BACKPACK.openBackpackScreen(openingPlayer, inventory, ownerPlayer.getId(), backpackIndex, cols, rows, owner, slots, pagination, augments, title, bays, backpack.getOrDefault(ModDataComponents.COSMETIC_PROPERTIES, CosmeticProperties.DEFAULT).frame());
            return true;
        }
        if(Objects.equals(ownerPlayer, openingPlayer))
        {
            openBackpackManagement(ownerPlayer, false);
        }
        return false;
    }

    public static void openBackpackManagement(ServerPlayer player, boolean showInventoryButton)
    {
        UnlockableSlots slots = BackpackHelper.getBackpackUnlockableSlots(player);
        ModContainers.open(player, BACKPACK_MANAGEMENT_TRANSLATION, new ManagementContainerData(slots, showInventoryButton), (id, playerInventory, entity) -> {
            SimpleContainerData data = new SimpleContainerData(1);
            data.set(0, BackpackHelper.getFirstBackpackStack(player).isEmpty() ? 0 : 1);
            return new BackpackManagementMenu(id, player.getInventory(), new ManagementInventory(player), data, slots, showInventoryButton);
        });
    }

    @Nullable
    public UnlockableSlots getUnlockableSlots(ItemStack stack)
    {
        if(!stack.is(this))
            return null;

        if(Config.BACKPACK.inventory.slots.unlockAllSlots.get())
            return UnlockableSlots.ALL;

        // If missing, create the component
        UnlockableSlots slots = stack.get(ModDataComponents.UNLOCKABLE_SLOTS);
        if(slots == null)
        {
            slots = new UnlockableSlots(this.getColumnCount() * this.getRowCount());
            stack.set(ModDataComponents.UNLOCKABLE_SLOTS, slots);
            return slots;
        }

        // Update the max slots if the size is different
        int maxSlots = this.getColumnCount() * this.getRowCount();
        if(slots.getMaxSlots() != maxSlots)
        {
            slots = slots.setMaxSlots(maxSlots);
            stack.set(ModDataComponents.UNLOCKABLE_SLOTS, slots);
        }

        int initialUnlocked = Config.BACKPACK.inventory.slots.initialUnlockedSlots.get();
        UnlockableSlots before = slots;
        slots = BackpackHelper.unlockInitialSlots(slots, initialUnlocked);
        if(before != slots)
        {
            stack.set(ModDataComponents.UNLOCKABLE_SLOTS, slots);
        }

        return slots;
    }

    @Nullable
    public UnlockableSlots getUnlockableAugmentBays(ItemStack stack)
    {
        if(!stack.is(this))
            return null;

        if(Config.BACKPACK.augmentBays.unlockAllAugmentBays.get())
            return ALL_AUGMENT_BAYS;

        // If missing, create the component
        UnlockableSlots slots = stack.get(ModDataComponents.UNLOCKABLE_AUGMENT_BAYS);
        if(slots == null)
        {
            slots = new UnlockableSlots(this.getMaxAugmentBays(stack));
            stack.set(ModDataComponents.UNLOCKABLE_AUGMENT_BAYS, slots);
            return slots;
        }

        // Update the max bays if the size is different
        int maxBays = this.getMaxAugmentBays(stack);
        if(slots.getMaxSlots() != maxBays)
        {
            slots = slots.setMaxSlots(maxBays);
            stack.set(ModDataComponents.UNLOCKABLE_AUGMENT_BAYS, slots);
        }

        // Unlock the first augment bay if configured to do so
        if(Config.BACKPACK.augmentBays.unlockFirstAugmentBay.get())
        {
            if(!slots.isUnlocked(0))
            {
                slots = slots.unlockSlot(0);
                stack.set(ModDataComponents.UNLOCKABLE_AUGMENT_BAYS, slots);
            }
        }

        return slots;
    }
}
