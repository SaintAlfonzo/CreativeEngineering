// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.conversion;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import com.SaintAlfonzo.creativeflesh.fth.FthAllowlist;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

/**
 * Flesh conversions (plan_flesh_that_hates.md section 4, plan_creative_flesh.md D6): what a victim becomes, the Heap and
 * flesh checks, spawning the new flesh mob and the conversion effect. The events are {@link StandingConversion} and
 * {@link DeathConversion}; Java callers (the incubator spawns of D7) use {@link #spawn} and {@link #effect}.
 *
 * <p>Targets: {@code #creativeflesh:flesh_converts/pillager} -> Flesh Pillager; {@code /humanoid} (R9, players included)
 * -> Flesh Humanoid (random model, {@code FthModels}); {@code /large} -> Flesh Animal; {@code /small} -> Pincher; any other
 * {@link Animal} by hitbox width against {@code largeAnimalWidth} (R3). Standing conversion only for
 * {@code /standing}.
 */
public final class FleshConversions {

	public static final ResourceKey<Biome> HEAP =
			ResourceKey.create(Registry.BIOME_REGISTRY, new ResourceLocation("biomesoplenty", "visceral_heap"));

	/** Ground a standing conversion needs: BOP Flesh, Porous Flesh and the Entrails set. */
	public static final TagKey<Block> GROUND = TagKey.create(Registry.BLOCK_REGISTRY, id("conversion_ground"));

	public static final TagKey<EntityType<?>> STANDING = entityTag("flesh_converts/standing");
	public static final TagKey<EntityType<?>> PILLAGER = entityTag("flesh_converts/pillager");
	public static final TagKey<EntityType<?>> HUMANOID = entityTag("flesh_converts/humanoid");
	public static final TagKey<EntityType<?>> LARGE = entityTag("flesh_converts/large");
	public static final TagKey<EntityType<?>> SMALL = entityTag("flesh_converts/small");

	public static final ResourceLocation FLESH_PILLAGER = fth("infected_pillager");
	public static final ResourceLocation FLESH_HUMANOID = fth("scp_6101");
	public static final ResourceLocation FLESH_ANIMAL = fth("scp_6102");
	public static final ResourceLocation PINCHER = fth("scp_6103");

	/** Tolerance for the float hitbox width against the double largeAnimalWidth setting. */
	private static final double WIDTH_EPSILON = 1.0E-4;

	private FleshConversions() {}

	/** The flesh mob a victim of this type turns into, or null when it does not convert (FTH plan 4.2). */
	@Nullable
	public static ResourceLocation targetOf(LivingEntity victim) {
		EntityType<?> type = victim.getType();
		if (type.is(PILLAGER)) return FLESH_PILLAGER;
		if (type.is(HUMANOID)) return FLESH_HUMANOID;
		if (type.is(LARGE)) return FLESH_ANIMAL;
		if (type.is(SMALL)) return PINCHER;
		if (victim instanceof Animal) {
			// Entity widths are floats (0.9f reads 0.8999999 as a double), so compare with a small tolerance.
			return victim.getBbWidth() + WIDTH_EPSILON >= CFConfig.CONVERSION.largeAnimalWidth.get() ? FLESH_ANIMAL : PINCHER;
		}
		return null;
	}

	/** The standing conversion's target: Flesh Pillager for {@code /pillager}, else Flesh Humanoid. */
	public static ResourceLocation standingTargetOf(LivingEntity mob) {
		return mob.getType().is(PILLAGER) ? FLESH_PILLAGER : FLESH_HUMANOID;
	}

	/** Whether the position is in the Visceral Heap. */
	public static boolean inHeap(ServerLevel level, BlockPos pos) {
		return level.getBiome(pos).is(HEAP);
	}

	/** Whether the entity stands on {@link #GROUND} inside the Heap. */
	public static boolean onFleshInHeap(LivingEntity entity) {
		if (!(entity.level instanceof ServerLevel level) || !entity.isOnGround()) return false;
		BlockPos below = entity.getOnPos();
		return level.getBlockState(below).is(GROUND) && inHeap(level, entity.blockPosition());
	}

