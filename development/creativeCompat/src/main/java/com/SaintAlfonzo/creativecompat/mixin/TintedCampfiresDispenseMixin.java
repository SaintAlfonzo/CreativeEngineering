// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tinted Campfires 1.2.9 registers its own flint and steel dispenser behavior (ruling DF1, {@code misc-gameplay #4}):
 * it lights an unlit tinted campfire, and for any other target it hands the stack to a plain
 * {@link DefaultDispenseItemBehavior}, which throws the flint and steel out. So a dispenser no longer lit fire, TNT,
 * candles or vanilla campfires. The behavior is built just before Tinted Campfires registers it, so the constructor
 * keeps the flint and steel behavior registered until then (vanilla's, or another mod's), and both fallback calls go
 * to that one instead.
 */
@Pseudo
@Mixin(targets = "com.cozary.tintedcampfires.dispenser.CampfireDispenseBehavior", remap = false)
public abstract class TintedCampfiresDispenseMixin {

	@Unique
	private DispenseItemBehavior creativeengineering$previous;

	@Inject(method = "<init>", at = @At("TAIL"), remap = false, require = 1)
	private void creativeengineering$keepPrevious(CallbackInfo ci) {
		Map<Item, DispenseItemBehavior> registry =
				ObfuscationReflectionHelper.getPrivateValue(DispenserBlock.class, null, "f_52661_"); // DISPENSER_REGISTRY
		DispenseItemBehavior prev = registry == null ? null : registry.get(Items.FLINT_AND_STEEL);
		if (prev != null && !prev.getClass().getName().equals("com.cozary.tintedcampfires.dispenser.CampfireDispenseBehavior")) {
			creativeengineering$previous = prev;
		}
	}

	@Redirect(method = "m_7498_", remap = false, require = 1,
			at = @At(value = "INVOKE", remap = false,
					target = "Lnet/minecraft/core/dispenser/DefaultDispenseItemBehavior;m_6115_(Lnet/minecraft/core/BlockSource;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack creativeengineering$vanillaFallback(DefaultDispenseItemBehavior fallback, BlockSource source, ItemStack stack) {
		DispenseItemBehavior prev = creativeengineering$previous;
		return prev != null ? prev.dispense(source, stack) : fallback.dispense(source, stack);
	}
}
