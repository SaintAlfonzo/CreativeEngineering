// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;

import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Power Grid devices give off heat in step with their own heat value (plan_cold_sweat.md 2.11, cold_sweat.md D14; row
 * temperature #14): a block entity with Power Grid's ThermalBehaviour, by its temperature in Celsius through the
 * display mapping, once it runs at least {@link #ABOVE_AMBIENT} C over its ambient. Found by reflection (Power Grid is
 * not on Elements' compile path); absent or failing, nothing counts.
 */
final class PowerGridHeat {

	private PowerGridHeat() {}

	static final float ABOVE_AMBIENT = 10;

	private static boolean tried;
	@Nullable private static Object type;
	@Nullable private static Method getTemperature, getAmbient;

	private static boolean init() {
		if (tried) return type != null;
		tried = true;
		try {
			Class<?> c = Class.forName("org.patryk3211.powergrid.electricity.base.ThermalBehaviour");
			Field f = c.getField("TYPE");
			getTemperature = c.getMethod("getTemperature");
			getAmbient = c.getMethod("getAmbientTemperature", net.minecraft.world.level.Level.class, net.minecraft.core.BlockPos.class);
			type = f.get(null);
		} catch (ReflectiveOperationException | LinkageError e) {
			type = null;
		}
		return type != null;
	}

	@Nullable
	private static Object behaviour(BlockEntity be) {
		if (!init() || !(be instanceof com.simibubi.create.foundation.blockEntity.SmartBlockEntity smart)) return null;
		@SuppressWarnings({"unchecked", "rawtypes"})
		Object b = smart.getBehaviour((com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType) type);
		return b;
	}

	static boolean isDevice(BlockEntity be) {
		try {
			return net.minecraftforge.fml.ModList.get().isLoaded("create") && behaviour(be) != null;
		} catch (LinkageError e) {
			return false;
		}
	}

	@Nullable
	static double[] device(BlockEntity be) {
		try {
			Object b = behaviour(be);
			if (b == null || be.getLevel() == null) return null;
			float t = (Float) getTemperature.invoke(b);
			float ambient = (Float) getAmbient.invoke(null, be.getLevel(), be.getBlockPos());
			if (t < ambient + ABOVE_AMBIENT) return null;
			return new double[] {TempScale.clamp(TempScale.fromCelsius(t, WorldTemperature.params())), 1};
		} catch (ReflectiveOperationException | RuntimeException e) {
			CreativeAtmosphere.LOGGER.warn("[creativeatmosphere] Power Grid heat read failed; Power Grid devices give off no heat", e);
			type = null;
			return null;
		}
	}
}
