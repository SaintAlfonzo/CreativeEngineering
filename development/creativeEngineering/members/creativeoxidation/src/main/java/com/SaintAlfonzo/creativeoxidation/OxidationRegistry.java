// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation;

import com.SaintAlfonzo.creativeoxidation.cauldron.CopperCauldronBlock;
import com.SaintAlfonzo.creativeoxidation.cauldron.CopperCauldronBlock.Content;
import com.SaintAlfonzo.creativeoxidation.spray.CopperSprayItem;
import com.SaintAlfonzo.creativeoxidation.spray.SprayFluidType;
import com.SaintAlfonzo.creativeoxidation.spray.Treatment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Creative Oxidation's own content: the copper cauldron (blocks/new #16), the two sprays and their mixtures (mod-integration #226). */
public final class OxidationRegistry {
	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeOxidation.MOD_ID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeOxidation.MOD_ID);
	private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, CreativeOxidation.MOD_ID);
	private static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, CreativeOxidation.MOD_ID);
	private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, CreativeOxidation.MOD_ID);

	public static final RegistryObject<Block> COPPER_CAULDRON = BLOCKS.register("copper_cauldron", () -> new CopperCauldronBlock(
			BlockBehaviour.Properties.of(Material.METAL, MaterialColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(2.0F)
					.sound(SoundType.COPPER).noOcclusion()
					.lightLevel(state -> CopperCauldronBlock.holds(state, Content.LAVA) ? 15 : 0)));

	public static final RegistryObject<Item> COPPER_COATING = ITEMS.register("copper_coating", () -> spray(Treatment.WAX));
	public static final RegistryObject<Item> OXIDIZER = ITEMS.register("oxidizer", () -> spray(Treatment.OXIDIZE));
	public static final RegistryObject<SoundEvent> SPRAY_USE = SOUNDS.register("spray_use",
			() -> new SoundEvent(new ResourceLocation(CreativeOxidation.MOD_ID, "spray_use")));

	/** The spray mixtures: no bucket and no block in the world. */
	public static final RegistryObject<Fluid> COPPER_COATING_MIXTURE = mixture("copper_coating_mixture", 0xFFD68135);
	public static final RegistryObject<Fluid> OXIDIZER_MIXTURE = mixture("oxidizer_mixture", 0xFF268B78);

	static {
		ITEMS.register("copper_cauldron", () -> new BlockItem(COPPER_CAULDRON.get(), new Item.Properties().tab(CreativeModeTab.TAB_BREWING)));
	}

	private OxidationRegistry() {
	}

	private static Item spray(Treatment treatment) {
		return new CopperSprayItem(treatment, new Item.Properties().durability(128).tab(CreativeModeTab.TAB_TOOLS));
	}

	private static RegistryObject<Fluid> mixture(String name, int tint) {
		RegistryObject<FluidType> type = FLUID_TYPES.register(name, () -> new SprayFluidType(tint));
		ResourceLocation still = new ResourceLocation(CreativeOxidation.MOD_ID, name);
		ResourceLocation flowing = new ResourceLocation(CreativeOxidation.MOD_ID, "flowing_" + name);
		ForgeFlowingFluid.Properties properties = new ForgeFlowingFluid.Properties(type,
				RegistryObject.create(still, ForgeRegistries.FLUIDS), RegistryObject.create(flowing, ForgeRegistries.FLUIDS));
		FLUIDS.register("flowing_" + name, () -> new ForgeFlowingFluid.Flowing(properties));
		return FLUIDS.register(name, () -> new ForgeFlowingFluid.Source(properties));
	}

	static void register(IEventBus modBus) {
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		SOUNDS.register(modBus);
		FLUID_TYPES.register(modBus);
		FLUIDS.register(modBus);
	}
}
