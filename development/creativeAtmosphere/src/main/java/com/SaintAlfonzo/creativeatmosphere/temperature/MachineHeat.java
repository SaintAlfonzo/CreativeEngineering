// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Machine heat sources whose running state lives only in the block entity (CS-68 machines, plan_cold_sweat.md 11.9; row
 * temperature #91). Found by reflection, so neither mod is on Elements' compile path; absent or failing, nothing counts.
 *
 * - Machines listed in [temperature.sources] machineHeat ("block or block entity type id=value"), such as Immersive
 *   Engineering's arc furnace and advanced blast furnace (whose types are named apart from the block, one for the
 *   master and one for the dummies): the multiblock's master only, while running (its shouldRenderAsActive,
 *   getIsActive or isActive answers true).
 * - PneumaticCraft heat blocks: any block entity with its heat exchanger, by its own temperature (Kelvin through the
 *   display mapping), hot or cold, once it is at least [temperature.sources] pneumaticMinDelta off its ambient; the
 *   side furthest from ambient counts (a vortex tube's cold side when that is the further one).
 */
final class MachineHeat {

	private MachineHeat() {}

	/** Kinds for FluidHeat's type cache. */
	static final byte LISTED = 6, PNEUMATIC = 7;

	private static final String[] RUNNING = {"shouldRenderAsActive", "getIsActive", "isActive"};
	private static final Map<Class<?>, Method> RUNNING_METHOD = new ConcurrentHashMap<>();
	private static final Map<Class<?>, Method> DUMMY_METHOD = new ConcurrentHashMap<>();
	private static final Method NONE;

	static {
		try {
			NONE = Object.class.getMethod("hashCode");
		} catch (NoSuchMethodException e) {
			throw new ExceptionInInitializerError(e);
		}
	}

	@Nullable private static volatile Map<BlockEntityType<?>, Double> listed;

	static void onConfig() {
		listed = null;
	}

	private static Map<BlockEntityType<?>, Double> listed() {
		Map<BlockEntityType<?>, Double> m = listed;
		if (m != null) return m;
		m = new HashMap<>();
		Iterable<? extends String> raw;
		try {
			raw = AtmosphereConfig.TEMPERATURE.heat.machineHeat.get();
		} catch (IllegalStateException notLoaded) {
			raw = HeatConfig.defaultMachines();
		}
		for (String s : raw) {
			int eq = s.lastIndexOf('=');
			if (eq <= 0) continue;
			ResourceLocation id = ResourceLocation.tryParse(s.substring(0, eq).trim());
			if (id == null) continue;
			double value;
			try {
				value = TempScale.clamp(Double.parseDouble(s.substring(eq + 1).trim()));
			} catch (NumberFormatException e) {
				CreativeAtmosphere.LOGGER.warn("[creativeatmosphere] [temperature.sources] machineHeat: skipped {}", s);
				continue;
			}
			for (BlockEntityType<?> type : types(id)) m.put(type, value);
		}
		listed = m;
		return m;
	}

	/** The type of that id, else every type the block of that id can hold; none when that mod is not loaded. */
	private static List<BlockEntityType<?>> types(ResourceLocation id) {
		BlockEntityType<?> type = ForgeRegistries.BLOCK_ENTITY_TYPES.getValue(id);
		if (type != null) return List.of(type);
		if (!ForgeRegistries.BLOCKS.containsKey(id)) return List.of();
		BlockState state = ForgeRegistries.BLOCKS.getValue(id).defaultBlockState();
		List<BlockEntityType<?>> out = new ArrayList<>();
		for (BlockEntityType<?> t : ForgeRegistries.BLOCK_ENTITY_TYPES) {
			if (t.isValid(state)) out.add(t);
		}
		return out;
	}

	static byte classify(BlockEntity be) {
		if (listed().containsKey(be.getType())) return LISTED;
		if (pneumatic() != null) {
			try {
				if (be.getCapability(pneumatic()).isPresent()) return PNEUMATIC;
			} catch (RuntimeException e) {
				return 0;
			}
		}
		return 0;
	}

	/** {temperature, strength} of a listed machine while it runs, or null. */
	@Nullable
	static double[] listed(BlockEntity be) {
		Double v = listed().get(be.getType());
		if (v == null) return null;
		Class<?> c = be.getClass();
		try {
			Method dummy = DUMMY_METHOD.computeIfAbsent(c, k -> find(k, "isDummy"));
			if (dummy != NONE && (Boolean) dummy.invoke(be)) return null;
			Method run = RUNNING_METHOD.computeIfAbsent(c, k -> {
				for (String name : RUNNING) {
					Method m = find(k, name);
					if (m != NONE) return m;
				}
				return NONE;
			});
			if (run != NONE && !(Boolean) run.invoke(be)) return null;
		} catch (ReflectiveOperationException | RuntimeException e) {
			return null;
		}
		return new double[] {v, 1};
	}

	private static Method find(Class<?> c, String name) {
		try {
			Method m = c.getMethod(name);
			return m.getReturnType() == boolean.class ? m : NONE;
		} catch (NoSuchMethodException e) {
			return NONE;
		}
	}

	// ── PneumaticCraft ──────────────────────────────────────────────────

	private static boolean pncTried;
	@Nullable private static Capability<?> pncCap;
	@Nullable private static Method getTemp, getAmbient;

	@Nullable
	private static Capability<?> pneumatic() {
		if (pncTried) return pncCap;
		pncTried = true;
		try {
			Class<?> caps = Class.forName("me.desht.pneumaticcraft.api.PNCCapabilities");
			Field f = caps.getField("HEAT_EXCHANGER_CAPABILITY");
			Class<?> logic = Class.forName("me.desht.pneumaticcraft.api.heat.IHeatExchangerLogic");
			getTemp = logic.getMethod("getTemperature");
			getAmbient = logic.getMethod("getAmbientTemperature");
			pncCap = (Capability<?>) f.get(null);
		} catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
			pncCap = null;
		}
		return pncCap;
	}

	private static final Direction[] SIDES = {null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH,
			Direction.WEST, Direction.EAST};

	/** {temperature, strength} of a PneumaticCraft heat block off its ambient, or null. */
	@Nullable
	static double[] pneumatic(BlockEntity be, HeatParams h) {
		Capability<?> cap = pneumatic();
		if (cap == null) return null;
		double bestK = Double.NaN, bestDelta = 0;
		try {
			for (Direction d : SIDES) {
				Object logic = be.getCapability(cap, d).resolve().orElse(null);
				if (logic == null) continue;
				double k = (Double) getTemp.invoke(logic), amb = (Double) getAmbient.invoke(logic);
				double delta = Math.abs(k - amb);
				if (delta > bestDelta) {
					bestDelta = delta;
					bestK = k;
				}
			}
		} catch (ReflectiveOperationException | RuntimeException e) {
			CreativeAtmosphere.LOGGER.warn("[creativeatmosphere] PneumaticCraft heat read failed; its heat blocks give off no heat", e);
			pncCap = null;
			return null;
		}
		if (Double.isNaN(bestK) || bestDelta < h.pneumaticMinDelta) return null;
		return new double[] {HeatRules.kelvinToScale(bestK, WorldTemperature.params()), 1};
	}
}
