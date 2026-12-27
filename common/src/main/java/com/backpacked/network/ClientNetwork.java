package com.backpacked.network;

import com.backpacked.client.ClientRegistry;
import com.backpacked.network.message.*;
import com.backpacked.network.play.ClientPlayHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class ClientNetwork
{
    public static void init()
    {
        // Configuration payloads may be handled outside the client thread
        ClientConfigurationNetworking.registerGlobalReceiver(MessageSyncBackpacks.TYPE, (message, context) ->
            context.client().execute(() -> ClientRegistry.instance().updateBackpacks(message.backpacks())));

        ClientPlayNetworking.registerGlobalReceiver(MessageSyncUnlockTracker.TYPE, (message, context) -> ClientPlayHandler.handleSyncUnlockTracker(message));
        ClientPlayNetworking.registerGlobalReceiver(MessageUnlockBackpack.TYPE, (message, context) -> ClientPlayHandler.handleUnlockBackpack(message));
        ClientPlayNetworking.registerGlobalReceiver(MessageOpenCustomisation.TYPE, (message, context) -> ClientPlayHandler.handleOpenCustomisation(message));
        ClientPlayNetworking.registerGlobalReceiver(MessageSyncVillagerBackpack.TYPE, (message, context) -> ClientPlayHandler.handleSyncVillagerBackpack(message));
        ClientPlayNetworking.registerGlobalReceiver(MessageSyncUnlockSlot.TYPE, (message, context) -> ClientPlayHandler.handleUnlockSlot(message));
        ClientPlayNetworking.registerGlobalReceiver(MessageLootboundTakeItem.TYPE, (message, context) -> ClientPlayHandler.handleLootboundTakeItem(message));
        ClientPlayNetworking.registerGlobalReceiver(MessageSyncAugmentChange.TYPE, (message, context) -> ClientPlayHandler.handleSyncAugmentChange(message));
        ClientPlayNetworking.registerGlobalReceiver(MessageFarmhandPlant.TYPE, (message, context) -> ClientPlayHandler.handleFarmhandPlant(message));
        ClientPlayNetworking.registerGlobalReceiver(MessageShelfPlaceAnimation.TYPE, (message, context) -> ClientPlayHandler.handleMessageShelfPlaceAnimation(message));
        ClientPlayNetworking.registerGlobalReceiver(MessageResponseShelfKey.TYPE, (message, context) -> ClientPlayHandler.handleMessageResponseShelfKey(message));
        ClientPlayNetworking.registerGlobalReceiver(MessageSyncUnlockAugmentBay.TYPE, (message, context) -> ClientPlayHandler.handleUnlockAugmentBay(message));
        ClientPlayNetworking.registerGlobalReceiver(MessageShowEquipHint.TYPE, (message, context) -> ClientPlayHandler.handleMessageShowEquipHint(message));
    }
}
