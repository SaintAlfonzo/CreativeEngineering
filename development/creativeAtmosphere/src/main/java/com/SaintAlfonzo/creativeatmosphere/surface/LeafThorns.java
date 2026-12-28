package com.SaintAlfonzo.creativeatmosphere.surface;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativecommon.effect.SteadyRules;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import org.jetbrains.annotations.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;

/**
 * Leaf thorns and mob pathing in leaf piles (plan_post_scratch_1115.md G4e, G7.13, G7.14), server side.
 *
 * <p>Thorns: a player (only players) in a leaf layer block ({@code #creativeatmosphere:passthrough_layers_open}) of at
 * least {@code thornLayers} layers, moving fast enough for the pile ({@link LayerMotion#thornPrick}, G11:
 * {@code thornMinSpeed} x walking speed in a full pile, {@code thornPartialMinSpeed} x walking speed (sprinting) in a
 * partial one, measured against that pile's own slowdown), is checked once every {@code thornCooldownTicks}: with chance
 * {@code thornChance x (4 - armor pieces) / 4} ({@link LayerMotion#thornChance}) it takes half a heart of sweet berry
 * bush damage ({@code DamageSource.SWEET_BERRY_BUSH}, so death messages and armor match the bush). Creative and
 * spectator players and the exempt mobs never count (exempt entities have no counted cells). Reads the pass-through
 * result the player's own move left ({@link PassState#result}).
 *
 * <p>Pathing ({@code mixin/LeafPilePathMixin}, {@code McaLeafPilePathMixin}): a leaf pile of {@code pathBlockLayers} or
 * more is a sweet-berry-like node ({@code DAMAGE_OTHER}) for every mob, the exempt ones included.
 */
public final class LeafThorns {

	private LeafThorns() {}

	/** End of each server player tick. */
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)) return;
		PassState st = PassThrough.state(p, false);
		double x = p.getX(), z = p.getZ();
		if (st == null) return;
		double dx = x - st.thornX, dz = z - st.thornZ;
		st.thornX = x;
		st.thornZ = z;
		if (!AtmosphereConfig.SPEC.isLoaded()) return;
		AtmosphereConfig.Surface.Passthrough c = AtmosphereConfig.SURFACE.passthrough;
		double base = c.thornChance.get();
		if (base <= 0.0 || st.result.leafLayers < c.thornLayers.get()) return;
		if (p.isCreative() || p.isSpectator()) return;
		PassValues values = PassValues.local();
		if (!values.enabled || PassThrough.skipsEntity(p)) return;
		long now = p.level.getGameTime();
		if (now < st.thornNext) return;
		double speed = Math.sqrt(dx * dx + dz * dz);
		if (speed > 2.0) return; // a teleport, not a step
		int layers = st.result.leafLayers;
		BlockState pile = p.level.getBlockState(BlockPos.of(st.result.leafCell));
		int max = PassGrowth.layersMax(pile);
		if (max <= 0) max = SnowLayers.FULL;
		double pileWalk = PassThrough.layerWalk(pile, values.tier(PassTier.LAYERS), values);
		if (Double.isNaN(pileWalk)) pileWalk = values.tier(PassTier.LAYERS).leafMaxSlow();
		// Steady walks at full speed in every pile: measured against its own slowdown, a walk would pass for a sprint
		if (SteadyRules.isSteady(p)) pileWalk = 1.0;
		if (!LayerMotion.thornPrick(speed, pileWalk, layers, max, c.thornMinSpeed.get(), c.thornPartialMinSpeed.get(),
				p.isSprinting())) return;
		st.thornNext = now + c.thornCooldownTicks.get();
		double chance = LayerMotion.thornChance(base, armorPieces(p));
		if (chance > 0.0 && p.getRandom().nextDouble() < chance) p.hurt(DamageSource.SWEET_BERRY_BUSH, 1.0F);
	}

	/** Items in the four armor slots (an elytra in the chest slot counts). */
	static int armorPieces(ServerPlayer p) {
		int n = 0;
		for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			if (!p.getItemBySlot(s).isEmpty()) n++;
		}
		return n;
	}

	/** True while a node evaluator plans for a mob in {@code passthrough_exempt/leaf_layers} (server thread). */
	private static final ThreadLocal<boolean[]> LEAF_EXEMPT_PATH = ThreadLocal.withInitial(() -> new boolean[1]);

	/**
	 * Start of a path search ({@code mixin/SnowPathMixin}): foxes and bees walk and fly through leaf piles but must not
	 * plan through them (plan_misc_1117.md 1). Foxes take {@code DAMAGE_OTHER} at no cost (sweet berry bushes), so for
	 * them a deep pile is {@code DAMAGE_CACTUS} ({@link #pathType}).
	 */
	public static void beginPath(@Nullable Mob mob) {
		LEAF_EXEMPT_PATH.get()[0] = mob != null && mob.getType().is(PassThrough.exemptLeafLayersTag());
	}

	public static void endPath() {
		LEAF_EXEMPT_PATH.get()[0] = false;
	}

	/**
	 * Path type of a deep leaf pile for the mob planning now: {@code DAMAGE_CACTUS} (malus -1, foxes and bees keep it)
	 * for the leaf-layer exempt mobs, else {@code DAMAGE_OTHER}. Not {@code BLOCKED}: vanilla's
	 * {@code getBlockPathTypeStatic} makes the open cell above a {@code BLOCKED} cell {@code WALKABLE}, so a fox planned
	 * a step up onto the pile and walked through it (no collision; creative-compat-publish #19). {@code DAMAGE_CACTUS},
	 * like {@code DAMAGE_OTHER}, carries to the cell above.
	 */
	public static BlockPathTypes pathType() {
		return pathType(LEAF_EXEMPT_PATH.get()[0]);
	}

	/** {@link #pathType()} for a given exemption (headless check). */
	public static BlockPathTypes pathType(boolean leafExempt) {
		return leafExempt ? BlockPathTypes.DAMAGE_CACTUS : BlockPathTypes.DAMAGE_OTHER;
	}

	/** A leaf layer block of {@code pathBlockLayers} or more (server values; system and switch on). */
	public static boolean blocksPath(BlockState state) {
		if (state.isAir() || !PassThrough.openLayers(state)) return false;
		if (!AtmosphereConfig.SPEC.isLoaded()) return false;
		if (!PassValues.local().enabled) return false;
		int min = AtmosphereConfig.SURFACE.passthrough.pathBlockLayers.get();
		return min <= 8 && PassGrowth.layers(state) >= min;
	}
}
