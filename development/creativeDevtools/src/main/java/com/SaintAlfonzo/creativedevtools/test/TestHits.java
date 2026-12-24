// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.test;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Hit and energy verbs of {@code /cdevtest} (SQ-ELB-39).
 * <ul>
 *   <li>{@code hurts SEL TICKS}: one line per hit the selected entity takes in that time ({@code amount} as dealt, before
 *       armor; {@code final} what its health loses), then {@code end=done n= amounts=}. SEL as in {@link TestMobs}.</li>
 *   <li>{@code setenergy X Y Z N [face=..] [store=FIELD]}: the block entity's energy set to N past its transfer limits.
 *       {@code store=} names a storage field of the block entity (an Immersive Engineering connector's
 *       {@code storageToNet}); without it the capability of that face.</li>
 * </ul>
 */
final class TestHits {

	private static final class Watch {
		final TestCtx c;
		final UUID id;
		final long start, end;
		final List<String> amounts = new ArrayList<>();
		float dealt = Float.NaN;

		Watch(TestCtx c, UUID id, long start, long end) {
			this.c = c;
			this.id = id;
			this.start = start;
			this.end = end;
		}
	}

	private static final List<Watch> WATCHES = new ArrayList<>();
	private static boolean listening;

	private TestHits() {
	}

	static void register() {
		TestCommand.add("hurts", TestHits::hurts);
		TestCommand.add("setenergy", TestHits::setenergy);
	}

	private static void hurts(TestCtx c) throws Exception {
		Entity e = TestMobs.one(c, c.args.word("selector"));
		int ticks = c.args.integer("ticks");
		c.args.end();
		c.args.checkOpts();
		if (ticks < 1 || ticks > 72_000) throw new TestArgs.Bad("ticks out of range 1..72000");
		if (!(e instanceof LivingEntity le)) throw new TestArgs.Bad("not a living entity");
		if (!listening) {
			listening = true;
			MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, TestHits::onHurt);
			MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, TestHits::onDamage);
		}
		long now = c.server.getTickCount();
		WATCHES.add(new Watch(c, e.getUUID(), now, now + ticks));
		c.emit(c.line().kv("who", e.getScoreboardName()).kv("ticks", ticks).kv("health", le.getHealth()).kv("max", le.getMaxHealth()));
	}

	private static void onHurt(LivingHurtEvent event) {
		if (WATCHES.isEmpty() || event.getEntity().level.isClientSide) return;
		for (Watch w : WATCHES) if (w.id.equals(event.getEntity().getUUID())) w.dealt = event.getAmount();
	}

	private static void onDamage(LivingDamageEvent event) {
		LivingEntity e = event.getEntity();
		if (WATCHES.isEmpty() || e.level.isClientSide) return;
		for (Watch w : WATCHES) {
			if (!w.id.equals(e.getUUID())) continue;
			w.amounts.add(TestLine.format(w.dealt));
			w.c.emit(w.c.line().kv("who", e.getScoreboardName()).kv("t", e.getServer().getTickCount() - w.start)
					.kv("source", event.getSource().getMsgId()).kv("amount", w.dealt).kv("final", event.getAmount())
					.kv("health_before", e.getHealth()));
		}
	}

	static void tick(MinecraftServer server) {
		if (WATCHES.isEmpty()) return;
		for (Iterator<Watch> it = WATCHES.iterator(); it.hasNext(); ) {
			Watch w = it.next();
			if (server.getTickCount() < w.end) continue;
			it.remove();
			w.c.emit(w.c.line().kv("end", "done").kv("uuid", w.id).kv("n", w.amounts.size())
					.kv("amounts", w.amounts.isEmpty() ? "-" : String.join(",", w.amounts)));
		}
	}

	// ---- energy

	private static void setenergy(TestCtx c) throws Exception {
		var level = c.level();
		BlockPos pos = c.pos("pos");
		int want = c.args.integer("energy");
		c.args.end();
		c.args.checkOpts("dim", "face", "store");
		TestCtx.loaded(level, pos);
		BlockEntity be = level.getBlockEntity(pos);
		if (be == null) throw new TestArgs.Bad("no block entity there");
		String store = c.args.opt("store", null);
		IEnergyStorage e = store != null ? named(be, store)
				: be.getCapability(ForgeCapabilities.ENERGY, c.args.has("face") ? TestCtx.face(c.args.opt("face", null)) : null).orElse(null);
		if (e == null) throw new TestArgs.Bad(store != null ? "no energy storage field " + store : "no energy storage on that face");
		if (want < 0 || want > e.getMaxEnergyStored()) throw new TestArgs.Bad("energy out of range 0.." + e.getMaxEnergyStored());
		int before = e.getEnergyStored();
		if (e instanceof EnergyStorage forge) {
			Field f = EnergyStorage.class.getDeclaredField("energy");
			f.setAccessible(true);
			f.setInt(forge, want);
		} else {
			// a wrapper: as many transfers as its rate needs
			for (int i = 0; i < 10_000 && e.getEnergyStored() != want; i++) {
				int d = want - e.getEnergyStored();
				if ((d > 0 ? e.receiveEnergy(d, false) : e.extractEnergy(-d, false)) == 0) break;
			}
		}
		be.setChanged();
		if (e.getEnergyStored() != want) throw new TestArgs.Bad("stopped at " + e.getEnergyStored() + " (try store=FIELD)");
		c.emit(c.line().kv("pos", TestBrew.xyz(pos)).kv("before", before).kv("energy", e.getEnergyStored()).kv("max", e.getMaxEnergyStored()));
	}

	private static IEnergyStorage named(BlockEntity be, String name) throws IllegalAccessException {
		for (Class<?> k = be.getClass(); k != null && k != BlockEntity.class; k = k.getSuperclass()) {
			for (Field f : k.getDeclaredFields()) {
				if (!f.getName().equalsIgnoreCase(name) || Modifier.isStatic(f.getModifiers()) || !IEnergyStorage.class.isAssignableFrom(f.getType())) continue;
				f.setAccessible(true);
				return (IEnergyStorage) f.get(be);
			}
		}
		return null;
	}
}
