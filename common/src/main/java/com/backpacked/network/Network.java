// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.network;

import com.backpacked.common.backpack.BackpackManager;
import com.backpacked.network.message.*;
import com.backpacked.network.play.ServerPlayHandler;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiConsumer;

public class Network
{
    public static void init()
    {
        PayloadTypeRegistry.clientboundConfiguration().register(MessageSyncBackpacks.TYPE, MessageSyncBackpacks.STREAM_CODEC);
        ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) -> {
            if(ServerConfigurationNetworking.canSend(handler, MessageSyncBackpacks.TYPE)) {
                ServerConfigurationNetworking.send(handler, BackpackManager.instance().getSyncMessage());
            }
        });

        serverbound(MessageOpenBackpack.TYPE, MessageOpenBackpack.STREAM_CODEC, ServerPlayHandler::handleOpenBackpack);
        serverbound(MessagePickpocketBackpack.TYPE, MessagePickpocketBackpack.STREAM_CODEC, ServerPlayHandler::handlePickpocketBackpack);
        serverbound(MessageNavigateBackpack.TYPE, MessageNavigateBackpack.STREAM_CODEC, ServerPlayHandler::handleNavigateBackpack);
        serverbound(MessageBackpackCosmetics.TYPE, MessageBackpackCosmetics.STREAM_CODEC, ServerPlayHandler::handleCustomiseBackpack);
        serverbound(MessageRequestCustomisation.TYPE, MessageRequestCustomisation.STREAM_CODEC, ServerPlayHandler::handleRequestCustomisation);
        serverbound(MessageRequestManagement.TYPE, MessageRequestManagement.STREAM_CODEC, ServerPlayHandler::handleRequestManagement);
        serverbound(MessageUnlockSlot.TYPE, MessageUnlockSlot.STREAM_CODEC, ServerPlayHandler::handleUnlockSlot);
        serverbound(MessageChangeAugment.TYPE, MessageChangeAugment.STREAM_CODEC, ServerPlayHandler::handleChangeAugment);
        serverbound(MessageSetAugmentState.TYPE, MessageSetAugmentState.STREAM_CODEC, ServerPlayHandler::handleSetAugmentState);
        serverbound(MessageUpdateAugment.TYPE, MessageUpdateAugment.STREAM_CODEC, ServerPlayHandler::handleUpdateAugment);
        serverbound(MessageRenameBackpack.TYPE, MessageRenameBackpack.STREAM_CODEC, ServerPlayHandler::handleRenameBackpack);
        serverbound(MessageSortBackpack.TYPE, MessageSortBackpack.STREAM_CODEC, ServerPlayHandler::handleSortBackpack);
        serverbound(MessageCheckShelfKey.TYPE, MessageCheckShelfKey.STREAM_CODEC, ServerPlayHandler::handleMessageCheckShelfKey);
        serverbound(MessageUnlockAugmentBay.TYPE, MessageUnlockAugmentBay.STREAM_CODEC, ServerPlayHandler::handleUnlockAugmentBay);

        PayloadTypeRegistry.clientboundPlay().register(MessageSyncUnlockTracker.TYPE, MessageSyncUnlockTracker.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageUnlockBackpack.TYPE, MessageUnlockBackpack.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageOpenCustomisation.TYPE, MessageOpenCustomisation.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageSyncVillagerBackpack.TYPE, MessageSyncVillagerBackpack.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageSyncUnlockSlot.TYPE, MessageSyncUnlockSlot.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageLootboundTakeItem.TYPE, MessageLootboundTakeItem.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageSyncAugmentChange.TYPE, MessageSyncAugmentChange.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageFarmhandPlant.TYPE, MessageFarmhandPlant.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageShelfPlaceAnimation.TYPE, MessageShelfPlaceAnimation.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageResponseShelfKey.TYPE, MessageResponseShelfKey.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageSyncUnlockAugmentBay.TYPE, MessageSyncUnlockAugmentBay.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MessageShowEquipHint.TYPE, MessageShowEquipHint.STREAM_CODEC);
    }

    private static <T extends CustomPacketPayload> void serverbound(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler)
    {
        PayloadTypeRegistry.serverboundPlay().register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (message, context) -> handler.accept(message, context.player()));
    }
}
