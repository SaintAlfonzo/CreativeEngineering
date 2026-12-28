// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.world;

import com.SaintAlfonzo.creativepaths.CreativePaths;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;

/**
 * Everything Creative Paths reads or drives of the installed Via Romana 1.1.3 (All Rights Reserved: nothing of it is
 * copied; it is reached by name only, and every miss falls back to our own behavior):
 * <ul>
 * <li>its config lists ({@code via_romana_config.toml}): allowed vehicles, allowed dimensions, fatigue length;</li>
 * <li>its travel fatigue effect {@code via_romana:travellers_fatigue};</li>
 * <li>its player capability: a travel sets the same fields 1.1.3's own sign click sets, so 1.1.3 runs its own fade,
 * footsteps, vehicle handling, teleport and fatigue;</li>
 * <li>its left-click listener ({@code LeftClickSignProcedure}): taken off the event bus while the addon is on, so a
 * sneaking player can break a linked sign and 1.1.3 never starts its own two-sign charting; put back when it goes
 * off.</li>
 * </ul>
 */
public final class ViaRomanaBridge {

	public static final ResourceLocation FATIGUE = new ResourceLocation("via_romana", "travellers_fatigue");
	private static final String CONFIG = "net.rasanovum.viaromana.configuration.ConfigServerConfiguration";
	private static final String VARIABLES = "net.rasanovum.viaromana.network.ViaRomanaModVariables";
	private static final String LEFT_CLICK = "net.rasanovum.viaromana.procedures.LeftClickSignProcedure";
	/** 1.1.3's defaults, used when its config cannot be read. */
	private static final String DEFAULT_ENTITIES = "minecraft:player, minecraft:boat, minecraft:horse, minecraft:pig, minecraft:strider, minecraft:camel";
	private static final String DEFAULT_DIMENSIONS = "minecraft:overworld, minecraft:the_end";

	private static boolean takenOver;

	private ViaRomanaBridge() {
	}

	@Nullable
	private static Object configValue(String field) {
		try {
			Object value = Class.forName(CONFIG).getField(field).get(null);
			return value instanceof net.minecraftforge.common.ForgeConfigSpec.ConfigValue<?> cv ? cv.get() : null;
		} catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
			return null;
		}
	}

	/** 1.1.3's own test: its list text contains the id. */
	public static boolean entityAllowed(Entity vehicle) {
		ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
		Object list = configValue("VALID_ENTITIES");
		return id != null && (list instanceof String s ? s : DEFAULT_ENTITIES).contains(id.toString());
	}

	public static boolean dimensionAllowed(ResourceLocation dimension) {
		Object list = configValue("VALID_DIMENSIONS");
		return (list instanceof String s ? s : DEFAULT_DIMENSIONS).contains(dimension.toString());
	}

	/** Fatigue length in ticks from 1.1.3's config ("Teleport Cooldown"); 0 = none. */
	public static int fatigueTicks() {
		Object v = configValue("TRAVEL_FATIGUE_COOLDOWN");
		return v instanceof Number n ? Math.max(0, n.intValue()) : 60;
	}

	/** Via Romana is a mandatory dependency in mods.toml; the check keeps a lookup off the registry should it be absent. */
	@Nullable
	public static MobEffect fatigueEffect() {
		if (!ModList.get().isLoaded("via_romana")) return null;
		MobEffect e = ForgeRegistries.MOB_EFFECTS.getValue(FATIGUE);
		return e != null && FATIGUE.equals(ForgeRegistries.MOB_EFFECTS.getKey(e)) ? e : null;
	}

	public static boolean fatigued(Player player) {
		MobEffect e = fatigueEffect();
		return e != null && player.hasEffect(e);
	}

	/** Our own fatigue, for a travel 1.1.3 did not carry out. */
	public static void applyFatigue(Player player) {
		MobEffect e = fatigueEffect();
		int ticks = fatigueTicks();
		if (e != null && ticks > 0 && !player.hasEffect(e)) player.addEffect(new MobEffectInstance(e, ticks, 0, false, false));
	}

	/**
	 * Starts 1.1.3's own fade travel to the stand spot: the fields its sign click sets. False when its capability is not
	 * reachable; the caller then teleports itself.
	 */
	public static boolean startFade(Player player, double x, double y, double z, int signX, int signY, int signZ) {
		try {
			Capability<?> cap = (Capability<?>) Class.forName(VARIABLES).getField("PLAYER_VARIABLES_CAPABILITY").get(null);
			Object vars = player.getCapability(cap).resolve().orElse(null);
			if (vars == null) return false;
			String text = String.format(Locale.ROOT, "%s%%%s%%%s%%%s%%%s%%%s%%linkedSign", x, y, z, (double) signX, (double) signY, (double) signZ);
			Class<?> c = vars.getClass();
			c.getField("PathData").set(vars, Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8)));
			c.getField("FadeAmount").setDouble(vars, 0.0);
			c.getField("FadeIncrease").setBoolean(vars, true);
			c.getMethod("syncPlayerVariables", Entity.class).invoke(vars, player);
			return true;
		} catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
			CreativePaths.LOGGER.warn("[creativepaths] Via Romana 1.1.3's travel fade is not reachable, teleporting directly: {}", e.toString());
			return false;
		}
	}

	/** Whether a 1.1.3 fade is under way for this player (its FadeAmount above 0). */
	public static boolean fading(Player player) {
		try {
			Capability<?> cap = (Capability<?>) Class.forName(VARIABLES).getField("PLAYER_VARIABLES_CAPABILITY").get(null);
			Object vars = player.getCapability(cap).resolve().orElse(null);
			return vars != null && vars.getClass().getField("FadeAmount").getDouble(vars) > 0;
		} catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
			return false;
		}
	}

	/** Takes 1.1.3's left-click listener off the Forge bus (true) or puts it back (false). Same JVM-wide state on both sides. */
	public static synchronized void takeOverClicks(boolean on) {
		if (on == takenOver) return;
		try {
			Class<?> listener = Class.forName(LEFT_CLICK);
			if (on) MinecraftForge.EVENT_BUS.unregister(listener);
			else MinecraftForge.EVENT_BUS.register(listener);
			takenOver = on;
			CreativePaths.LOGGER.info("[creativepaths] Via Romana 1.1.3's sign click {}", on ? "taken over" : "given back");
		} catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
			CreativePaths.LOGGER.warn("[creativepaths] Via Romana 1.1.3's sign click listener not found: {}", e.toString());
		}
	}

	public static synchronized boolean clicksTakenOver() {
		return takenOver;
	}
}
