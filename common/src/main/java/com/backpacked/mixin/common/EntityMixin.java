// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.inventory.BackpackedInventoryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueOutput;
import com.backpacked.common.IMovedAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin implements IMovedAccess
{
    @Unique
    public boolean ko_backpacked$Moved;

    @Inject(method = "tick", at = @At(value = "HEAD"))
    public void ko_backpacked$TickHead(CallbackInfo ci)
    {
        this.ko_backpacked$Moved = false;
    }

    @Inject(method = "applyMovementEmissionAndPlaySound", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/entity/Entity;nextStep()F"))
    public void ko_backpacked$MoveStep(Entity.MovementEmission emission, Vec3 p_365141_, BlockPos p_365493_, BlockState p_365295_, CallbackInfo ci)
    {
        this.ko_backpacked$Moved = true;
    }

    @Override
    public boolean ko_backpacked$Moved()
    {
        return this.ko_backpacked$Moved;
    }

    /* Fabric writes the attachments before addAdditionalSaveData is called, so it has to happen earlier */
    @Inject(method = "saveWithoutId", at = @At(value = "HEAD"))
    private void ko_backpacked$SaveBackpackInventories(ValueOutput output, CallbackInfo ci)
    {
        if((Object) this instanceof ServerPlayer player)
        {
            ((BackpackedInventoryAccess) player).ko_backpacked$SaveBackpackInventories();
        }
    }
}
