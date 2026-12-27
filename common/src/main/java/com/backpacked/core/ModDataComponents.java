// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.core;

import com.backpacked.common.augment.Augments;
import com.backpacked.common.augment.SavedAugments;
import com.backpacked.common.backpack.CosmeticProperties;
import com.backpacked.common.backpack.UnlockableSlots;
import com.backpacked.util.Utils;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.component.DataComponentType;

public class ModDataComponents
{
    public static final DataComponentType<CosmeticProperties> COSMETIC_PROPERTIES = register("cosmetic_properties", CosmeticProperties.CODEC, CosmeticProperties.STREAM_CODEC);

    public static final DataComponentType<UnlockableSlots> UNLOCKABLE_SLOTS = register("unlockable_slots", UnlockableSlots.CODEC, UnlockableSlots.STREAM_CODEC);

    public static final DataComponentType<UnlockableSlots> UNLOCKABLE_AUGMENT_BAYS = register("unlockable_augment_bays", UnlockableSlots.CODEC, UnlockableSlots.STREAM_CODEC);

    public static final DataComponentType<Augments> AUGMENTS = register("augments", Augments.CODEC, Augments.STREAM_CODEC);

    public static final DataComponentType<SavedAugments> SAVED_AUGMENTS = register("saved_augments", SavedAugments.CODEC, SavedAugments.STREAM_CODEC);

    public static void init() {}

    private static <T> DataComponentType<T> register(String name, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec)
    {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Utils.id(name), DataComponentType.<T>builder().persistent(codec).networkSynchronized(streamCodec).build());
    }
}
