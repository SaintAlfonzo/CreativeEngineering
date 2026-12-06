// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.corpse.BareStray;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * The bare flag of a stray risen from a frozen corpse ({@link BareStray}; corpse/FrozenCorpses). Stray declares
 * none of these methods, so they are added as overrides that call up; reobf renames them like any Entity subclass
 * method (as CorpseNameMixin's). Saved as {@code CreativeCompatBare}. Applied only with the Corpse mod
 * (CompatMixinPlugin).
 */
@Mixin(value = Stray.class, remap = false)
public abstract class StrayBareMixin extends AbstractSkeleton implements BareStray {

	@Unique
	private static final EntityDataAccessor<Boolean> creativecompat$BARE = SynchedEntityData.defineId(Stray.class, EntityDataSerializers.BOOLEAN);

	private StrayBareMixin(EntityType<? extends AbstractSkeleton> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(creativecompat$BARE, false);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		if (creativecompat$bare()) tag.putBoolean("CreativeCompatBare", true);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		creativecompat$setBare(tag.getBoolean("CreativeCompatBare"));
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
