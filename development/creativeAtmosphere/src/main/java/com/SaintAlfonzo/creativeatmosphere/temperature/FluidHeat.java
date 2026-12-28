// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Fluid temperatures (plan_cold_sweat.md 2.10; row temperature #13): the {@code [temperature.water] fluids} table first
 * (chocolate, honey and milk warm, lava burning), water at the water temperature ({@link WaterTemp}), other fluids by
 * their own temperature (Forge kelvin through the display mapping); a fluid left at Forge's default 300 K gives off
 * nothing. Tanks and pipes give off their fluid's temperature ({@link #blockEntity}), stored water nothing
 * ({@link #stored}): Create tanks per block, only the
 * blocks the fluid level reaches; other tanks by how full they are; Create pipes by the fluid they carry; Power Grid
 * devices by their own heat (ThermalBehaviour, in Celsius).
 */
public final class FluidHeat {

	private FluidHeat() {}

	private record Rule(@Nullable Fluid fluid, @Nullable TagKey<Fluid> tag, double value) {}

	private static volatile List<Rule> rules;
	private static final Map<Fluid, Double> FLUIDS = new ConcurrentHashMap<>();
	/** 0 unknown, 1 nothing, 2 fluid handler, 3 Create tank, 4 Create pipe, 5 Power Grid thermal device. */
	private static final Map<BlockEntityType<?>, Byte> TYPES = new ConcurrentHashMap<>();
	private static volatile TagKey<Fluid> sticky;

	public static void onConfig() {
		rules = null;
		sticky = null;
		FLUIDS.clear();
		TYPES.clear();
	}

	public static void onTags() {
		FLUIDS.clear();
	}

	private static List<Rule> rules() {
		List<Rule> r = rules;
		if (r != null) return r;
		r = new ArrayList<>();
		List<String> bad = new ArrayList<>();
		for (String s : AtmosphereConfig.TEMPERATURE.heat.fluids.get()) {
			int eq = s.lastIndexOf('=');
			double v;
			try {
				v = TempScale.clamp(Double.parseDouble(s.substring(eq + 1).trim()));
			} catch (RuntimeException e) {
				bad.add(s);
				continue;
			}
			String id = s.substring(0, eq).trim();
			ResourceLocation rl = ResourceLocation.tryParse(id.startsWith("#") ? id.substring(1) : id);
			if (rl == null) {
				bad.add(s);
			} else if (id.startsWith("#")) {
				r.add(new Rule(null, TagKey.create(Registry.FLUID_REGISTRY, rl), v));
			} else if (ForgeRegistries.FLUIDS.containsKey(rl)) {
				r.add(new Rule(ForgeRegistries.FLUIDS.getValue(rl), null, v));
			}
		}
		if (!bad.isEmpty()) CreativeAtmosphere.LOGGER.warn("[creativeatmosphere] [temperature.water] fluids: skipped {}", bad);
		rules = r;
		return r;
	}

	/**
	 * The fixed temperature of a fluid (table or its own), or NaN for water (use {@link WaterTemp}), the empty fluid
	 * and a fluid at Forge's default 300 K.
	 */
	public static double fixed(Fluid fluid) {
		Double v = FLUIDS.get(fluid);
		if (v != null) return v;
		double found = Double.NaN;
		boolean ruled = false;
		for (Rule r : rules()) {
			if (r.fluid != null ? r.fluid == fluid : fluid.is(r.tag)) {
				found = r.value;
				ruled = true;
				break;
			}
		}
		if (!ruled && fluid != Fluids.EMPTY && !fluid.is(FluidTags.WATER)) {
			int k = fluid.getFluidType().getTemperature();
			if (k != 300) found = HeatRules.fromKelvin(k, WorldTemperature.params());
		}
		FLUIDS.put(fluid, found);
		return found;
	}

	/**
	 * What a fluid held in a keg, tank or pipe gives off: its {@link #fixed} temperature, NaN for water. Stored water is
	 * no source for rooms, players, mobs or kegs; water in the world keeps {@link WaterTemp}.
	 */
	static double stored(Fluid fluid) {
		return fixed(fluid);
	}

	/** Whether leaving this fluid leaves the player sticky (blockrunner #32). */
	public static boolean sticky(Fluid fluid) {
		TagKey<Fluid> t = sticky;
		if (t == null) {
			ResourceLocation rl = ResourceLocation.tryParse(AtmosphereConfig.TEMPERATURE.heat.stickyFluidTag.get());
			if (rl == null) rl = new ResourceLocation(CreativeAtmosphere.MOD_ID, "sticky");
			t = TagKey.create(Registry.FLUID_REGISTRY, rl);
			sticky = t;
		}
		return fluid.is(t);
	}

	/**
	 * A block entity as a source: {temperature, strength 0 to 1}, or null. Server or client thread.
	 */
	@Nullable
	static double[] blockEntity(BlockEntity be, HeatParams h) {
		BlockEntityType<?> type = be.getType();
		byte kind = TYPES.getOrDefault(type, (byte) 0);
		if (kind == 1) return null;
		if (kind == 0) {
			kind = classify(be);
			TYPES.put(type, kind);
			if (kind == 1) return null;
		}
		Level level = be.getLevel();
		if (level == null) return null;
		switch (kind) {
			case 3:
				return CreateFluids.tank(be, h);
			case 4:
				return CreateFluids.pipe(be, h);
			case 5:
				return PowerGridHeat.device(be);
			case MachineHeat.LISTED:
				return MachineHeat.listed(be);
			case MachineHeat.PNEUMATIC:
				return MachineHeat.pneumatic(be, h);
			default:
				break;
		}
		IFluidHandler handler = be.getCapability(ForgeCapabilities.FLUID_HANDLER).resolve().orElse(null);
		if (handler == null) return null;
		double best = Double.NaN, strength = 0;
		for (int i = 0; i < handler.getTanks(); i++) {
			FluidStack fs = handler.getFluidInTank(i);
			if (fs.isEmpty()) continue;
			double t = stored(fs.getFluid());
			if (Double.isNaN(t)) continue;
			int cap = handler.getTankCapacity(i);
			double fill = cap <= 0 ? 1 : Math.min(1, (double) fs.getAmount() / cap);
			if (Double.isNaN(best) || fill > strength) {
				best = t;
				strength = fill;
			}
		}
		if (Double.isNaN(best) || strength <= 0) return null;
		return new double[] {best, strength * h.pipeShare};
	}

	private static byte classify(BlockEntity be) {
		if (ModList.get().isLoaded("create")) {
			byte c = CreateFluids.classify(be);
			if (c != 0) return c;
		}
		if (PowerGridHeat.isDevice(be)) return 5;
		byte m = MachineHeat.classify(be);
		if (m != 0) return m;
		try {
			if (be.getCapability(ForgeCapabilities.FLUID_HANDLER).isPresent()) return 2;
		} catch (RuntimeException e) {
			return 1;
		}
		return 1;
	}
}
