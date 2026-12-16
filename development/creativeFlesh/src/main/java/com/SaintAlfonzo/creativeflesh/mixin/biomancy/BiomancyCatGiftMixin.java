// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.biomancy;

import com.github.elenterius.biomancy.init.ModItems;
import com.github.elenterius.biomancy.loot.CatMorningGiftLootModifier;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Biomancy's share of a cat's morning gifts is Sharp Claws and Sharp Fangs only (cat_gifts/audit.md G1): a claw or a
 * fang where it gave Flesh Bits, and no Biotic Matter beside a String.
 */
@Mixin(value = CatMorningGiftLootModifier.class, remap = false)
public abstract class BiomancyCatGiftMixin {

	@Redirect(method = "doApply", at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.GETSTATIC,
			target = "Lcom/github/elenterius/biomancy/init/ModItems;FLESH_BITS:Lnet/minecraftforge/registries/RegistryObject;"))
	private RegistryObject<?> creativeflesh$clawOrFang() {
		return ThreadLocalRandom.current().nextBoolean() ? ModItems.MOB_CLAW : ModItems.MOB_FANG;
	}

	@ModifyConstant(method = "doApply", constant = @Constant(floatValue = 0.2F))
	private float creativeflesh$noBioticMatter(float chance) {
		return 0;
	}
}
