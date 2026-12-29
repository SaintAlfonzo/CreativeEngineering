// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import com.SaintAlfonzo.creativecommon.util.HotbarMessages;
import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.pets.GuardRules.Click;
import com.SaintAlfonzo.creativecompat.pets.GuardRules.Scheme;
import com.github.alexthe666.citadel.server.entity.CitadelEntityData;
import com.github.alexthe666.citadel.server.entity.IComandableMob;
import com.github.alexthe668.domesticationinnovation.DomesticationMod;
import com.github.alexthe668.domesticationinnovation.server.entity.ModifedToBeTameable;
import com.github.alexthe668.domesticationinnovation.server.entity.TameableUtils;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The wander and guard modes of pets other than Cozy cats (feature_writeup/pets.md). A pet that slept in a pet bed gets
 * Guard after its free mode: it stays around its bed, or where it stood, and either attacks hostile mobs there (entity
 * type tag {@code creativecompat:guard_pets}) or marks them; both tell the owner. A pet that never slept in one has no
 * wander mode. The mods' saved modes stay as they are: a guard is a pet in its mod's free mode with a mark of ours in its
 * Citadel data, which the client knows too, so both sides read a click alike. While its owner is away it watches only
 * what comes right up to it ({@link #ownerNear}) and keeps its place and its mode.
 */
public final class PetGuard {

	public static final TagKey<EntityType<?>> ATTACKERS =
			TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation("creativecompat", "guard_pets"));

	private static final String GUARD = "creativecompat:guard";
	private static final int CHECK_EVERY = 20;
	private static final int GLOW = 60;
	/** Between two lines about the same pet. */
	private static final int LINE_EVERY = 200;
	private static final String NEXT_LINE = "creativecompat:guard_line";
	private static final int KILLER_RABBIT = 99;

	private record Pushed(LivingEntity pet, Player player, Scheme scheme, int command) {}

	private static final List<Pushed> PUSHED = new ArrayList<>();
	private static final List<TamableAnimal> TAMED = new ArrayList<>();
	private static final Map<Class<?>, Alex> ALEX = new ConcurrentHashMap<>();

	private PetGuard() {}

	// ------------------------------------------------------------------ the pet's own modes

	/** The command methods of an Alex's Mobs class, and its field for a sit the owner asked for. */
	private record Alex(Method get, Method set, Field forcedSit, Method isSitting) {
		static Alex of(Class<?> type) {
			Method get = method(type, "getCommand");
			Method set = method(type, "setCommand", int.class);
			boolean both = get != null && set != null;
			return new Alex(both ? get : null, both ? set : null, field(type), method(type, "isSitting"));
		}

		private static Method method(Class<?> type, String name, Class<?>... args) {
			try {
				return type.getMethod(name, args);
			} catch (NoSuchMethodException e) {
				return null;
			}
		}

		private static Field field(Class<?> type) {
			try {
				return type.getField("forcedSit");
			} catch (NoSuchFieldException e) {
				return null;
			}
		}
	}

	private static Alex alex(LivingEntity pet) {
		return ALEX.computeIfAbsent(pet.getClass(), Alex::of);
	}

	private static ResourceLocation id(LivingEntity pet) {
		return ForgeRegistries.ENTITY_TYPES.getKey(pet.getType());
	}

	private static boolean is(LivingEntity pet, String id) {
		return id(pet).toString().equals(id);
	}

	static Scheme scheme(LivingEntity pet) {
		if (pet instanceof IComandableMob) {
			// Domestication Innovation's three modes can be off, its own pets then sit or stand
			boolean own = "minecraft".equals(id(pet).getNamespace()) || is(pet, "quark:foxhound");
			if (!own || DomesticationMod.CONFIG.trinaryCommandSystem.get()) return Scheme.CITADEL;
			return pet instanceof TamableAnimal ? Scheme.SIT : Scheme.NONE;
		}
		if (alex(pet).get != null) return Scheme.ALEX;
		if (is(pet, "alexsmobs:elephant") || is(pet, "create_confectionery:little_gingerbread_man")) return Scheme.NONE;
		return pet instanceof TamableAnimal ? Scheme.SIT : Scheme.NONE;
	}

	private static int command(LivingEntity pet) {
		if (pet instanceof IComandableMob commandable) return commandable.getCommand();
		try {
			Method get = alex(pet).get;
			return get == null ? 0 : (int) get.invoke(pet);
		} catch (ReflectiveOperationException e) {
			return 0;
		}
	}

	private static void command(LivingEntity pet, int command) {
		if (pet instanceof IComandableMob commandable) {
			commandable.setCommand(command);
			return;
		}
		try {
			Method set = alex(pet).set;
			if (set != null) set.invoke(pet, command);
		} catch (ReflectiveOperationException ignored) {
			// the pet keeps its mode
		}
	}

	/** The command a click turns into 0. */
	private static int last(LivingEntity pet, Scheme scheme) {
		return switch (scheme) {
			case CITADEL -> 2;
			case ALEX -> is(pet, "alexsmobs:crow") || is(pet, "alexsmobs:mantis_shrimp") ? 3 : 2;
			default -> 0;
		};
	}

	/** Sitting for the click, as both sides see it. */
	private static boolean sitting(LivingEntity pet) {
		if (!(pet instanceof TamableAnimal animal)) return pet instanceof ModifedToBeTameable tame && tame.isStayingStill();
		return animal.isInSittingPose() || animal.isOrderedToSit() || shownSitting(animal);
	}

	private static boolean shownSitting(LivingEntity pet) {
		Method method = alex(pet).isSitting;
		try {
			return method != null && method.getReturnType() == boolean.class && (boolean) method.invoke(pet);
		} catch (ReflectiveOperationException e) {
			return false;
		}
	}

	/** Server: told to sit. Gorillas and crocodiles also sit down by themselves, which ends no guard. */
	private static boolean toldToSit(LivingEntity pet) {
		Field forced = alex(pet).forcedSit;
		if (forced != null && forced.getType() == boolean.class) {
			try {
				return forced.getBoolean(pet);
			} catch (IllegalAccessException ignored) {
				// read below
			}
		}
		return pet instanceof TamableAnimal animal && animal.isOrderedToSit();
	}

	/** An empty hand on some pets mounts them, takes what they hold or opens their chest: those clicks stay theirs. */
	private static boolean modeClick(LivingEntity pet, Player player, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty()) return false;
		boolean sneaking = player.isSecondaryUseActive();
		return switch (id(pet).toString()) {
			case "alexsmobs:elephant" -> sneaking && !flag(pet, "isChested");
			case "alexsmobs:grizzly_bear" -> sneaking || pet.isBaby();
			case "alexsmobs:komodo_dragon" -> sneaking || pet.isBaby() || !flag(pet, "isSaddled");
			case "alexsmobs:bald_eagle" -> !sneaking && !glove(player.getOffhandItem());
			case "alexsmobs:crow", "alexsmobs:raccoon" -> !sneaking && pet.getMainHandItem().isEmpty();
			default -> !sneaking;
		};
	}

	private static boolean glove(ItemStack stack) {
		return "falconry_glove".equals(ForgeRegistries.ITEMS.getKey(stack.getItem()).getPath());
	}

	private static boolean flag(LivingEntity pet, String method) {
		try {
			return (boolean) pet.getClass().getMethod(method).invoke(pet);
		} catch (ReflectiveOperationException e) {
			// unknown: leave the click alone
			return true;
		}
	}

	// ------------------------------------------------------------------ the guard's mark

	private static CompoundTag mark(LivingEntity pet) {
		CompoundTag tag = CitadelEntityData.getOrCreateCitadelTag(pet);
		return tag.contains(GUARD) ? tag.getCompound(GUARD) : null;
	}

	/** Used by mixin/FollowOwnerGuardMixin and by {@link Pets#following}. */
	public static boolean guarding(LivingEntity pet) {
		return mark(pet) != null;
	}

	static BlockPos post(LivingEntity pet) {
		CompoundTag mark = mark(pet);
		return mark == null ? null : BlockPos.of(mark.getLong("Post"));
	}

	private static void write(LivingEntity pet, CompoundTag guard) {
		// a changed copy, since the synced value only goes out when it is another object
		CompoundTag tag = CitadelEntityData.getOrCreateCitadelTag(pet).copy();
		if (guard == null) {
			tag.remove(GUARD);
		} else {
			tag.put(GUARD, guard);
		}
		CitadelEntityData.setCitadelTag(pet, tag);
	}

	/** The linked bed when it is near, else the place the pet stands. */
	private static BlockPos findPost(LivingEntity pet) {
		BlockPos bed = TameableUtils.getPetBedPos(pet);
		int range = CompatConfig.PETS.guardPostRange.get();
		boolean near = bed != null && pet.level.dimension().location().toString().equals(TameableUtils.getPetBedDimension(pet))
				&& bed.closerToCenterThan(pet.position(), range);
		return near ? bed : pet.blockPosition();
	}

	private static void start(LivingEntity pet) {
		CompoundTag guard = new CompoundTag();
		guard.putLong("Post", findPost(pet).asLong());
		guard.putString("Dimension", pet.level.dimension().location().toString());
		write(pet, guard);
		if (pet instanceof Mob mob) {
			mob.setTarget(null);
			mob.getNavigation().stop();
		}
	}

	/** Mode changes from elsewhere: the Command Drum (mixin/DiDrumCommandMixin), a revival. */
	public static void stop(LivingEntity pet) {
		if (!guarding(pet)) return;
		write(pet, null);
		if (pet instanceof Mob mob) mob.setTarget(null);
	}

	// ------------------------------------------------------------------ clicks

	/** After everything that may take the click for itself. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onClick(PlayerInteractEvent.EntityInteract event) {
		Player player = event.getEntity();
		if (!(event.getTarget() instanceof LivingEntity pet) || !pet.isAlive() || pet instanceof AbstractHorse || player.isSpectator()
				|| Pets.isCozy(pet) || !Pets.isPet(pet) || !player.getUUID().equals(Pets.owner(pet))) return;
		Scheme scheme = scheme(pet);
		int command = command(pet);
		Click click = GuardRules.click(scheme, command, last(pet, scheme), sitting(pet), Pets.slept(pet), guarding(pet),
				CompatConfig.PETS.guard.get(), modeClick(pet, player, event.getHand()));
		boolean server = !pet.level.isClientSide;
		switch (click) {
			case SKIP_WANDER -> {
				command(pet, 0);
				if (server) PUSHED.add(new Pushed(pet, player, scheme, command));
			}
			case GUARD -> {
				if (server) {
					start(pet);
					line(player, "message.creativecompat.pet.guard", pet);
					pet.playSound(SoundEvents.ITEM_FRAME_ADD_ITEM, 0.4F, 1.4F);
				}
				event.setCanceled(true);
				event.setCancellationResult(InteractionResult.sidedSuccess(!server));
			}
			case RELEASE -> {
				if (server) stop(pet);
			}
			case RELEASE_ONLY -> {
				if (server) {
					stop(pet);
					line(player, "message.creativecompat.pet.guard_end", pet);
				}
				event.setCanceled(true);
				event.setCancellationResult(InteractionResult.sidedSuccess(!server));
			}
			default -> { }
		}
	}

	/** A pet sent past wander: a click that was no mode click gives it its mode back. */
	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		if (!TAMED.isEmpty()) {
			TAMED.forEach(PetGuard::settle);
			TAMED.clear();
		}
		if (PUSHED.isEmpty()) return;
		for (Pushed pushed : PUSHED) {
			if (command(pushed.pet()) == 0) {
				command(pushed.pet(), pushed.command());
			} else if (pushed.player() instanceof ServerPlayer player) {
				HotbarMessages.send(player, "pet_bed", "mode", Component.translatable("message.creativecompat.pet.needs_bed"));
			}
		}
		PUSHED.clear();
	}

	/** From mixin/TamableTameMixin. A new pet starts in its mod's wander mode; settled once its taming is through. */
	public static void tamed(TamableAnimal pet) {
		if (!pet.level.isClientSide && !Pets.isCozy(pet)) TAMED.add(pet);
	}

	private static void settle(TamableAnimal pet) {
		Scheme scheme = scheme(pet);
		if (!scheme.commands() || !pet.isTame() || command(pet) != 0 || Pets.slept(pet)) return;
		command(pet, GuardRules.first(scheme, toldToSit(pet)));
	}

	@SubscribeEvent
	public static void onStopped(ServerStoppedEvent event) {
		PUSHED.clear();
		TAMED.clear();
	}

	private static void line(Player owner, String key, LivingEntity pet) {
		if (owner instanceof ServerPlayer player) {
			HotbarMessages.send(player, "pet", "mode", Component.translatable(key, pet.getDisplayName()));
		}
	}

	/** Used by mixin/DiDrumCommandMixin: whether the drum may give this command. */
	public static boolean drum(Object animal, int command) {
		return !(animal instanceof LivingEntity pet) || GuardRules.drum(command, Pets.slept(pet));
	}

	// ------------------------------------------------------------------ the guard itself

	/** Axolotls and frogs run on a brain, which goals do not steer: they only mark. */
	private static boolean brain(LivingEntity pet) {
		return pet instanceof Axolotl || pet instanceof Frog;
	}

	static boolean attacks(LivingEntity pet) {
		return !brain(pet) && (pet.getType().is(ATTACKERS) || pet instanceof Rabbit rabbit && rabbit.getRabbitType() == KILLER_RABBIT);
	}

	@SubscribeEvent
	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide || !(event.getEntity() instanceof Mob mob) || brain(mob) || Pets.isCozy(mob)
				|| !(mob instanceof TamableAnimal) && !(mob instanceof ModifedToBeTameable)) return;
		mob.goalSelector.addGoal(3, new PetGuardGoal(mob));
		mob.targetSelector.addGoal(1, new PetGuardTargetGoal(mob));
	}

	@SubscribeEvent
	public static void onLivingTick(LivingEvent.LivingTickEvent event) {
		LivingEntity pet = event.getEntity();
		if (pet.level.isClientSide || (pet.tickCount + pet.getId()) % CHECK_EVERY != 0
				|| !(pet instanceof TamableAnimal) && !(pet instanceof ModifedToBeTameable)) return;
		CompoundTag mark = mark(pet);
		if (mark == null) return;
		boolean here = pet.level.dimension().location().toString().equals(mark.getString("Dimension"));
		if (!Pets.isPet(pet) || GuardRules.ends(scheme(pet), command(pet), toldToSit(pet), Pets.slept(pet), here,
				CompatConfig.PETS.guard.get())) {
			stop(pet);
			return;
		}
		if (attacks(pet) || !lineDue(pet) || !ownerNear(pet, post(pet))) return;
		LivingEntity hostile = nearest(pet, false);
		if (hostile != null) alert(pet, hostile);
	}

	/** The owner is around: in this dimension and within {@code guardOwnerRange} of the pet or its post. */
	public static boolean ownerNear(LivingEntity pet, BlockPos post) {
		UUID id = Pets.owner(pet);
		Player owner = id == null ? null : pet.level.getPlayerByUUID(id);
		boolean here = owner != null && owner.isAlive() && !owner.isSpectator();
		return GuardRules.ownerNear(here ? owner.distanceToSqr(pet) : -1, here ? owner.distanceToSqr(Vec3.atCenterOf(post)) : -1,
				CompatConfig.PETS.guardOwnerRange.get());
	}

	/** The nearest hostile mob the pet sees inside the guarded radius; with its owner away, right next to it. */
	static LivingEntity nearest(LivingEntity pet, boolean attack) {
		BlockPos post = post(pet);
		if (post == null) return null;
		GuardRules.Watch watch = GuardRules.watch(ownerNear(pet, post), CompatConfig.PETS.guardRadius.get(), CompatConfig.PETS.guardAloneRange.get());
		double radius = watch.radius();
		Vec3 center = watch.fromPost() ? Vec3.atCenterOf(post) : pet.position();
		LivingEntity best = null;
		double bestDistance = Double.MAX_VALUE;
		for (LivingEntity mob : pet.level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(center, 2 * radius + 1, 2 * radius + 1, 2 * radius + 1),
				found -> found instanceof Enemy)) {
			double distance = mob.distanceToSqr(pet);
			if (mob == pet || distance >= bestDistance || mob.distanceToSqr(center) > radius * radius || !hostile(mob)
					|| attack && !mayAttack(pet, mob) || !pet.hasLineOfSight(mob)) continue;
			best = mob;
			bestDistance = distance;
		}
		return best;
	}

	/** Endermen and zombified piglins count only once they are angry; golems, bees and anybody's pets never do. */
	static boolean hostile(LivingEntity mob) {
		if (!(mob instanceof Enemy) || !mob.isAlive() || mob.isInvulnerable() || mob.isInvisible() || Pets.isPet(mob)) return false;
		return !(mob instanceof NeutralMob neutral) || neutral.isAngry();
	}

	static boolean mayAttack(LivingEntity pet, LivingEntity mob) {
		if (!pet.canAttack(mob) || pet.isAlliedTo(mob)) return false;
		if (pet instanceof ModifedToBeTameable tame) return tame.isValidAttackTarget(mob);
		if (!(pet instanceof TamableAnimal animal)) return true;
		LivingEntity owner = animal.getOwner();
		// vanilla's own rule needs the owner; without one, what wolves always leave alone
		return owner == null ? !(mob instanceof Creeper) && !(mob instanceof Ghast) : animal.wantsToAttack(mob, owner);
	}

	private static boolean lineDue(LivingEntity pet) {
		return pet.level.getGameTime() >= pet.getPersistentData().getLong(NEXT_LINE);
	}

	/** Glow on the monster and a line for the owner, at most every 10 seconds for a pet; nothing while the owner is away. */
	static void alert(LivingEntity pet, LivingEntity hostile) {
		BlockPos post = post(pet);
		if (!lineDue(pet) || post == null || !ownerNear(pet, post)) return;
		pet.getPersistentData().putLong(NEXT_LINE, pet.level.getGameTime() + LINE_EVERY);
		hostile.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW, 0, false, false));
		UUID owner = Pets.owner(pet);
		Player player = owner == null ? null : pet.level.getPlayerByUUID(owner);
		if (player instanceof ServerPlayer online) {
			HotbarMessages.send(online, "pet", "marked", Component.translatable("message.creativecompat.pet.marked", pet.getDisplayName()));
		}
	}
}