	/**
	 * Spawns a flesh mob of {@code typeId} at a spot and rotation, finalized as a {@link MobSpawnType#CONVERSION} (the
	 * Humanoid's and Animal's random models come from there). Returns the added mob, or null if the type is missing or
	 * not a {@link Mob}. No effect; call {@link #effect} for it.
	 */
	@Nullable
	public static Mob spawn(ServerLevel level, ResourceLocation typeId, Vec3 pos, float yRot, float xRot,
			MobSpawnType reason) {
		EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(typeId);
		if (type == null || !ForgeRegistries.ENTITY_TYPES.containsKey(typeId)) return null;
		Entity created = type.create(level);
		if (!(created instanceof Mob mob)) {
			if (created != null) created.discard();
			return null;
		}
		mob.moveTo(pos.x, pos.y, pos.z, yRot, xRot);
		mob.setYHeadRot(yRot);
		mob.setYBodyRot(yRot);
		mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), reason, null, null);
		if (mob.isRemoved()) return null;
		level.addFreshEntity(mob);
		return mob;
	}

	/**
	 * Converts {@code old} into a flesh mob of {@code typeId}: same spot and rotation, custom name and persistence kept,
	 * {@link ForgeEventFactory#onLivingConvert} fired, the effect sent. {@code discardOld} removes the old mob (standing
	 * conversion; a villager frees its job site, bed and meeting point first). Players are never discarded.
	 */
	@Nullable
	public static Mob convert(LivingEntity old, ResourceLocation typeId, boolean discardOld) {
		if (!(old.level instanceof ServerLevel level)) return null;
		AABB box = old.getBoundingBox();
		Mob mob = spawn(level, typeId, old.position(), old.getYRot(), old.getXRot(), MobSpawnType.CONVERSION);
		if (mob == null) {
			CreativeFlesh.LOGGER.warn("[creativeflesh] conversion of {} to {} failed: no such mob", old, typeId);
			return null;
		}
		carryOver(old, mob);
		if (discardOld && !(old instanceof Player)) {
			if (old instanceof Villager villager) Villager.POI_MEMORIES.keySet().forEach(villager::releasePoi);
			old.discard();
		}
		effect(level, box);
		return mob;
	}

	/** Custom name (and its visibility) and persistence from the old mob; fires {@code LivingConversionEvent.Post}. */
	public static void carryOver(LivingEntity old, Mob mob) {
		if (old.hasCustomName()) {
			mob.setCustomName(old.getCustomName());
			mob.setCustomNameVisible(old.isCustomNameVisible());
		}
		if (old instanceof Mob oldMob && oldMob.isPersistenceRequired()) mob.setPersistenceRequired();
		ForgeEventFactory.onLivingConvert(old, mob);
	}

	/**
	 * The conversion effect over a hitbox (FTH plan 4.3): one packet to the chunk's trackers (red dust by volume,
	 * falling flesh chunks), plus the squelch. Counts and scale from {@code [conversion]}. Reusable for any flesh
	 * emergence (incubator spawns).
	 */
	public static void effect(ServerLevel level, AABB box) {
		CFConfig.Conversion cfg = CFConfig.CONVERSION;
		double volume = Math.max(0.0, box.getXsize() * box.getYsize() * box.getZsize());
		int dust = count(volume, cfg.dustPerBlock.get(), cfg.dustMin.get(), cfg.dustMax.get());
		int chunks = count(volume, cfg.chunksPerBlock.get(), cfg.chunksMin.get(), cfg.chunksMax.get());
		ConversionNet.sendEffect(level, new ConversionNet.Effect(box, dust, chunks, cfg.chunkScale.get().floatValue()));
		String soundId = cfg.sound.get();
		ResourceLocation rl = soundId.isBlank() ? null : ResourceLocation.tryParse(soundId);
		SoundEvent sound = rl == null ? null : ForgeRegistries.SOUND_EVENTS.getValue(rl);
		if (sound != null) {
			Vec3 c = box.getCenter();
			level.playSound(null, c.x, c.y, c.z, sound, SoundSource.HOSTILE, cfg.soundVolume.get().floatValue(),
					0.8F + level.getRandom().nextFloat() * 0.3F);
		}
	}

	private static int count(double volume, double perBlock, int min, int max) {
		int n = (int) Math.ceil(volume * perBlock);
		return Mth.clamp(n, Math.min(min, max), max);
	}

	private static ResourceLocation id(String path) {
		return new ResourceLocation(CreativeFlesh.MOD_ID, path);
	}

	private static ResourceLocation fth(String path) {
		return new ResourceLocation(FthAllowlist.MOD_ID, path);
	}

	private static TagKey<EntityType<?>> entityTag(String path) {
		return TagKey.create(Registry.ENTITY_TYPE_REGISTRY, id(path));
	}
}
