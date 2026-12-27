package com.backpacked.core;

import com.mojang.serialization.Codec;
import com.backpacked.common.BackpackedCodecs;
import com.backpacked.common.backpack.CosmeticProperties;
import com.backpacked.common.backpack.UnlockableSlots;
import com.backpacked.data.pickpocket.TraderPickpocketing;
import com.backpacked.data.unlock.UnlockTracker;
import com.backpacked.util.Utils;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.NonNullList;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ModAttachments
{
    public static final AttachmentType<Integer> SELECTED_BACKPACK = saved("selected_backpack", Codec.INT, () -> 0, builder ->
        builder.copyOnDeath().syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.targetOnly()));

    public static final AttachmentType<ItemStack> BACKPACK = saved("backpack", ItemStack.OPTIONAL_CODEC, () -> ItemStack.EMPTY,
        AttachmentRegistry.Builder::copyOnDeath);

    public static final AttachmentType<NonNullList<ItemStack>> BACKPACKS = saved("backpacks", BackpackedCodecs.BACKPACK_LIST, () -> NonNullList.withSize(1, ItemStack.EMPTY),
        AttachmentRegistry.Builder::copyOnDeath);

    public static final AttachmentType<Optional<CosmeticProperties>> COSMETIC_PROPERTIES = AttachmentRegistry.create(Utils.id("cosmetic_backpack"), builder ->
        builder.initializer(Optional::empty).copyOnDeath().syncWith(CosmeticProperties.STREAM_CODEC.apply(ByteBufCodecs::optional), AttachmentSyncPredicate.all()));

    public static final AttachmentType<UnlockTracker> UNLOCK_TRACKER = saved("unlock_tracker", UnlockTracker.CODEC, UnlockTracker::new, builder ->
        builder.copyOnDeath().syncWith(UnlockTracker.STREAM_CODEC, AttachmentSyncPredicate.targetOnly()));

    public static final AttachmentType<UnlockableSlots> UNLOCKABLE_BACKPACK_SLOTS = saved("unlockable_backpack_slots", UnlockableSlots.CODEC, () -> new UnlockableSlots(1),
        AttachmentRegistry.Builder::copyOnDeath);

    public static final AttachmentType<TraderPickpocketing> TRADER_PICKPOCKETING = saved("trader_pickpocketing", TraderPickpocketing.CODEC, TraderPickpocketing::new, builder ->
        builder.syncWith(TraderPickpocketing.STREAM_CODEC, AttachmentSyncPredicate.all()));

    public static final AttachmentType<Integer> IMMORTAL_COOLDOWN = saved("immortal_cooldown", Codec.INT, () -> 0, builder ->
        builder.copyOnDeath().syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.targetOnly()));

    public static final AttachmentType<Integer> BACKPACK_SCALE = AttachmentRegistry.create(Utils.id("backpack_scale"), builder ->
        builder.initializer(() -> 0).syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.all()));

    public static void init() {}

    /**
     * Syncs a value that was changed in place. Fabric only syncs when the attached value is
     * replaced by a different one, so it has to be detached first.
     */
    public static <T> void syncMutated(Entity entity, AttachmentType<T> type)
    {
        entity.setAttached(type, entity.removeAttached(type));
    }

    private static <T> AttachmentType<T> saved(String name, Codec<T> codec, Supplier<T> initializer, Consumer<AttachmentRegistry.Builder<T>> options)
    {
        return AttachmentRegistry.create(Utils.id(name), builder -> options.accept(builder.initializer(initializer).persistent(codec)));
    }
}
