// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat.jei;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;

import com.SaintAlfonzo.creativecommon.effect.EffectRules;
import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.mojang.logging.LogUtils;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Hides every JEI entry of a potion that only has effects Creative Common removes ({@code [effects] removed}): potion,
 * splash and lingering bottles, tipped arrows, tipped bamboo spikes, potion buckets and bundles, potion fluids. An entry
 * counts when a {@code Potion} tag anywhere in its NBT names such a potion. Runs on every JEI start.
 */
@JeiPlugin
public class RemovedEffectsJEI implements IModPlugin {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final ResourceLocation ID = new ResourceLocation(CreativeCompat.MOD_ID, "removed_effects");

	@Override
	public ResourceLocation getPluginUid() {
		return ID;
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime runtime) {
		JeiGate.run("removedEffects", () -> hide(runtime.getIngredientManager()));
	}

	private static void hide(IIngredientManager ingredients) {
		Set<String> gone = new HashSet<>();
		for (Potion potion : ForgeRegistries.POTIONS) {
			ResourceLocation id = ForgeRegistries.POTIONS.getKey(potion);
			if (id != null && !potion.getEffects().isEmpty()
					&& potion.getEffects().stream().allMatch(e -> EffectRules.isRemoved(e.getEffect()))) {
				gone.add(id.toString());
			}
		}
		if (gone.isEmpty()) return;
		List<ItemStack> items = ingredients.getAllIngredients(VanillaTypes.ITEM_STACK).stream()
				.filter(s -> s.hasTag() && names(s.getTag(), gone)).toList();
		List<FluidStack> fluids = ingredients.getAllIngredients(ForgeTypes.FLUID_STACK).stream()
				.filter(s -> s.hasTag() && names(s.getTag(), gone)).toList();
		if (!items.isEmpty()) ingredients.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, items);
		if (!fluids.isEmpty()) ingredients.removeIngredientsAtRuntime(ForgeTypes.FLUID_STACK, fluids);
		LOGGER.info("[jei] hid {} item(s) and {} fluid(s) of {} removed potion(s)", items.size(), fluids.size(), gone.size());
	}

	/** True when a {@code Potion} string at any depth of the compound is one of the ids. */
	private static boolean names(CompoundTag tag, Set<String> ids) {
		for (String key : tag.getAllKeys()) {
			Tag value = tag.get(key);
			if (value instanceof CompoundTag inner) {
				if (names(inner, ids)) return true;
			} else if (key.equals("Potion") && value != null && ids.contains(value.getAsString())) {
				return true;
			}
		}
		return false;
	}
}
