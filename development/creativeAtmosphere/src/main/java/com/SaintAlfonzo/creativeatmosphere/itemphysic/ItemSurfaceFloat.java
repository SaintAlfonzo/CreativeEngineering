// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.surface.PassThrough;
import com.SaintAlfonzo.creativeatmosphere.surface.PassTier;
import com.SaintAlfonzo.creativeatmosphere.surface.SurfaceLayers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;
import team.creative.itemphysic.ItemPhysic;
import team.creative.itemphysic.server.ItemPhysicServer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Surface floating for dropped items under ItemPhysic (feature_writeup/item_physics.md 10; rulings 9.6 R4, R16, R17,
 * R23). ItemPhysic's floaters dive about 2.8 blocks from a 3-block drop and bob for good, and nothing floats in lava.
 * This replaces ItemPhysic's vertical force with a damped surface spring for three kinds of item:
 * <ul>
 *   <li><b>skim</b> ({@code physics/skims}: foliage, fiber, light powder) rests on the water surface;</li>
 *   <li><b>float</b> (every other floater, with {@code damping} on) dips once, then rests just below it;</li>
 *   <li><b>lava</b> ({@link ItemPhysicSplit#lavaSkims}: lavaproof, fire resistant or glint, not a heavy block) rests on
 *       the lava surface;</li>
 *   <li><b>lavaRise</b> ({@link ItemPhysicSplit#lavaRises}: a heavy block, {@code physics/lava_sinks}, that survives
 *       lava) sinks a short way, then rises and rests on the surface (P8). Simulated from a 2-block drop: dips about
 *       0.67, rests 0.1 below the surface.</li>
 * </ul>
 * In the fluid: {@code vy = vy0 x drag + clamp((rest - y) x spring, +-maxPush)}, where {@code vy0} is the speed before
 * ItemPhysic's own change this tick (taken by the drag twice while still sinking at or below the rest height) and
 * {@code rest} the surface less the motion's depth. Simulated: from a 3-block drop a skimmer dips
 * about 0.14 below the surface, a damped floater 0.52 (ItemPhysic's float: 2.8, then a 0.35 bob for good); a
 * lavaproof item from 2 blocks onto lava 0.2. None bob once settled. In the air a skimmer about to
 * pass its rest height this tick is stopped there (entry look-ahead), so a fast drop does not overshoot.
 *
 * <p><b>Sinkable layers (R23):</b> a skimmer (water or lava) also rests on top of snow layers, the pass-through layer
 * tier and the surface layers, whose collision lets items sink into them; the outline top counts as the ground.
 *
 * <p>Called from {@code mixin/ItemPhysicServerMixin} at the HEAD (records the speed) and every RETURN of
 * {@code ItemPhysicServer.updatePre}, on both sides: item motion is simulated on the client too and the tags are synced.
 */
public final class ItemSurfaceFloat {

	private ItemSurfaceFloat() {}

	/** Highest fluid block walked up to find the surface. */
	private static final int MAX_DEPTH = 8;
	/** Ground friction for a skimmer held on a layer top (vanilla block friction 0.6; the item is not on ground). */
	private static final double LAYER_FRICTION = 0.6;

	/**
	 * Fluids without the water tag in which items move as in water: Bile (Biomancy's acid, row mod-integration #77). They
	 * stay out of {@code minecraft:water}, or mobs would breathe them and farmland would use them.
	 */
	private static final TagKey<Fluid> LIKE_WATER =
			TagKey.create(Registry.FLUID_REGISTRY, new ResourceLocation("creativeatmosphere", "items_float_as_in_water"));
	private static final Predicate<FluidState> WATER = fs -> fs.is(FluidTags.WATER) || fs.is(LIKE_WATER);
	private static final Predicate<FluidState> LAVA = fs -> fs.is(FluidTags.LAVA);
	/** Push of flowing water on an item per tick, and its smallest one (vanilla, as in ItemPhysicServer). */
	private static final double FLOW = 0.014, MIN_FLOW = 0.0045;

	private static final ThreadLocal<double[]> VY_BEFORE = ThreadLocal.withInitial(() -> new double[1]);

	/** HEAD of {@code updatePre}: the vertical speed before ItemPhysic's change. */
	public static void before(ItemEntity item) {
		VY_BEFORE.get()[0] = item.getDeltaMovement().y;
	}

	/** Every RETURN of {@code updatePre} (the no-fluid branch returns early). */
	public static void after(ItemEntity item) {
		if (!AtmosphereConfig.SPEC.isLoaded() || item.isNoGravity()) return;   // NoGravity: held in a web, or a mod's
		ItemStack stack = item.getItem();
		if (stack.isEmpty()) return;
		AtmosphereConfig.ItemPhysics cfg = AtmosphereConfig.ITEM_PHYSICS;
		Fluid fluid = ItemPhysicServer.fluid.get();
		if (fluid != null) {
			if (fluid.is(LIKE_WATER)) flow(item);
			inFluid(item, stack, fluid, cfg);
		} else {
			inAir(item, stack, cfg);
		}
	}

	/** ItemPhysic pushes items only in fluids of the water and lava tags. */
	private static void flow(ItemEntity item) {
		BlockPos pos = item.blockPosition();
		FluidState fs = item.level.getFluidState(pos);
		Vec3 push = fs.getFlow(item.level, pos);
		if (push.lengthSqr() < 1.0E-6) return;
		double depth = pos.getY() + fs.getHeight(item.level, pos) - item.getY();
		push = push.normalize().scale(Math.max(MIN_FLOW, FLOW * Mth.clamp(depth / 0.4, 0.0, 1.0)));
		item.setDeltaMovement(item.getDeltaMovement().add(push));
	}

	private static void inFluid(ItemEntity item, ItemStack stack, Fluid fluid, AtmosphereConfig.ItemPhysics cfg) {
		AtmosphereConfig.ItemPhysics.Motion m = motion(item, stack, fluid.is(FluidTags.LAVA), cfg);
		if (m == null) return;
		double surface = surface(item.level, item.blockPosition(), fluid.is(FluidTags.LAVA) ? LAVA : WATER);
		if (Double.isNaN(surface)) return;
		double max = cfg.maxPush.get();
		double rest = surface - m.depth.get();
		double drag = m.drag.get();
		double vy0 = VY_BEFORE.get()[0];
		// still sinking at or below the rest height (the speed carried in from the fall): the surface takes it twice
		if (vy0 < 0.0 && item.getY() <= rest + 1.0E-6) vy0 *= drag;
		double push = Mth.clamp((rest - item.getY()) * m.spring.get(), -max, max);
		Vec3 v = item.getDeltaMovement();
		item.setDeltaMovement(v.x, vy0 * drag + push, v.z);
	}

	/** The motion for this stack in water or lava, or null to keep ItemPhysic's. */
	private static AtmosphereConfig.ItemPhysics.Motion motion(ItemEntity item, ItemStack stack, boolean lava, AtmosphereConfig.ItemPhysics cfg) {
		if (lava) {
			if (!cfg.surfaceFloat.get()) return null;
			if (lavaSkims(item, stack)) return cfg.lava;
			return LootPiles.rule(item, stack, LootPiles.LAVA_RISES, ItemPhysicSplit::lavaRises) ? cfg.lavaRise : null;   // P8: heavy survivors dip, then rise
		}
		if (LootPiles.rule(item, stack, LootPiles.SINKS, ItemPhysicSplit::forcedSink)) return null;
		if (cfg.surfaceFloat.get() && skims(item, stack)) return cfg.skim;
		if (cfg.damping.get() && LootPiles.rule(item, stack, LootPiles.FLOATS, ItemSurfaceFloat::floats)) return cfg.floating;
		return null;
	}

	/** The same float test ItemPhysicServerMixin routes ItemPhysic's swimming list through. */
	private static boolean floats(ItemStack stack) {
		return ItemPhysicSplit.isFloat(stack) || ItemPhysic.CONFIG.general.swimmingItems.canPass(stack);
	}

	private static boolean skims(ItemEntity item, ItemStack stack) {
		return LootPiles.rule(item, stack, LootPiles.SKIMS, ItemPhysicSplit::skims);
	}

	private static boolean lavaSkims(ItemEntity item, ItemStack stack) {
		return LootPiles.rule(item, stack, LootPiles.LAVA_SKIMS, ItemPhysicSplit::lavaSkims);
	}

	private static void inAir(ItemEntity item, ItemStack stack, AtmosphereConfig.ItemPhysics cfg) {
		double vy = item.getDeltaMovement().y;
		if (vy >= 0.0) return;
		boolean water = cfg.surfaceFloat.get() && skims(item, stack);
		boolean lava = cfg.surfaceFloat.get() && lavaSkims(item, stack);
		boolean layers = cfg.skimOnLayers.get() && (skims(item, stack) || lavaSkims(item, stack));
		if (!water && !lava && !layers) return;
		Level level = item.level;
		double y = item.getY();
		int top = Mth.floor(y), bottom = Mth.floor(y + vy);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int cy = top; cy >= bottom; cy--) {
			pos.set(item.getBlockX(), cy, item.getBlockZ());
			if (water || lava) {
				FluidState fs = level.getFluidState(pos);
				Predicate<FluidState> kind = water && WATER.test(fs) ? WATER : lava && LAVA.test(fs) ? LAVA : null;
				if (kind != null) {
					// entry look-ahead: stop at the rest height instead of passing it this tick
					double surface = surface(level, pos, kind);
					if (Double.isNaN(surface)) return;
					double rest = surface - (kind == LAVA ? cfg.lava : cfg.skim).depth.get();
					if (y + vy < rest && y >= rest) land(item, rest - y, false);
					return;
				}
			}
			BlockState state = level.getBlockState(pos);
			if (state.isAir()) continue;
			if (layers && sinkable(state)) {
				VoxelShape shape = state.getShape(level, pos);
				if (shape.isEmpty()) continue;
				double layerTop = cy + shape.max(Direction.Axis.Y);
				if (y >= layerTop - 1.0E-3) {
					if (y + vy < layerTop) land(item, layerTop - y, true);
				} else if (y >= cy) {
					item.setPos(item.getX(), layerTop, item.getZ());   // sunk in (a layer grew around it): back on top
					land(item, 0.0, true);
				}
				return;
			}
			if (!state.getCollisionShape(level, pos, CollisionContext.of(item)).isEmpty()) return;   // solid: lands there
		}
	}

	/**
	 * Snow layers, the pass-through layer tier and the surface layers: blocks items sink into (R23); and the low
	 * collision blocks of {@code skimSurfaces}: soul sand, mud, honey block (R30).
	 */
	public static boolean sinkable(BlockState state) {
		return state.getBlock() instanceof SnowLayerBlock || PassThrough.tierOf(state) == PassTier.LAYERS
				|| SurfaceLayers.is(state) || skimSurface(state);
	}

	/** Parsed skimSurfaces, per config list instance. */
	private record Surfaces(Set<ResourceLocation> ids, List<TagKey<Block>> tags) {}

	private static final Map<List<?>, Surfaces> SURFACES = new IdentityHashMap<>();

	/** One of the skimSurfaces blocks (ids or #block tags). */
	private static boolean skimSurface(BlockState state) {
		List<? extends String> list = AtmosphereConfig.ITEM_PHYSICS.skimSurfaces.get();
		Surfaces parsed;
		synchronized (SURFACES) {
			parsed = SURFACES.get(list);
			if (parsed == null) {
				parsed = new Surfaces(new HashSet<>(), new ArrayList<>());
				for (String s : list) {
					String v = s.trim();
					ResourceLocation rl = ResourceLocation.tryParse(v.startsWith("#") ? v.substring(1) : v);
					if (rl == null) continue;
					if (v.startsWith("#")) parsed.tags().add(TagKey.create(Registry.BLOCK_REGISTRY, rl));
					else parsed.ids().add(rl);
				}
				SURFACES.clear();
				SURFACES.put(list, parsed);
			}
		}
		if (!parsed.ids().isEmpty() && parsed.ids().contains(ForgeRegistries.BLOCKS.getKey(state.getBlock()))) return true;
		for (TagKey<Block> t : parsed.tags()) if (state.is(t)) return true;
		return false;
	}

	private static void land(ItemEntity item, double vy, boolean ground) {
		Vec3 v = item.getDeltaMovement();
		double f = ground ? LAYER_FRICTION : 1.0;
		item.setDeltaMovement(v.x * f, vy, v.z * f);
	}

	/**
	 * Surface height of the fluid column holding {@code start} (the top fluid block's own height), or NaN when
	 * {@code start} holds none of it.
	 */
	public static double surface(Level level, BlockPos start, Predicate<FluidState> kind) {
		BlockPos.MutableBlockPos pos = start.mutable();
		FluidState fs = level.getFluidState(pos);
		if (!kind.test(fs)) return Double.NaN;
		for (int n = 0; n < MAX_DEPTH; n++) {
			pos.move(0, 1, 0);
			FluidState up = level.getFluidState(pos);
			if (!kind.test(up)) {
				pos.move(0, -1, 0);
				break;
			}
			fs = up;
		}
		return pos.getY() + fs.getHeight(level, pos);
	}
}
