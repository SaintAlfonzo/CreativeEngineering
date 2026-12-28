// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.test;

import com.SaintAlfonzo.creativeatmosphere.temperature.BlockHeat;
import com.SaintAlfonzo.creativeatmosphere.temperature.WorldTemperature;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Brewing and block heat readers of {@code /cdevtest} (CSW-53, CSW-84, CSW-89): what WTHIT shows a client, read on the
 * server.
 * <ul>
 *   <li>{@code keg X Y Z}: a Brewin' and Chewin' keg's temperature step, pack heat and fermenting speed. {@code step} and
 *       {@code speed} are the ones the ferment runs on (the last checkpoint read), {@code heat} is live.</li>
 *   <li>{@code rack X Y Z}: a wine rack's spot now (kind and rate), then each stored wine's own kind and rate.</li>
 *   <li>{@code heat X Y Z}: Creative Atmosphere's block heat there and every heat source in reach (temperature@weight).</li>
 * </ul>
 * Brewin' and Vinery are read by reflection, Creative Atmosphere in {@link Atmosphere}, loaded only with the mod.
 */
final class TestBrew {

	private static final String[] STEPS = {"?", "cold", "chilly", "normal", "warm", "hot"};

	private TestBrew() {
	}

	static void register() {
		TestCommand.add("keg", TestBrew::keg);
		TestCommand.add("rack", TestBrew::rack);
		TestCommand.add("heat", c -> {
			need("creativeatmosphere");
			Atmosphere.heat(c);
		});
	}

	static void need(String mod) {
		if (!ModList.get().isLoaded(mod)) throw new TestArgs.Bad(mod + " not loaded");
	}

	private static Object get(Object of, String method) throws ReflectiveOperationException {
		return of.getClass().getMethod(method).invoke(of);
	}

	private static BlockPos at(TestCtx c, ServerLevel level) {
		BlockPos pos = c.pos("pos");
		c.args.end();
		c.args.checkOpts("dim");
		TestCtx.loaded(level, pos);
		return pos;
	}

	static String xyz(BlockPos pos) {
		return pos.getX() + "," + pos.getY() + "," + pos.getZ();
	}

	private static void keg(TestCtx c) throws ReflectiveOperationException {
		need("brewinandchewin");
		ServerLevel level = c.level();
		BlockPos pos = at(c, level);
		BlockEntity be = level.getBlockEntity(pos);
		if (be == null || !be.getClass().getName().equals("umpaz.brewinandchewin.common.block.entity.KegBlockEntity")) {
			throw new TestArgs.Bad("no keg there");
		}
		int step = (Integer) get(be, "getTemperature");
		TestLine l = c.line().kv("pos", xyz(pos)).kv("step", step).kv("name", STEPS[step >= 1 && step <= 5 ? step : 0])
				.kv("heat", get(be, "getPackHeat")).kv("speed", Math.round((Double) get(be, "getPackSpeed") * 1000) / 10.0)
				.kv("time", get(be, "getFermentTime"));
		Object found = ((Optional<?>) get(be, "getRecipeWithoutTemperature")).orElse(null);
		if (found instanceof Recipe<?> r) {
			int want = (Integer) get(r, "getTemperature");
			Object valid = be.getClass().getMethod("isValidTemp", int.class, int.class).invoke(null, step, want);
			l.kv("total", get(r, "getFermentTime")).kv("recipe", r.getId()).kv("want", want).kv("valid", valid);
		} else {
			l.kv("recipe", "none");
		}
		c.emit(l);
	}

