package com.SaintAlfonzo.creativeequipment.shield;

import java.util.List;
import java.util.Set;

import com.SaintAlfonzo.creativecommon.damage.DamageFlag;
import com.SaintAlfonzo.creativecommon.damage.TestTags;
import com.SaintAlfonzo.creativecommon.shield.EffectTickContext;
import com.SaintAlfonzo.creativeequipment.CEQConfig;
import com.electronwill.nightconfig.core.CommentedConfig;

import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.phys.Vec3;

/**
 * Headless checks of the shield config (feature_writeup/shields.md section 6): the [shields] spec builds,
 * tick-gate defaults follow the ladder (burning: netherite+, thorns: diamond+) and are live, the disable cooldown is 20,
 * and EffectTickContext only answers for the entity whose effect is ticking and restores nesting. The block table
 * runs the damage tag files of the pack through ShieldBlocking#blocks and the rounding of ShieldBlockHandler.
 */
public class ShieldConfigTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	public static void main(String[] args) throws Exception {
		CommentedConfig cfg = CommentedConfig.inMemory();
		CEQConfig.SPEC.correct(cfg);
		CEQConfig.SPEC.setConfig(cfg);

		for (ShieldTier t : ShieldTier.values()) {
			boolean burn = t.ordinal() >= ShieldTier.NETHERITE.ordinal();
			boolean contact = t.ordinal() >= ShieldTier.DIAMOND.ordinal();
			check(ShieldConfig.blocksTicks(t, ShieldTickGate.BURN) == burn, t.id() + " blocksBurnTicks default = " + burn);
			check(ShieldConfig.blocksTicks(t, ShieldTickGate.CONTACT) == contact, t.id() + " blocksContactTicks default = " + contact);
			boolean freeze = t.ordinal() >= ShieldTier.ECHO.ordinal();
			check(ShieldConfig.blocksTicks(t, ShieldTickGate.FREEZE) == freeze, t.id() + " blocksFreezeTicks default = " + freeze);
		}
		check(ShieldTier.GOLD.ordinal() < ShieldTier.NETHERITE.ordinal()
				&& ShieldTier.DIAMOND.ordinal() < ShieldTier.NETHERITE.ordinal(), "gold and diamond rank below netherite");

		cfg.set(List.of("shields", "copper", "blocksBurnTicks"), true);
		CEQConfig.SPEC.afterReload(); // what Forge's file watcher does after an edit
		check(ShieldConfig.blocksTicks(ShieldTier.COPPER, ShieldTickGate.BURN), "blocksBurnTicks is live (copper set to true)");
		cfg.set(List.of("shields", "copper", "blocksBurnTicks"), false);

		check(ShieldConfig.disableCooldownTicks() == 20, "disableCooldownTicks default 20");
		String fx = CEQConfig.SHIELDS.unblockableEffectTicks.get();
		for (String id : new String[] {"minecraft:poison", "minecraft:wither", "everythingcopper:copper_poisoning",
				"alexsmobs:debilitating_sting", "alexsmobs:exsanguination", "alexsmobs:ender_flu", "endersdelight:phasing", "creativecommon:toxin"}) {
			check(fx.contains(id), "unblockableEffectTicks default lists " + id);
		}

		check(ShieldConfig.lookAngle() == 45, "lookAngle default 45");

		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		blockTable(java.nio.file.Path.of(args[0], "development"));
		facingCases();
		origins();
		java.lang.reflect.Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
		f.setAccessible(true);
		sun.misc.Unsafe u = (sun.misc.Unsafe) f.get(null);
		LivingEntity a = (LivingEntity) u.allocateInstance(Zombie.class);
		LivingEntity b = (LivingEntity) u.allocateInstance(Zombie.class);

