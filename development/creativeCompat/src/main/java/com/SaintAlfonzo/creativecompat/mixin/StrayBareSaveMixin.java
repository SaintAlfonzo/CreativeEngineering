// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.corpse.BareStray;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Saves and loads the bare flag of a risen stray ({@link BareStray}, StrayBareMixin) as {@code CreativeCompatBare}.
 * Injected into Mob's save methods (Stray and AbstractSkeleton do not declare both) instead of overriding them in
 * Stray, which other mods' Stray mixins could drop (corpses #10). SRG names, remap = false. Applied only with the
 * Corpse mod (CompatMixinPlugin).
 */
@Mixin(value = Mob.class, remap = false)
public abstract class StrayBareSaveMixin {
	@Inject(method = "m_7380_(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"), remap = false)
	private void creativecompat$saveBare(CompoundTag tag, CallbackInfo ci) {
		if ((Object) this instanceof BareStray bare && bare.creativecompat$bare()) tag.putBoolean("CreativeCompatBare", true);
	}

	@Inject(method = "m_7378_(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"), remap = false)
	private void creativecompat$loadBare(CompoundTag tag, CallbackInfo ci) {
		if ((Object) this instanceof BareStray bare && tag.getBoolean("CreativeCompatBare")) bare.creativecompat$setBare(true);
	}
}
