// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.mixin.common;

import com.backpacked.common.MovementType;
import com.backpacked.common.augment.AugmentHandler;
import com.backpacked.common.challenge.impl.KillMobChallenge;
import com.backpacked.event.BackpackedEvents;
import com.backpacked.event.BackpackedInteractAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin implements BackpackedInteractAccess
{
    @Unique
    public List<Identifier> ko_backpacked$CapturedInteractIds = new ArrayList<>();

    @Override
    public List<Identifier> getBackpacked$CapturedInteractIds()
    {
        return this.ko_backpacked$CapturedInteractIds;
    }

    @Unique
    private void ko_backpacked$PlayerTravelEvent(double dx, double dy, double dz, MovementType type)
    {
        Player player = (Player) (Object) this;
        if(player.level().isClientSide())
            return;
        double distanceSquared = dx * dx + dy * dy + dz * dz;
        BackpackedEvents.PLAYER_TRAVEL.invoker().handle((ServerPlayer) player, distanceSquared, type);
    }

    @Inject(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;awardStat(Lnet/minecraft/resources/Identifier;I)V", ordinal = 0))
    private void ko_backpacked$MovementSwim(double dx, double dy, double dz, CallbackInfo ci)
    {
        this.ko_backpacked$PlayerTravelEvent(dx, dy, dz, MovementType.SWIM);
    }

    @Inject(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;awardStat(Lnet/minecraft/resources/Identifier;I)V", ordinal = 1))
    private void ko_backpacked$MovementWalkUnderwater(double dx, double dy, double dz, CallbackInfo ci)
    {
        this.ko_backpacked$PlayerTravelEvent(dx, dy, dz, MovementType.WALK_UNDERWATER);
    }

    @Inject(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;awardStat(Lnet/minecraft/resources/Identifier;I)V", ordinal = 2))
    private void ko_backpacked$MovementWalkOnWater(double dx, double dy, double dz, CallbackInfo ci)
    {
        this.ko_backpacked$PlayerTravelEvent(dx, 0, dz, MovementType.WALK_ON_WATER);
    }

    @Inject(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;awardStat(Lnet/minecraft/resources/Identifier;I)V", ordinal = 3))
    private void ko_backpacked$MovementClimb(double dx, double dy, double dz, CallbackInfo ci)
    {
        this.ko_backpacked$PlayerTravelEvent(0, dy, 0, MovementType.CLIMB);
    }

    @Inject(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;awardStat(Lnet/minecraft/resources/Identifier;I)V", ordinal = 4))
    private void ko_backpacked$MovementSprint(double dx, double dy, double dz, CallbackInfo ci)
    {
        this.ko_backpacked$PlayerTravelEvent(dx, 0, dz, MovementType.SPRINT);
    }

    @Inject(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;awardStat(Lnet/minecraft/resources/Identifier;I)V", ordinal = 5))
    private void ko_backpacked$MovementSneak(double dx, double dy, double dz, CallbackInfo ci)
    {
        this.ko_backpacked$PlayerTravelEvent(dx, 0, dz, MovementType.SNEAK);
    }

    @Inject(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;awardStat(Lnet/minecraft/resources/Identifier;I)V", ordinal = 6))
    private void ko_backpacked$MovementWalk(double dx, double dy, double dz, CallbackInfo ci)
    {
        this.ko_backpacked$PlayerTravelEvent(dx, 0, dz, MovementType.WALK);
    }

    @Inject(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;awardStat(Lnet/minecraft/resources/Identifier;I)V", ordinal = 7))
    private void ko_backpacked$MovementElytraFlying(double dx, double dy, double dz, CallbackInfo ci)
    {
        this.ko_backpacked$PlayerTravelEvent(dx, dy, dz, MovementType.ELYTRA_FLY);
    }

    @Inject(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;awardStat(Lnet/minecraft/resources/Identifier;I)V", ordinal = 8))
    private void ko_backpacked$MovementFlying(double dx, double dy, double dz, CallbackInfo ci)
    {
        this.ko_backpacked$PlayerTravelEvent(dx, 0, dz, MovementType.FLY);
    }

    @Inject(method = "checkMovementStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;awardStat(Lnet/minecraft/resources/Identifier;I)V", ordinal = 8))
    private void ko_backpacked$MovementFall(double dx, double dy, double dz, CallbackInfo ci)
    {
        this.ko_backpacked$PlayerTravelEvent(0, dy, 0, MovementType.FALL);
    }

    @Inject(method = "checkRidingStatistics", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getVehicle()Lnet/minecraft/world/entity/Entity;", ordinal = 0))
    private void ko_backpacked$MovementVehicle(double dx, double dy, double dz, CallbackInfo ci)
    {
        this.ko_backpacked$PlayerTravelEvent(dx, dy, dz, MovementType.VEHICLE);
    }

    @Inject(method = "onChangedBlock", at = @At(value = "TAIL"))
    private void ko_backpacked$ExploreBiome(ServerLevel level, BlockPos pos, CallbackInfo ci)
    {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if(!player.isSpectator())
        {
            level.getBiome(pos).unwrapKey().ifPresent(biome -> BackpackedEvents.EXPLORE_UPDATE.invoker().handle(biome, player));
        }
    }

    @Inject(method = "onChangedBlock", at = @At(value = "TAIL"))
    private void ko_backpacked$TryAndPlaceTorch(ServerLevel level, BlockPos pos, CallbackInfo ci)
    {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if(player.isSpectator())
            return;
        int brightness = level.getMaxLocalRawBrightness(pos);
        AugmentHandler.onPlayerChangedBlockPos(player, level, pos, brightness);
    }

    @Inject(method = "die", at = @At(value = "TAIL"))
    private void ko_backpacked$OnDeath(DamageSource source, CallbackInfo ci)
    {
        ServerPlayer player = (ServerPlayer) (Object) this;
        KillMobChallenge.Tracker.onLivingEntityDeath(player, source);
    }
}
