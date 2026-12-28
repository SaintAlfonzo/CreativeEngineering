// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.corpse.BareStray;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The bare flag of a stray risen from a frozen corpse ({@link BareStray}; corpse/FrozenCorpses). The key is defined
 * at the end of Stray's constructor, not in a {@code defineSynchedData} override: other mods (Supplementaries,
 * Survivality) mix Stray too, and an override added by two mixins keeps only one of them, which left this key
 * undefined and crashed {@code setBare} (corpses #10). Saved by {@link StrayBareSaveMixin}. Applied only with
 * the Corpse mod (CompatMixinPlugin).
 */
@Mixin(value = Stray.class, remap = false)
public abstract class StrayBareMixin extends AbstractSkeleton implements BareStray {
	@Unique
	private static final EntityDataAccessor<Boolean> creativecompat$BARE = SynchedEntityData.defineId(Stray.class, EntityDataSerializers.BOOLEAN);

	private StrayBareMixin(EntityType<? extends AbstractSkeleton> type, Level level) {
		super(type, level);
	}

	@Inject(method = "<init>", at = @At("RETURN"), remap = false)
	private void creativecompat$defineBare(EntityType<?> type, Level level, CallbackInfo ci) {
		this.entityData.define(creativecompat$BARE, false);
	}

	@Override
	public boolean creativecompat$bare() {
		return this.entityData.get(creativecompat$BARE);
	}

	@Override
	public void creativecompat$setBare(boolean bare) {
		this.entityData.set(creativecompat$BARE, bare);
	}
}
