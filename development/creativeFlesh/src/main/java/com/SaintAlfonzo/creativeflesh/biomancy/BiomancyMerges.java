// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.biomancy;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The two Biomancy merges (plan_creative_flesh.md section 6): Flesh Bits -> Flesh Slice ({@code flesh_that_hates:flesh},
 * R21) and Sinew -> Elastic Fibers (R23). Recipes are swapped in Biomancy's pack ({@code pack/BiomancyPackResources}),
 * code that hands out the purged items in the {@code mixin.biomancy} mixins, which read the survivors here.
 */
public final class BiomancyMerges {

	public static final ResourceLocation FLESH_BITS = new ResourceLocation("biomancy", "flesh_bits");
	public static final ResourceLocation MOB_SINEW = new ResourceLocation("biomancy", "mob_sinew");
	public static final ResourceLocation FLESH_SLICE = new ResourceLocation("flesh_that_hates", "flesh");
	public static final ResourceLocation ELASTIC_FIBERS = new ResourceLocation("biomancy", "elastic_fibers");

	/** Survivors as registry objects, for code that read Biomancy's {@code ModItems} fields (filled once items exist). */
	public static final RegistryObject<Item> FLESH_SLICE_ITEM = RegistryObject.create(FLESH_SLICE, ForgeRegistries.ITEMS);
	public static final RegistryObject<Item> ELASTIC_FIBERS_ITEM = RegistryObject.create(ELASTIC_FIBERS, ForgeRegistries.ITEMS);

	private BiomancyMerges() {
	}

	/** A recipe's JSON text with the purged ids replaced by the survivors (quoted ids only, so no partial match). */
	public static String swapIds(String json) {
		return json.replace('"' + FLESH_BITS.toString() + '"', '"' + FLESH_SLICE.toString() + '"')
				.replace('"' + MOB_SINEW.toString() + '"', '"' + ELASTIC_FIBERS.toString() + '"');
	}
}