		check(EffectTickContext.tickingOn(a) == null, "no effect ticking outside a tick");
		EffectTickContext.set(a, MobEffects.POISON);
		check(EffectTickContext.tickingOn(a) == MobEffects.POISON, "poison ticking on its own entity");
		check(EffectTickContext.tickingOn(b) == null, "other entity hurt during the tick is not an effect tick");
		LivingEntity outerE = EffectTickContext.entity();
		var outerF = EffectTickContext.effect();
		EffectTickContext.set(b, MobEffects.WITHER);
		check(EffectTickContext.tickingOn(b) == MobEffects.WITHER, "nested tick visible");
		EffectTickContext.set(outerE, outerF);
		check(EffectTickContext.tickingOn(a) == MobEffects.POISON, "outer tick restored after nested one");
		EffectTickContext.set(null, null);
		check(EffectTickContext.tickingOn(a) == null, "cleared after the tick");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
		System.exit(fails == 0 ? 0 : 1);
	}

	// Holder at the origin, looking along +Z; "front" and "behind" are 3 blocks away.
	static final Vec3 POS = Vec3.ZERO, VIEW = new Vec3(0, 0, 1), FRONT = new Vec3(0, 1, 3), BEHIND = new Vec3(0, 1, -3);
	static final DamageFlag A = DamageFlag.ARMOR_PIERCING, FI = DamageFlag.FIRE, PR = DamageFlag.PROJECTILE, ME = DamageFlag.MELEE,
			EX = DamageFlag.EXPLOSION, FA = DamageFlag.FALL, MG = DamageFlag.MAGIC;

	static boolean blocks(ShieldTier t, Set<ResourceLocation> tags, float xRot, Vec3 origin, Vec3 machine) {
		return ShieldBlocking.blocks(t, tags, false, POS, VIEW, xRot, origin, () -> machine);
	}

	/** Damage left of a hit for each tier, copper to dragon; origin null = the hit has no position. */
	static void row(String what, Set<ResourceLocation> tags, float hit, float xRot, Vec3 origin, double... want) {
		StringBuilder got = new StringBuilder();
		boolean ok = true;
		for (ShieldTier t : ShieldTier.values()) {
			float left = blocks(t, tags, xRot, origin, FRONT)
					? ShieldBlockHandler.remaining(hit, ShieldConfig.reduction(t, ShieldCategory.classify(tags), tags)) : hit;
			ok &= Math.abs(left - want[t.ordinal()]) < 1.0E-3;
			got.append(' ').append(Math.round(left * 1000) / 1000.0);
		}
		check(ok, what + " " + hit + " ->" + got);
	}

	static void blockTable(java.nio.file.Path development) throws Exception {
		check(TestTags.install(development).isEmpty(), "damage tag files load without a warning");
		row("zombie", TestTags.of("mob", ME), 3, 0, FRONT, 1.8, 1.5, 1.2, 0, 0, 0, 0, 0);
		row("vindicator", TestTags.of("mob", ME), 13, 0, FRONT, 7.8, 6.5, 5.2, 3.9, 2.6, 1.3, 0, 0);
		row("warden", TestTags.of("mob", ME), 30, 0, FRONT, 18, 15, 12, 9, 6, 3, 1.5, 0);
		row("TNT, facing the blast", TestTags.of("explosion", EX), 20, 0, FRONT, 12, 10, 8, 6, 4, 2, 1, 0);
		row("turret casull, facing the bullet", TestTags.of("ieRevolver_casull"), 10, 0, FRONT, 6, 5, 4, 3, 2, 1, 0, 0);
		row("saw", TestTags.of("create.mechanical_saw", A), 4, 0, null, 2.4, 2, 1.6, 1.2, 0, 0, 0, 0);
		row("Biomancy spike", TestTags.of("biomancy.spike_impale", A), 4, 0, null, 2.4, 2, 1.6, 1.2, 0, 0, 0, 0);
		row("Biomancy chest bite", TestTags.of("biomancy.chest_bite", A), 4, 0, null, 2.4, 2, 1.6, 1.2, 0, 0, 0, 0);
		row("rotor", TestTags.of("spinning_rotor"), 4, 0, null, 2.4, 2, 1.6, 1.2, 0, 0, 0, 0);
		row("landing on dripstone, looking down", TestTags.of("stalagmite", A, FA), 8, 90, null, 4.8, 4, 3.2, 2.4, 1.6, 0, 0, 0);
		row("landing on an icicle, looking down", TestTags.of("icicle", A, FA), 8, 90, null, 4.8, 4, 3.2, 2.4, 1.6, 0, 0, 0);
		row("falling block, looking up", TestTags.of("fallingBlock"), 6, -90, null, 3.6, 3, 2.4, 1.8, 1.2, 0, 0, 0);
		row("ghast fireball", TestTags.of("fireball", FI, PR), 6, 0, FRONT, 4.8, 3, 3.45, 1.95, 0, 0, 0, 0);
		row("dispenser fire charge", TestTags.of("onFire", FI, PR), 5, 0, FRONT, 4, 2.5, 2.875, 1.625, 0, 0, 0, 0);
		row("foxhound bite", TestTags.of("mob", FI, ME), 5, 0, FRONT, 4, 2.5, 2.875, 1.625, 0, 0, 0, 0);
		row("Dragon's Breath round", TestTags.of("ieRevolver_dragonsbreath", FI), 10, 0, FRONT, 8, 5, 5.75, 3.25, 1, 0, 0, 0);
		row("lava fan", TestTags.of("create.fan_lava", FI), 4, 0, null, 4, 2, 3, 1.4, 0, 0, 0, 0);
		row("seething fan (lava id)", TestTags.of("lava", FI), 10, 0, null, 10, 5, 7.5, 3.5, 0, 0, 0, 0);
		row("burning tick", TestTags.of("onFire", A, FI), 1, 0, null, 1, 1, 1, 1, 0, 0, 0, 0);
		row("cactus", TestTags.of("cactus"), 1, 0, null, 1, 1, 1, 0, 0, 0, 0, 0);
		row("barbed wire", TestTags.of("barbed_wire"), 2, 0, null, 2, 2, 2, 0, 0, 0, 0, 0);
		row("guardian spine", TestTags.of("upgrade_aquatic.guardianSpine"), 2, 0, null, 2, 2, 2, 0, 0, 0, 0, 0);
		row("dragon-breathing fan", TestTags.of("dragonBreath", A), 4, 0, null, 4, 2.8, 4, 3, 2, 1.6, 1, 0);
		row("lightning", TestTags.of("lightningBolt"), 5, 0, null, 2.5, 3.5, 5, 5, 5, 2.5, 1.25, 0);
		row("Biomancy acid shot", TestTags.of("biomancy.corrosive_acid_projectile", PR), 6, 0, FRONT, 6, 4.2, 6, 6, 6, 3, 1.5, 0);
		row("powder snow tick", TestTags.of("freeze", A), 1, 0, null, 1, 1, 1, 1, 1, 0, 0, 0);
		row("freezing fan", TestTags.of("freeze", A), 8, 0, null, 8, 8, 8, 8, 8, 4, 2, 0);
		double[] all = {5, 5, 5, 5, 5, 5, 5, 5};
		row("ordinary fall, looking down", TestTags.of("fall", A, FA), 5, 90, null, all);
		row("drowning", TestTags.of("drown", A), 5, 0, null, all);
		row("body temperature", TestTags.of("creativeatmosphere.heatstroke", A), 5, 0, null, all);
		row("Biomancy corrosive tick", TestTags.of("biomancy.corrosive_acid"), 5, 0, null, all);
		row("armor-piercing round", TestTags.of("ieRevolver_armorPiercing", A), 5, 0, FRONT, all);
		for (ShieldTier t : ShieldTier.values()) {
			check(!ShieldBlocking.blocks(t, TestTags.of("lava", FI), true, POS, VIEW, 0, null, () -> null), t.id() + " never blocks touching lava");
		}
	}

	static void facingCases() {
		ShieldTier d = ShieldTier.DRAGON;
		Set<ResourceLocation> anvil = TestTags.of("anvil"), drip = TestTags.of("stalagmite", A, FA), saw = TestTags.of("create.mechanical_saw", A);
		check(blocks(d, anvil, -90, null, null) && blocks(d, anvil, -45, null, null), "anvil blocked at pitch -90 and -45");
		check(!blocks(d, anvil, -44, null, null) && !blocks(d, anvil, 0, null, null) && !blocks(d, anvil, 90, null, null), "anvil not blocked at -44, 0, 90");
		check(blocks(d, drip, 90, null, null) && blocks(d, drip, 45, null, null), "dripstone landing blocked at pitch 90 and 45");
		check(!blocks(d, drip, 44, null, null) && !blocks(d, drip, 0, null, null) && !blocks(d, drip, -90, null, null), "dripstone landing not blocked at 44, 0, -90");
		check(!blocks(d, TestTags.of("fall", A, FA), 90, null, null), "ordinary fall never");
		check(!blocks(d, TestTags.of("explosion", EX), 0, null, null), "explosion without a position: not blocked");
		check(!blocks(d, TestTags.of("explosion", EX), 0, BEHIND, null), "explosion behind: not blocked");
		check(!blocks(d, TestTags.of("ieRevolver_casull"), 0, BEHIND, null), "turret bullet from behind: not blocked");
		check(blocks(d, saw, 0, null, FRONT) && !blocks(d, saw, 0, null, BEHIND), "saw in front blocked, behind not");
		check(blocks(d, saw, 0, null, null), "no saw found: any side");
		check(blocks(d, saw, 0, null, new Vec3(-0.3, -0.5, -0.3)), "standing on the saw: any side");
		check(blocks(d, TestTags.of("lava", FI), 0, FRONT, null) && !blocks(d, TestTags.of("lava", FI), 0, BEHIND, null), "Chemthrower lava in front blocked, behind not");
		check(!blocks(d, TestTags.of("ieRevolver_armorPiercing", A), 0, FRONT, null), "armor-piercing round not blocked");
		check(!blocks(ShieldTier.COPPER, TestTags.of("lightningBolt"), 0, BEHIND, null) && blocks(ShieldTier.COPPER, TestTags.of("lightningBolt"), 0, null, null),
				"elemental with a position needs facing, without one it does not");
	}

	static void origins() {
		DamageSource tnt = new DamageSource("explosion.player") {
			@Override public Vec3 getSourcePosition() { return BEHIND; } // the player who lit it
		};
		check(HitOrigin.of(tnt) == BEHIND, "a source's own position is used");
		HitOrigin.blast(tnt, FRONT);
		check(HitOrigin.of(tnt) == FRONT, "the blast wins over the player who lit it");
		DamageSource bullet = new DamageSource("ieRevolver_casull");
		check(HitOrigin.of(bullet) == null && HitOrigin.of(DamageSource.LAVA) == null, "no shot: no position");
		HitOrigin.shot(FRONT);
		check(HitOrigin.of(bullet) == FRONT && HitOrigin.of(DamageSource.LAVA) == FRONT, "turret bullet and Chemthrower lava take the shot's place");
		check(HitOrigin.of(DamageSource.CACTUS) == null, "other hits during a shot keep none");
		HitOrigin.shot(null);
		check(HitOrigin.of(bullet) == null, "the shot ends");
		HitOrigin.realLava(true);
		check(HitOrigin.inRealLava(), "touching lava is marked");
		HitOrigin.realLava(false);
		check(!HitOrigin.inRealLava(), "and unmarked");
	}
}
