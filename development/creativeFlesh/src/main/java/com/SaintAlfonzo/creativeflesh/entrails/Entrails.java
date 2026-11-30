// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.entrails;

import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Entrails as a Visceral Heap material (plan_flesh_that_hates.md 3.7, R11 to R14; plan_creative_flesh.md D5). Architects'
 * Palette's set ({@code entrails}, {@code _slab}, {@code _stairs}, {@code _vertical_slab}) takes Porous Flesh's values:
 *
 * <ul>
 *   <li>strength 0.4, BOP flesh sounds, honey jump factor: {@code kubejs/startup_scripts/changes/block_properties.js};</li>
 *   <li>map color (KubeJS has no setter): copied from Porous Flesh onto every state here, at common setup;</li>
 *   <li>x0.95 horizontal slowdown on step and BOP's dripping blood: {@code mixin/entrails/} (the stairs are vanilla
 *   {@code StairBlock}, which hands both to the Entrails block);</li>
 *   <li>walk tier, wall slide, carver, axe and Item Physic tags: the pack's tag scripts, gated on {@code creativeflesh};</li>
 *   <li>worldgen: the surface rule band and {@link EntrailsVeinFeature} (wall lines), an ore feature (globs).</li>
 * </ul>
 */
public final class Entrails {

	public static final List<ResourceLocation> BLOCKS = List.of(
			new ResourceLocation("architects_palette", "entrails"),
			new ResourceLocation("architects_palette", "entrails_slab"),
			new ResourceLocation("architects_palette", "entrails_stairs"),
			new ResourceLocation("architects_palette", "entrails_vertical_slab"));

	public static final ResourceLocation POROUS_FLESH = new ResourceLocation("biomesoplenty", "porous_flesh");

	/** BOP {@code FleshBlock.stepOn}: horizontal motion x this on every step. */
	public static final double STEP_SLOWDOWN = 0.95;

	private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, CreativeFlesh.MOD_ID);

	public static final RegistryObject<EntrailsVeinFeature> WALL_VEINS = FEATURES.register("entrails_wall_veins", EntrailsVeinFeature::new);

	private Entrails() {}

	public static void register(IEventBus modBus) {
		FEATURES.register(modBus);
		modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(Entrails::copyMapColor));
	}

	/** {@code BlockStateBase.materialColor} ({@code f_60598_}) of every Entrails state = Porous Flesh's. */
	static void copyMapColor() {
		Block porous = ForgeRegistries.BLOCKS.getValue(POROUS_FLESH);
		if (porous == null || !ForgeRegistries.BLOCKS.containsKey(POROUS_FLESH)) return;
		try {
			Field field = ObfuscationReflectionHelper.findField(BlockBehaviour.BlockStateBase.class, "f_60598_");
			MaterialColor color = (MaterialColor) field.get(porous.defaultBlockState());
			int changed = 0;
			for (ResourceLocation id : BLOCKS) {
				if (!ForgeRegistries.BLOCKS.containsKey(id)) continue;
				for (BlockState state : ForgeRegistries.BLOCKS.getValue(id).getStateDefinition().getPossibleStates()) {
					field.set(state, color);
					changed++;
				}
			}
			CreativeFlesh.LOGGER.info("[creativeflesh] Entrails: Porous Flesh map color on {} states", changed);
		} catch (ReflectiveOperationException | RuntimeException e) {
			CreativeFlesh.LOGGER.warn("[creativeflesh] Entrails: map color not copied: {}", e.toString());
		}
	}
}
