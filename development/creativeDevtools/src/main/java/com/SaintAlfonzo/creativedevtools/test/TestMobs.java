package com.SaintAlfonzo.creativedevtools.test;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Mob and waiting verbs of {@code /cdevtest} (generators-and-tests #37, #38). SEL is a target selector without spaces.
 * <ul>
 *   <li>{@code sleep SEL X Y Z}: the mob or player really sleeps in the bed there (a villager keeps "slept recently").
 *       {@code wake SEL}.</li>
 *   <li>{@code trades SEL}: one line per trade offer.</li>
 *   <li>{@code chore SEL harvest|chop|hunt|fish|prospect|none as=PLAYER}: a Minecraft Comes Alive villager starts (or, with
 *       {@code none}, drops) that chore, as if the player had asked.</li>
 *   <li>{@code lootroll TABLE N [origin=X,Y,Z]}: N rolls of any loot table, counted by item, nothing dropped.</li>
 *   <li>{@code waituntil X Y Z BLOCKSTATE TIMEOUT}: a line when the block is BLOCKSTATE (id, or id[prop=value,...]).</li>
 *   <li>{@code waitcount SEL MIN MAX TIMEOUT}: a line when the number of selected entities is in MIN..MAX.</li>
 * </ul>
 * The waits end with {@code end=ok|timeout t=TICKS}; TIMEOUT is in ticks and runs with {@code tickwarp}.
 */
final class TestMobs {

	private record Wait(TestCtx c, ServerLevel level, BlockPos pos, String sel, String want, int min, int max, long start, long end) {
	}

	private static final List<Wait> WAITS = new ArrayList<>();

	private TestMobs() {
	}

	static void register() {
		TestCommand.add("sleep", TestMobs::sleep);
		TestCommand.add("wake", TestMobs::wake);
		TestCommand.add("trades", TestMobs::trades);
		TestCommand.add("chore", TestMobs::chore);
		TestCommand.add("lootroll", TestMobs::lootroll);
		TestCommand.add("waituntil", TestMobs::waituntil);
		TestCommand.add("waitcount", TestMobs::waitcount);
	}

	private static List<? extends Entity> select(TestCtx c, String sel) throws CommandSyntaxException {
		return new EntitySelectorParser(new StringReader(sel)).parse().findEntities(c.source);
	}

	private static Entity one(TestCtx c, String sel) throws CommandSyntaxException {
		List<? extends Entity> found = select(c, sel);
		if (found.isEmpty()) throw new TestArgs.Bad("no entity " + sel);
		return found.get(0);
	}

	private static TestLine who(TestCtx c, Entity e) {
		return c.line().kv("type", ForgeRegistries.ENTITY_TYPES.getKey(e.getType())).kv("uuid", e.getStringUUID());
	}

	// ---- sleep

	private static void sleep(TestCtx c) throws CommandSyntaxException {
		Entity e = one(c, c.args.word("selector"));
		BlockPos bed = c.pos("bed");
		c.args.end();
		c.args.checkOpts();
		TestCtx.loaded(e.level, bed);
		if (!(e.level.getBlockState(bed).getBlock() instanceof BedBlock)) throw new TestArgs.Bad("no bed at " + bed.toShortString().replace(" ", ""));
		if (!(e instanceof LivingEntity le)) throw new TestArgs.Bad("not a living entity");
		if (e instanceof ServerPlayer p) {
			var r = p.startSleepInBed(bed);
			c.emit(who(c, e).kv("sleeping", p.isSleeping()).kv("refused", r.left().map(Enum::name).orElse("no")));
			return;
		}
		le.startSleeping(bed);
		c.emit(who(c, e).kv("sleeping", le.isSleeping()).kv("pose", le.getPose()));
	}

	private static void wake(TestCtx c) throws CommandSyntaxException {
		Entity e = one(c, c.args.word("selector"));
		c.args.end();
		c.args.checkOpts();
		if (!(e instanceof LivingEntity le)) throw new TestArgs.Bad("not a living entity");
		boolean was = le.isSleeping();
		le.stopSleeping();
		c.emit(who(c, e).kv("was", was).kv("sleeping", le.isSleeping()));
	}

	// ---- villagers

	private static void trades(TestCtx c) throws CommandSyntaxException {
		Entity e = one(c, c.args.word("selector"));
		c.args.end();
		c.args.checkOpts();
		if (!(e instanceof Merchant m)) throw new TestArgs.Bad("not a merchant: " + e.getType());
		int i = 0;
		for (MerchantOffer o : m.getOffers()) {
			c.emit(c.line().kv("offer", i++).kv("a", TestCtx.describe(o.getBaseCostA())).kv("b", TestCtx.describe(o.getCostB()))
					.kv("result", TestCtx.describe(o.getResult())).kv("uses", o.getUses()).kv("max", o.getMaxUses())
					.kv("xp", o.getXp()).kv("out", o.isOutOfStock()));
		}
		c.emit(who(c, e).kv("offers", i));
	}

	/** VillagerBrain.assignJob / abandonJob of Minecraft Comes Alive, by reflection: the mod is optional. */
	private static void chore(TestCtx c) throws Exception {
		Entity e = one(c, c.args.word("selector"));
		String chore = c.args.word("chore").toUpperCase(java.util.Locale.ROOT);
		c.args.end();
		c.args.checkOpts("as");
		Object brain;
		try {
			brain = e.getClass().getMethod("getVillagerBrain").invoke(e);
		} catch (NoSuchMethodException no) {
			throw new TestArgs.Bad("not a Minecraft Comes Alive villager: " + e.getType());
		}
		if (chore.equals("NONE")) {
			brain.getClass().getMethod("abandonJob").invoke(brain);
		} else {
			String name = c.args.opt("as", null);
			ServerPlayer p = name == null ? null : c.server.getPlayerList().getPlayerByName(name);
			if (p == null) throw new TestArgs.Bad("as=PLAYER needed (a bot will do)");
			Method assign = null;
			for (Method m : brain.getClass().getMethods()) if (m.getName().equals("assignJob")) assign = m;
			if (assign == null) throw new TestArgs.Bad("no assignJob in " + brain.getClass().getName());
			Object value = null;
			for (Object k : assign.getParameterTypes()[0].getEnumConstants()) if (((Enum<?>) k).name().equals(chore)) value = k;
			if (value == null) throw new TestArgs.Bad("no chore " + chore);
			assign.invoke(brain, value, (Player) p);
		}
		c.emit(who(c, e).kv("chore", brain.getClass().getMethod("getCurrentJob").invoke(brain)));
	}

	// ---- loot

	private static void lootroll(TestCtx c) {
		ServerLevel level = c.level();
		ResourceLocation id = TestCtx.id(c.args.word("table"));
		int n = c.args.integer("n");
		c.args.end();
		c.args.checkOpts("dim", "origin");
		if (n < 1 || n > 100_000) throw new TestArgs.Bad("n out of range 1..100000");
		LootTable table = level.getServer().getLootTables().get(id);
		if (table == LootTable.EMPTY) throw new TestArgs.Bad("no loot table " + id);
		double[] o = c.args.optTriple("origin");
		Vec3 at = o == null ? c.source.getPosition() : new Vec3(o[0], o[1], o[2]);
		Map<String, Integer> by = new TreeMap<>();
		int empty = 0;
		for (int i = 0; i < n; i++) {
			LootContext ctx = new LootContext.Builder(level).withRandom(level.random).withParameter(LootContextParams.ORIGIN, at)
					.create(LootContextParamSets.CHEST);
			List<ItemStack> got = table.getRandomItems(ctx);
			if (got.isEmpty()) empty++;
			for (ItemStack s : got) by.merge(TestCtx.key(s.getItem()), s.getCount(), Integer::sum);
		}
		c.emit(c.line().kv("table", id).kv("rolls", n).kv("empty", empty).map("items", by));
	}

	// ---- waits

	private static void waituntil(TestCtx c) {
		ServerLevel level = c.level();
		BlockPos pos = c.pos("pos");
		String want = c.args.word("blockstate");
		int timeout = c.args.integer("timeout");
		c.args.end();
		c.args.checkOpts("dim");
		TestCtx.loaded(level, pos);
		start(c, new Wait(c, level, pos, null, want, 0, 0, 0, timeout));
	}

	private static void waitcount(TestCtx c) throws CommandSyntaxException {
		String sel = c.args.word("selector");
		int min = c.args.integer("min"), max = c.args.integer("max"), timeout = c.args.integer("timeout");
		c.args.end();
		c.args.checkOpts();
		select(c, sel);   // a bad selector fails the call, not the tick
		start(c, new Wait(c, c.level(), null, sel, null, min, max, 0, timeout));
	}

	private static void start(TestCtx c, Wait w) {
		if (w.end() < 1 || w.end() > 1_728_000) throw new TestArgs.Bad("timeout out of range 1..1728000 ticks");
		long now = c.server.getTickCount();
		WAITS.add(new Wait(c, w.level(), w.pos(), w.sel(), w.want(), w.min(), w.max(), now, now + w.end()));
		c.emit(c.line().kv("waiting", w.sel() == null ? w.want() : w.sel()).kv("timeout", w.end()));
	}

	static void tick(MinecraftServer server) {
		for (Iterator<Wait> it = WAITS.iterator(); it.hasNext(); ) {
			Wait w = it.next();
			long now = server.getTickCount();
			String seen, err = null;
			boolean ok = false;
			try {
				if (w.sel() != null) {
					int n = select(w.c(), w.sel()).size();
					seen = String.valueOf(n);
					ok = n >= w.min() && n <= w.max();
				} else if (!w.level().hasChunkAt(w.pos())) {
					seen = "unloaded";
				} else {
					BlockState st = w.level().getBlockState(w.pos());
					seen = TestWorld.stateStr(st);
					ok = matches(st, w.want());
				}
			} catch (VirtualMachineError e) {
				throw e;
			} catch (Throwable e) {
				seen = "?";
				err = e.getClass().getSimpleName() + ": " + e.getMessage();
			}
			if (!ok && err == null && now < w.end()) continue;
			it.remove();
			TestLine l = w.c().line().kv("end", ok ? "ok" : err == null ? "timeout" : "error").kv("t", now - w.start()).kv("seen", seen);
			w.c().emit(err == null ? l : l.kv("error", err));
		}
	}

	/** {@code id} or {@code id[prop=value,...]}: the listed properties must match, the others may be anything. */
	private static boolean matches(BlockState st, String want) {
		int b = want.indexOf('[');
		String id = b < 0 ? want : want.substring(0, b);
		if (!TestWorld.blockId(st).equals(id.contains(":") ? id : "minecraft:" + id)) return false;
		if (b < 0) return true;
		for (String kv : want.substring(b + 1, want.length() - 1).split(",")) {
			String[] p = kv.split("=", 2);
			Property<?> prop = st.getBlock().getStateDefinition().getProperty(p[0]);
			if (prop == null || !value(st, prop).equals(p[1])) return false;
		}
		return true;
	}

	private static <T extends Comparable<T>> String value(BlockState st, Property<T> p) {
		return p.getName(st.getValue(p));
	}
}