	private static void rack(TestCtx c) throws ReflectiveOperationException {
		need("vinery");
		ServerLevel level = c.level();
		BlockPos pos = at(c, level);
		BlockEntity be = level.getBlockEntity(pos);
		List<ItemStack> items = items(be);
		if (items == null) throw new TestArgs.Bad("no storage there");
		Class<?> years = Class.forName("net.satisfy.vinery.core.wine.WineYears");
		int kind = (Integer) call(years, "storageKind", new Class<?>[]{Level.class, BlockPos.class}, level, pos);
		int rate = (Integer) call(years, "storageRate", new Class<?>[]{Level.class, int.class}, level, kind);
		c.emit(c.line().kv("pos", xyz(pos)).kv("part", "spot").kv("kind", kind).kv("kind_name", kind(kind)).kv("rate", rate)
				.kv("day", call(years, "getDays", new Class<?>[]{Level.class}, level)));
		int n = 0;
		for (int i = 0; i < items.size(); i++) {
			ItemStack st = items.get(i);
			CompoundTag data = st.isEmpty() ? null : st.getTagElement("WineYear");
			if (data == null) continue;
			n++;
			int own = data.getInt("storageKind");
			c.emit(c.line().kv("pos", xyz(pos)).kv("part", "wine").kv("slot", i).kv("item", TestCtx.key(st.getItem())).kv("kind", own)
					.kv("kind_name", kind(own)).kv("rate", data.getInt("storageRate")).kv("stored", data.getLong("storedSince") >= 0)
					.kv("age_ticks", call(years, "getWineAgeTicks", new Class<?>[]{ItemStack.class, Level.class}, st, level)));
		}
		c.emit(c.line().kv("wines", n));
	}

	private static Object call(Class<?> owner, String name, Class<?>[] types, Object... args) throws ReflectiveOperationException {
		try {
			return owner.getMethod(name, types).invoke(null, args);
		} catch (InvocationTargetException e) {
			throw new IllegalStateException(name + ": " + e.getCause(), e.getCause());
		}
	}

	/** WineYears' storageKind bits: 1 cellar, 2 cold, 4 warm. */
	private static String kind(int bits) {
		String light = (bits & 1) != 0 ? "cellar" : "sunny";
		return (bits & 2) != 0 ? "cold_" + light : (bits & 4) != 0 ? "warm_" + light : light;
	}

	private static List<ItemStack> items(BlockEntity be) throws ReflectiveOperationException {
		if (be == null) return null;
		List<ItemStack> out = new ArrayList<>();
		if (be instanceof Container box) {
			for (int i = 0; i < box.getContainerSize(); i++) out.add(box.getItem(i));
			return out;
		}
		IItemHandler h = be.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
		if (h != null) {
			for (int i = 0; i < h.getSlots(); i++) out.add(h.getStackInSlot(i));
			return out;
		}
		// Vinery's racks are no container: StorageBlockEntity.getInventory()
		try {
			if (get(be, "getInventory") instanceof List<?> list) {
				for (Object o : list) if (o instanceof ItemStack st) out.add(st);
				return out;
			}
		} catch (NoSuchMethodException none) {
			return null;
		}
		return null;
	}

	/** Creative Atmosphere's classes, loaded on the first call with the mod present. */
	private static final class Atmosphere {

		static void heat(TestCtx c) {
			ServerLevel level = c.level();
			BlockPos pos = at(c, level);
			double keg = BlockHeat.kegAt(level, pos);
			BlockHeat.Reading r = BlockHeat.scan(level, pos, false, BlockHeat.heat());
			StringBuilder sources = new StringBuilder();
			for (int i = 0; i < r.count; i++) {
				sources.append(i == 0 ? "" : ",").append(TestLine.format(r.temps[i])).append('@').append(TestLine.format(r.weights[i]))
						.append(r.open[i] ? "" : "w");
			}
			c.emit(c.line().kv("pos", xyz(pos)).kv("world", WorldTemperature.felt(level, pos).total()).kv("at", BlockHeat.at(level, pos)).kv("keg", keg)
					.kv("keg_step", BlockHeat.kegStep(keg)).kv("n", r.count).kv("sources", r.count == 0 ? "-" : sources.toString()));
		}
	}
}
