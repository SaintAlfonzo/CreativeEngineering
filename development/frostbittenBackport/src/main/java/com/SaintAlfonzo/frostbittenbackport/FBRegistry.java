// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport;

import com.SaintAlfonzo.frostbittenbackport.effect.FreezingEffect;
import com.SaintAlfonzo.frostbittenbackport.entity.Frostbitten;
import com.SaintAlfonzo.frostbittenbackport.entity.IceBall;
import com.SaintAlfonzo.frostbittenbackport.entity.Parched;
import com.SaintAlfonzo.frostbittenbackport.item.IceBallItem;
import com.SaintAlfonzo.frostbittenbackport.item.SharpIcicleItem;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Everything Frostbitten Backport registers (blocks: {@link com.SaintAlfonzo.frostbittenbackport.block.FBBlocks}, features:
 * {@link com.SaintAlfonzo.frostbittenbackport.worldgen.FBFeatures}). Ids follow 26.4 with Frostbite renamed Frostbitten. */
public final class FBRegistry {
	private FBRegistry() {}

	private static final String ID = FrostbittenBackport.MOD_ID;

	public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
	public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ID);
	public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(ForgeRegistries.POTIONS, ID);
	public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
	public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, ID);

	// ---------------------------------------------------------------------------------------------------- entities

	/** 26.4's Frostbite zombie, renamed. */
	public static final RegistryObject<EntityType<Frostbitten>> FROSTBITTEN = ENTITY_TYPES.register("frostbitten",
			() -> EntityType.Builder.<Frostbitten>of(Frostbitten::new, MobCategory.MONSTER)
					.sized(0.6F, 1.95F).clientTrackingRange(8).build(ID + ":frostbitten"));
	/** 26.4's desert skeleton. */
	public static final RegistryObject<EntityType<Parched>> PARCHED = ENTITY_TYPES.register("parched",
			() -> EntityType.Builder.<Parched>of(Parched::new, MobCategory.MONSTER)
					.sized(0.6F, 1.99F).clientTrackingRange(8).build(ID + ":parched"));
	public static final RegistryObject<EntityType<IceBall>> ICE_BALL_ENTITY = ENTITY_TYPES.register("ice_ball",
			() -> EntityType.Builder.<IceBall>of(IceBall::new, MobCategory.MISC)
					.sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build(ID + ":ice_ball"));

	// ---------------------------------------------------------------------------------------------------- items

	public static final RegistryObject<Item> ICE_BALL = ITEMS.register("ice_ball",
			() -> new IceBallItem(new Item.Properties().stacksTo(FrostbittenRules.ICE_BALL_STACK).tab(CreativeModeTab.TAB_MISC)));
	/**
	 * The sharp icicle is registered only when Immersive Weathering is not loaded (CS-168, row temperature #85): with it,
	 * its icicle is the one icicle and the Frostbitten holds that ({@code icicleItem}); a saved sharp icicle stack is
	 * remapped by the pack's swap list. Null when not registered.
	 */
	public static final boolean SHARP_ICICLE_ON = !net.minecraftforge.fml.ModList.get().isLoaded("immersive_weathering");
	@org.jetbrains.annotations.Nullable
	public static final RegistryObject<Item> SHARP_ICICLE = SHARP_ICICLE_ON ? ITEMS.register("sharp_icicle",
			() -> new SharpIcicleItem(new Item.Properties().durability(FrostbittenRules.ICICLE_DURABILITY).tab(CreativeModeTab.TAB_COMBAT)))
			: null;
	/** White on white: the 26.4 egg texture is drawn untinted. */
	public static final RegistryObject<Item> FROSTBITTEN_SPAWN_EGG = ITEMS.register("frostbitten_spawn_egg",
			() -> new ForgeSpawnEggItem(FROSTBITTEN, 0xFFFFFF, 0xFFFFFF, new Item.Properties().tab(CreativeModeTab.TAB_MISC)));

	public static final RegistryObject<Item> PARCHED_SPAWN_EGG = ITEMS.register("parched_spawn_egg",
			() -> new ForgeSpawnEggItem(PARCHED, 0xFFFFFF, 0xFFFFFF, new Item.Properties().tab(CreativeModeTab.TAB_MISC)));

	// ---------------------------------------------------------------------------------------------------- effect, potions

	public static final RegistryObject<MobEffect> FREEZING = EFFECTS.register("freezing",
			() -> new FreezingEffect(MobEffectCategory.HARMFUL, 0x9EEEEE));
	/** Both are named "freezing" so the potion, splash, lingering and arrow names share one lang key each. */
	public static final RegistryObject<Potion> FREEZING_POTION = POTIONS.register("freezing",
			() -> new Potion("freezing", new MobEffectInstance(FREEZING.get(), FrostbittenRules.POTION_TICKS)));
	public static final RegistryObject<Potion> LONG_FREEZING_POTION = POTIONS.register("long_freezing",
			() -> new Potion("freezing", new MobEffectInstance(FREEZING.get(), FrostbittenRules.LONG_POTION_TICKS)));

	public static final RegistryObject<SimpleParticleType> FREEZING_PARTICLE = PARTICLES.register("freezing",
			() -> new SimpleParticleType(false));

	// ---------------------------------------------------------------------------------------------------- sounds

	public static final RegistryObject<SoundEvent> FROSTBITTEN_AMBIENT = sound("entity.frostbitten.ambient");
	public static final RegistryObject<SoundEvent> FROSTBITTEN_HURT = sound("entity.frostbitten.hurt");
	public static final RegistryObject<SoundEvent> FROSTBITTEN_DEATH = sound("entity.frostbitten.death");
	public static final RegistryObject<SoundEvent> FROSTBITTEN_STEP = sound("entity.frostbitten.step");
	public static final RegistryObject<SoundEvent> FROSTBITTEN_THROW = sound("entity.frostbitten.throw");
	public static final RegistryObject<SoundEvent> FROSTBITTEN_TO_ZOMBIE = sound("entity.frostbitten.converted_to_zombie");
	public static final RegistryObject<SoundEvent> ZOMBIE_TO_FROSTBITTEN = sound("entity.zombie.converted_to_frostbitten");
	public static final RegistryObject<SoundEvent> DROWNED_TO_ZOMBIE = sound("entity.drowned.converted_to_zombie");
	public static final RegistryObject<SoundEvent> ICE_BALL_THROW = sound("entity.ice_ball.throw");
	public static final RegistryObject<SoundEvent> ICE_BALL_BREAK = sound("entity.ice_ball.break");
	public static final RegistryObject<SoundEvent> FREEZING_APPLIED = sound("event.mob_effect.freezing");

	public static final RegistryObject<SoundEvent> PARCHED_AMBIENT = sound("entity.parched.ambient");
	public static final RegistryObject<SoundEvent> PARCHED_HURT = sound("entity.parched.hurt");
	public static final RegistryObject<SoundEvent> PARCHED_DEATH = sound("entity.parched.death");
	public static final RegistryObject<SoundEvent> PARCHED_STEP = sound("entity.parched.step");

	// 26.4 block sound sets
	public static final RegistryObject<SoundEvent> BRITTLE_ICE_BREAK = sound("block.brittle_ice.break");
	public static final RegistryObject<SoundEvent> BRITTLE_ICE_STEP = sound("block.brittle_ice.step");
	public static final RegistryObject<SoundEvent> BRITTLE_ICE_PLACE = sound("block.brittle_ice.place");
	public static final RegistryObject<SoundEvent> BRITTLE_ICE_HIT = sound("block.brittle_ice.hit");
	public static final RegistryObject<SoundEvent> BRITTLE_ICE_FALL = sound("block.brittle_ice.fall");
	public static final RegistryObject<SoundEvent> BRITTLE_ICE_CRACK = sound("block.brittle_ice.crack");
	public static final RegistryObject<SoundEvent> ICE_CRYSTAL_BREAK = sound("block.ice_crystal.break");
	public static final RegistryObject<SoundEvent> ICE_CRYSTAL_STEP = sound("block.ice_crystal.step");
	public static final RegistryObject<SoundEvent> ICE_CRYSTAL_PLACE = sound("block.ice_crystal.place");
	public static final RegistryObject<SoundEvent> ICE_CRYSTAL_HIT = sound("block.ice_crystal.hit");
	public static final RegistryObject<SoundEvent> ICE_CRYSTAL_FALL = sound("block.ice_crystal.fall");
	public static final RegistryObject<SoundEvent> ICE_CRYSTAL_AMBIENT = sound("block.ice_crystal.ambient");
	public static final RegistryObject<SoundEvent> ICICLE_BREAK = sound("block.icicle.break");
	public static final RegistryObject<SoundEvent> ICICLE_STEP = sound("block.icicle.step");
	public static final RegistryObject<SoundEvent> ICICLE_PLACE = sound("block.icicle.place");
	public static final RegistryObject<SoundEvent> ICICLE_HIT = sound("block.icicle.hit");
	public static final RegistryObject<SoundEvent> ICICLE_FALL = sound("block.icicle.fall");
	public static final RegistryObject<SoundEvent> ICICLE_LAND = sound("block.icicle.land");
	public static final RegistryObject<SoundEvent> PACKED_ICE_BREAK = sound("block.packed_ice.break");
	public static final RegistryObject<SoundEvent> PACKED_ICE_STEP = sound("block.packed_ice.step");
	public static final RegistryObject<SoundEvent> PACKED_ICE_PLACE = sound("block.packed_ice.place");
	public static final RegistryObject<SoundEvent> PACKED_ICE_HIT = sound("block.packed_ice.hit");
	public static final RegistryObject<SoundEvent> PACKED_ICE_FALL = sound("block.packed_ice.fall");

	private static RegistryObject<SoundEvent> sound(String name) {
		return SOUNDS.register(name, () -> new SoundEvent(new ResourceLocation(ID, name)));
	}

	static void register(IEventBus bus) {
		ENTITY_TYPES.register(bus);
		com.SaintAlfonzo.frostbittenbackport.block.FBBlocks.BLOCKS.register(bus);
		com.SaintAlfonzo.frostbittenbackport.block.FBBlocks.init();
		com.SaintAlfonzo.frostbittenbackport.worldgen.FBFeatures.FEATURES.register(bus);
		com.SaintAlfonzo.frostbittenbackport.worldgen.rule.FBRuleTests.RULE_TESTS.register(bus);
		ITEMS.register(bus);
		EFFECTS.register(bus);
		POTIONS.register(bus);
		SOUNDS.register(bus);
		PARTICLES.register(bus);
		bus.addListener(FBRegistry::attributes);
		bus.addListener(FBRegistry::spawnPlacements);
	}

	private static void attributes(EntityAttributeCreationEvent e) {
		e.put(FROSTBITTEN.get(), Frostbitten.createAttributes().build());
		e.put(PARCHED.get(), Parched.createAttributes().build());
	}

	private static void spawnPlacements(SpawnPlacementRegisterEvent e) {
		e.register(FROSTBITTEN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		e.register(PARCHED.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
	}
}
