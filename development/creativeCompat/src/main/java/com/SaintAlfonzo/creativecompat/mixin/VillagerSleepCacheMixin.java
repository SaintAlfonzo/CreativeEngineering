package com.SaintAlfonzo.creativecompat.mixin;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cached villager sleeping flag (plan_load_tick_perf.md P3). Room For Two's {@code Entity#getBoundingBox} hook calls
 * {@code Villager#isSleeping} on every bounding box read of every villager (vanilla and MCA, which extends
 * {@link Villager}), and vanilla answers it with a locked synced-data read of the sleeping position.
 * <ul>
 *   <li>HEAD of {@code onSyncedDataUpdated} ({@code m_7350_}): when the key is the sleeping position
 *       ({@code SLEEPING_POS_ID}, {@code f_20942_}), store whether it is present. Vanilla calls this after every change
 *       of the value on the server ({@code SynchedEntityData#set}, so NBT load, {@code startSleeping} and
 *       {@code stopSleeping} too) and on the client for every synced value ({@code assignValues}); MCA's override
 *       calls super.</li>
 *   <li>HEAD of {@code isSleeping} ({@code m_5803_}): villagers return the stored flag. Other living entities keep
 *       vanilla's read.</li>
 * </ul>
 * Gated on Room For Two ({@code CompatMixinPlugin}). SRG names, {@code remap = false}.
 */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class VillagerSleepCacheMixin {

	@Shadow
	@Final
	private static EntityDataAccessor<Optional<BlockPos>> f_20942_; // SLEEPING_POS_ID

	@Shadow
	public abstract Optional<BlockPos> m_21257_(); // getSleepingPos

	@Unique
	private boolean creativecompat$sleeping;

	@Inject(method = "m_7350_", at = @At("HEAD"))
	private void creativecompat$sleepingChanged(EntityDataAccessor<?> key, CallbackInfo ci) {
		if (f_20942_.equals(key)) creativecompat$sleeping = m_21257_().isPresent();
	}

	@Inject(method = "m_5803_", at = @At("HEAD"), cancellable = true)
	private void creativecompat$cachedSleeping(CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof Villager) cir.setReturnValue(creativecompat$sleeping);
	}
}
