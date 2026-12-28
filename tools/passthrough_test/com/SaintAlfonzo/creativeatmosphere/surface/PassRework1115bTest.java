package com.SaintAlfonzo.creativeatmosphere.surface;

import static com.SaintAlfonzo.creativeatmosphere.surface.PassThroughTest.check;
import static com.SaintAlfonzo.creativeatmosphere.surface.PassThroughTest.near;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.surface.PassThroughTest.World;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlParser;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Pass-through rework (feature_writeup/plan_post_scratch_1115b.md): A fall distance in lone, stacked and dense webs;
 * B the stall break; C the 4 / 6 neighbor model, the baked chunk counts and what invalidates them, the growth rule
 * against neighbors, the config migration and the sync format; D the layer height rule. Called from
 * {@link PassThroughTest#main}.
 */
final class PassRework1115bTest {

	private PassRework1115bTest() {}

	static void run() {
		fallA();
		stallB();
		countDataC();
		invalidationC();
		growthC();
		syncC();
		layersD();
		motionG713();
	}

	static final BlockState WEB = Blocks.COBWEB.defaultBlockState();

	/** The fall-distance factor over the ticks of a fall through the cells {@code ys} (one new layer per tick). */
	static double fallThrough(World w, int... ys) {
		PassState st = new PassState();
		double f = 1.0;
		for (int i = 0; i < ys.length; i++) {
			st.result.reset();
			for (int j = Math.max(0, i - 1); j <= i; j++) {
				BlockPos p = new BlockPos(0, ys[j], 0);
				st.result.add(p.asLong(), PassThrough.cellAt(w, p, WEB, PassValues.defaults()), true, true);
			}
			f *= PassThrough.newCellsFallFactor(st, st.result);
			st.rememberCells();
		}
		return f;
	}

	static void fallA() {
		PassThrough.seedTier(Blocks.COBWEB, PassTier.COBWEB);
		World lone = new World().put(0, 10, 0, WEB);
		check("A: lone web scales the fall distance x0.85, no reset", near(fallThrough(lone, 10), 0.85)
				&& !PassThrough.cellAt(lone, new BlockPos(0, 10, 0), WEB, PassValues.defaults()).resetFall());
		World stack = new World().put(0, 10, 0, WEB).put(0, 9, 0, WEB).put(0, 8, 0, WEB);
		check("A: 3 stacked webs compound to x0.614 (1 or 2 face neighbors each: not dense)",
				near(fallThrough(stack, 10, 9, 8), 0.614125)
						&& !PassThrough.cellAt(stack, new BlockPos(0, 9, 0), WEB, PassValues.defaults()).resetFall());
		check("A: stacked webs left out of vanilla's fast-fall reset", !PassFixesTest.fixedHit(stack, 11.2, 7.5));
		World dense = new World().put(0, 10, 0, WEB).put(1, 10, 0, WEB).put(-1, 10, 0, WEB).put(0, 9, 0, WEB);
		PassRule.Cell d = PassThrough.cellAt(dense, new BlockPos(0, 10, 0), WEB, PassValues.defaults());
		check("A: a web with 3 of 6 face neighbors is dense and resets (denseResetsFall)", d.dense() && d.resetFall()
				&& d.neighbours() == 3 && PassFixesTest.fixedHit(dense, 11.2, 9.9));
		World two = new World().put(0, 10, 0, WEB).put(1, 10, 0, WEB).put(-1, 10, 0, WEB);
		PassRule.Cell t = PassThrough.cellAt(two, new BlockPos(0, 10, 0), WEB, PassValues.defaults());
		check("A: 2 of 6 is not dense: scales, no reset", !t.dense() && !t.resetFall() && near(t.fall(), 0.85)
				&& !PassFixesTest.fixedHit(two, 11.2, 9.9));
		// #8: a drop that enters a ground-level web and lands in the same move (PassThrough.beforeLanding): no state
		// yet, every cell is new; the cells counted there are remembered, so the same move's TAIL hook adds nothing
		PassResult landing = new PassResult();
		BlockPos g = new BlockPos(0, 10, 0);
		landing.add(g.asLong(), PassThrough.cellAt(lone, g, WEB, PassValues.defaults()), true, true);
		double before = PassThrough.newCellsFallFactor(null, landing);
		PassState st = new PassState();
		st.rememberCells(landing);
		check("#8: landing in a lone web without a state: x0.85; the TAIL hook then x1.0",
				near(before, 0.85) && near(PassThrough.newCellsFallFactor(st, landing), 1.0));
	}

	static void stallB() {
		PassState st = new PassState();
		double v = 1.44;
		int tick = 0;
		boolean broke = false;
		while (tick < 20 && !broke) {
			tick++;
			v *= 0.35;
			broke = PassProjectiles.stallBreaks(st, 3, v * v);
		}
		check("B: SQ-PTH-11 snowball (x0.35 a tick) stalls on web tick 4, breaks on tick 6 at breakStallTicks 3 (" + tick + ")",
				broke && tick == 6);
		st = new PassState();
		boolean any = false;
		for (int i = 0; i < 50; i++) any |= PassProjectiles.stallBreaks(st, 0, 0.0);
		check("B: breakStallTicks 0 = off", !any);
		st = new PassState();
		PassProjectiles.stallBreaks(st, 3, 0.01 * 0.01);
		PassProjectiles.stallBreaks(st, 3, 0.01 * 0.01);
		boolean moved = PassProjectiles.stallBreaks(st, 3, 0.2 * 0.2);
		boolean after = PassProjectiles.stallBreaks(st, 3, 0.01 * 0.01);
		check("B: moving again starts the count over", !moved && !after && st.stallTicks == 1);
		st = new PassState();
		int hover = 0;
		while (!PassProjectiles.stallBreaks(st, 3, 0.016 * 0.016)) hover++;
		check("B: a pearl hovering at 0.016 b/t breaks on its 3rd stalled tick", hover == 2);
		check("B: default breakStallTicks 3", PassValues.defaults().breakStallTicks == 3);
	}

	static void countDataC() {
		PassCountData d = new PassCountData();
		int k = PassCountData.key(17, 70, -3, -64);
		check("C2 key: chunk-local x 1, z 13, y 70", PassCountData.keyX(k) == 1 && PassCountData.keyZ(k) == 13
				&& PassCountData.keyY(k, -64) == 70);
		check("C2 data: empty -> -1", d.get(k, true) == -1);
		d.put(k, true, 6);
		check("C2 data: baked count read back, no recount", d.get(k, true) == 6);
		check("C2 data: other shape misses (SIDES vs FACES)", d.get(k, false) == -1);
		d.remove(k);
		check("C2 data: dropped on remove", d.get(k, true) == -1);
		int west = PassCountData.key(0, 64, 5, -64), east = PassCountData.key(15, 64, 5, -64), mid = PassCountData.key(7, 64, 7, -64);
		d.put(west, false, 2);
		d.put(east, false, 3);
		d.put(mid, false, 4);
		d.dropEdge(0);
		check("C2 data: west edge dropped, east and middle kept", d.get(west, false) == -1 && d.get(east, false) == 3
				&& d.get(mid, false) == 4);
		d.dropEdges();
		check("C2 data: all edges dropped, middle kept", d.get(east, false) == -1 && d.get(mid, false) == 4);
		int[] saved = d.save(x -> true);
		PassCountData back = new PassCountData();
		back.load(PassCountData.tagVersion(), saved);
		check("C2 data: save / load round trip", back.get(mid, false) == 4 && back.size() == 1);
		back.load(PassCountData.tagVersion() + 1, saved);
		check("C2 data: other tag version -> dropped on load", back.get(mid, false) == -1);
		check("C2 data: save leaves out a block that is gone", d.save(x -> false).length == 0);
		d.put(mid, false, 4);
		PassCountData.forgetAll();
		check("C2 data: forgetAll (tag reload) -> recount", d.get(mid, false) == -1);
		int ver = PassCountData.tagVersion();
		d.put(mid, false, 4);
		PassCountData.setTagVersion(ver + 7);
		check("C2 data: tag hash change -> recount", d.get(mid, false) == -1);
		PassCountData.setTagVersion(ver);
		// sparse: a field-sized chunk (16 x 16 crops) is 256 ints
		PassCountData field = new PassCountData();
		for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) field.put(PassCountData.key(x, 64, z, -64), false, 4);
		check("C2 data: a full field chunk saves 256 entries", field.save(x -> true).length == 256);
	}

	static void invalidationC() {
		PassThrough.seedTier(Blocks.WHEAT, PassTier.DENSE_CROP);
		PassThrough.seedTier(Blocks.CARROTS, PassTier.DENSE_CROP);
		PassThrough.seedTier(Blocks.POTATOES, null);
		PassThrough.seedTier(Blocks.AIR, null);
		PassThrough.seedTier(Blocks.STONE, null);
		PassThrough.seedTier(Blocks.DIRT, null);
		BlockState grown = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
		BlockState young = Blocks.WHEAT.defaultBlockState();
		check("C2: harvest (wheat 7 -> 0) keeps the counts", !PassCounts.changesCounts(grown, young));
		check("C2: growth (wheat 0 -> 7) keeps the counts", !PassCounts.changesCounts(young, grown));
		check("C2: break (wheat -> air) drops them", PassCounts.changesCounts(grown, Blocks.AIR.defaultBlockState()));
		check("C2: plant (air -> wheat) drops them", PassCounts.changesCounts(Blocks.AIR.defaultBlockState(), young));
		check("C2: same tier swap (wheat -> carrots, both dense_crop) keeps them",
				!PassCounts.changesCounts(young, Blocks.CARROTS.defaultBlockState()));
		check("C2: tier change (wheat -> untiered potatoes) drops them",
				PassCounts.changesCounts(young, Blocks.POTATOES.defaultBlockState()));
		check("C2: untiered change (stone -> dirt) keeps them",
				!PassCounts.changesCounts(Blocks.STONE.defaultBlockState(), Blocks.DIRT.defaultBlockState()));
		check("C2: nothing changed (null old) keeps them", !PassCounts.changesCounts(null, young));
		World w = new World().put(0, 0, 0, grown).put(1, 0, 0, grown).put(-1, 0, 0, grown).put(0, 0, 1, grown);
		check("C2: a plain BlockGetter counts directly (= neighbors)",
				PassCounts.count(w, BlockPos.ZERO, PassTier.DENSE_CROP, PassTier.Neighbours.SIDES) == 3);
	}

	static void growthC() {
		PassThrough.seedTier(Blocks.WHEAT, PassTier.DENSE_CROP);
		BlockState grown = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
		BlockState young = Blocks.WHEAT.defaultBlockState();
		World w = new World().put(0, 0, 0, grown).put(1, 0, 0, young).put(-1, 0, 0, young).put(0, 0, 1, young);
		PassRule.Cell g = PassThrough.cellAt(w, BlockPos.ZERO, grown, PassValues.defaults());
		check("C2 growth: a grown crop with 3 freshly planted neighbors is dense (0.50)",
				g != null && g.dense() && near(g.walk(), 0.50) && g.neighbours() == 3);
		double[] walk = new double[8];
		for (int age = 0; age < 8; age++) {
			PassRule.Cell c = PassThrough.cellAt(w, new BlockPos(1, 0, 0), Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, age), PassValues.defaults());
			walk[age] = c == null ? 1.0 : c.walk();
		}
		// full wheat alone walks at 0.75; a seedling shows 1/8 of the plant (its outline is 2 of 16 high)
		check("C2 growth: a seedling slows by an eighth of the tier's slowdown, whatever stands beside it",
				near(walk[0], 1.0 - (1.0 - walk[7]) / 8));
		PassRule.Cell seedling = PassThrough.cellAt(w, new BlockPos(1, 0, 0), young, PassValues.defaults());
		check("C2 growth: a young crop counts no neighbors, is not dense and falls normally",
				seedling != null && seedling.neighbours() == PassRule.NOT_COUNTED && !seedling.dense() && near(seedling.fall(), 1.0));
		boolean falling = true;
		for (int age = 1; age < 8; age++) falling &= walk[age] <= walk[age - 1];
		check("C2 growth: each stage of wheat slows at least as much as the one before", falling);
		PassThrough.youngCrops = false;
		check("C2 growth: bench switch off, the seedling has no walk value",
				PassThrough.cellAt(w, new BlockPos(1, 0, 0), young, PassValues.defaults()) == null);
		PassThrough.youngCrops = true;
		World two = new World().put(0, 0, 0, grown).put(1, 0, 0, grown).put(-1, 0, 0, grown);
		PassRule.Cell t = PassThrough.cellAt(two, BlockPos.ZERO, grown, PassValues.defaults());
		check("C1: dense crop with 2 of 4 side neighbours: 0.75; diagonals never count",
				t != null && !t.dense() && near(t.walk(), 0.75));
	}

	static final String OLD = """
            [surface]
            \t[surface.passthrough]
            \t\tenabled = true
            \t\t#Crops grown in thick fields.
            \t\t[surface.passthrough.dense_crop]
            \t\t\twalk = 0.75
            \t\t\t#Density count: NONE, RING (8 around, same layer) or CUBE (26 around, 3x3x3).
            \t\t\t#Allowed Values: NONE, RING, CUBE
            \t\t\tneighbours = "RING"
            \t\t\tdenseFrom = 6
            \t\t\tminLayers = 1

            \t\t#Cobwebs.
            \t\t[surface.passthrough.cobweb]
            \t\t\tneighbours = "CUBE"
            \t\t\tdenseFrom = %s

            \t\t#Immersive Weathering leaf piles, Twigs bamboo leaves.
            \t\t[surface.passthrough.leaf_pile]
            \t\t\twalk = %s
            \t\t\tminLayers = %s
            \t\t\tdepthStriderPasses = %s

            \t\t#Short grass.
            \t\t[surface.passthrough.grass]
            \t\t\twalk = 1.0
            """;

	static Object at(String text, String... path) {
		return new TomlParser().parse(text).get(List.of(path));
	}

	static void syncC() {
		Map<PassTier, PassTier.Values> m = new EnumMap<>(PassTier.class);
		for (PassTier t : PassTier.values()) m.put(t, t.defaults());
		m.put(PassTier.LAYERS, PassTier.LAYERS.defaults().layers(0.3, 0.7));
		LayerMotion motion = new LayerMotion(5, 0.6, 0.1, 4, 0.85, 0.3);
		PassValues v = new PassValues(true, 12000, 128, 5, false, true, 6, motion, m);
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		v.write(buf);
		PassValues back = PassValues.read(buf);
		check("G7.13 sync: format 5 round trip (breakStallTicks, snow switches, snowFullEnterLayers, snow / leaf max slow, layer motion)",
				PassValues.FORMAT == 5 && back.equals(v) && back.snowFullEnterLayers == 6 && back.motion.equals(motion) && back.breakStallTicks == 5 && !back.snowWalkThrough
						&& back.snowFullBecomesBlock && near(back.tier(PassTier.LAYERS).snowMaxSlow(), 0.3)
						&& near(back.tier(PassTier.LAYERS).leafMaxSlow(), 0.7) && buf.readableBytes() == 0);
		FriendlyByteBuf old = new FriendlyByteBuf(Unpooled.buffer());
		old.writeVarInt(1);
		old.writeBoolean(true);
		old.writeVarInt(12000);
		PassValues mis = PassValues.read(old);
		check("C1 sync: another format -> system off on the client, buffer consumed", !mis.enabled && old.readableBytes() == 0);
	}

	/** Jump, fall and thorn numbers inside layers (plan_post_scratch_1115.md G7.13, G7.14; LayerMotion). */
	static void motionG713() {
		LayerMotion d = LayerMotion.DEFAULTS;
		check("G7.13 snow jump: none below snowJumpLayers 6, 0.67 at 6 and 7",
				d.jumpFactor(false, 5) == 1.0 && near(d.jumpFactor(false, 6), 0.67) && near(d.jumpFactor(false, 7), 0.67));
		check("G7.13 leaf jump: none below leafJumpLayers 5, 0.9 at 5 to 8",
				d.jumpFactor(true, 4) == 1.0 && near(d.jumpFactor(true, 5), 0.9) && near(d.jumpFactor(true, 8), 0.9));
		check("G7.13 jump heights: snow 0.67 hops about 0.63 (powder snow), leaf 0.9 still clears a 1-block step",
				Math.abs(jumpHeight(0.42 * 0.67) - 0.63) < 0.03 && jumpHeight(0.42 * 0.9) > 1.0 && jumpHeight(0.42 * 0.9) < 1.1);
		check("G7.13 fall caps: snow 0.12 (powder snow 0.1176), leaf 0.24, 0 = no cap",
				near(d.fallCap(false), 0.12) && Math.abs(LayerMotion.POWDER_SNOW_FALL - 0.1176) < 1e-4 && near(d.fallCap(true), 0.24)
						&& new LayerMotion(6, 0.67, 0.0, 5, 0.9, 0.0).fallCap(true) == LayerMotion.NO_CAP);
		check("G7.13 capFall: faster falls clamp, slower falls and rising unchanged",
				near(LayerMotion.capFall(-0.5, 0.12), -0.12) && near(LayerMotion.capFall(-0.05, 0.12), -0.05)
						&& near(LayerMotion.capFall(0.42, 0.12), 0.42));
		check("G7.13 thorn chance: base x (4 - armor) / 4, full armor none",
				near(LayerMotion.thornChance(0.25, 0), 0.25) && near(LayerMotion.thornChance(0.25, 2), 0.125)
						&& LayerMotion.thornChance(0.25, 4) == 0.0 && LayerMotion.thornChance(0.25, 7) == 0.0);
		double walk8 = 0.6;
		check("G7.14 thorn speed: walking in a full pile (0.6 x walk) pricks at thornMinSpeed 1.0; half speed does not",
				LayerMotion.thornSpeed(LayerMotion.WALK_SPEED * walk8, walk8, 1.0)
						&& !LayerMotion.thornSpeed(LayerMotion.WALK_SPEED * walk8 * 0.5, walk8, 1.0));
		double walk6 = PassRule.layerWalk(6, 8, true, 0.6), w = LayerMotion.WALK_SPEED, run = w * LayerMotion.SPRINT_RATIO;
		check("G11 thorn need: full pile walking (1.0), partial pile sprinting (1.3)",
				LayerMotion.thornNeed(8, 8, 1.0, 1.3) == 1.0 && LayerMotion.thornNeed(7, 8, 1.0, 1.3) == 1.3
						&& LayerMotion.thornNeed(6, 8, 1.0, 1.3) == 1.3);
		check("G11 thorn prick, full pile: walking pricks, sneaking does not",
				LayerMotion.thornPrick(w * walk8, walk8, 8, 8, 1.0, 1.3, false)
						&& !LayerMotion.thornPrick(w * 0.3 * walk8, walk8, 8, 8, 1.0, 1.3, false));
		check("G11 thorn prick, pile of 6: walking does not, sprinting does (by speed or by the sprint flag)",
				!LayerMotion.thornPrick(w * walk6, walk6, 6, 8, 1.0, 1.3, false)
						&& LayerMotion.thornPrick(run * walk6, walk6, 6, 8, 1.0, 1.3, false)
						&& LayerMotion.thornPrick(w * walk6, walk6, 6, 8, 1.0, 1.3, true)
						&& !LayerMotion.thornPrick(w * 0.5 * walk6, walk6, 6, 8, 1.0, 1.3, true));
		check("thorn prick for Steady (full speed, pile factor 1), pile of 6: walking does not, sprinting does",
				!LayerMotion.thornPrick(w, 1.0, 6, 8, 1.0, 1.3, false) && LayerMotion.thornPrick(run, 1.0, 6, 8, 1.0, 1.3, true));
		check("G11 light by box at 0.3: rabbit, fox, chicken, baby cow light; wolf, pig, player-sized heavy; 0 = none",
				SnowLayers.lightByBox(0.4, 0.5, 0.3) && SnowLayers.lightByBox(0.6, 0.7, 0.3)
						&& SnowLayers.lightByBox(0.4, 0.7, 0.3) && SnowLayers.lightByBox(0.45, 0.7, 0.3)
						&& !SnowLayers.lightByBox(0.6, 0.85, 0.3) && !SnowLayers.lightByBox(0.9, 0.9, 0.3)
						&& !SnowLayers.lightByBox(0.6, 1.8, 0.3) && !SnowLayers.lightByBox(0.4, 0.5, 0.0));
		check("G11 sunk: feet below the layer top by more than 0.05; on top (or above) is not sunk",
				SnowLayers.below(64.0, 64, 7) && SnowLayers.below(64.5, 64, 7) && !SnowLayers.below(64.875, 64, 7)
						&& !SnowLayers.below(64.84, 64, 7) && SnowLayers.below(64.0, 64, 1) && !SnowLayers.below(64.125, 64, 1));
		PassResult r = new PassResult();
		r.addLayer(1L, false, 7, d);
		r.addLayer(2L, true, 6, d);
		r.addLayer(3L, true, 3, d);
		check("G7.13 result: lowest jump and cap win, deepest leaf pile recorded",
				near(r.jump, 0.67) && near(r.fallCap, 0.12) && r.leafLayers == 6 && r.leafCell == 2L);
		r.reset();
		check("G7.13 result reset: no jump, no cap, no leaf pile",
				r.jump == 1.0 && r.fallCap == LayerMotion.NO_CAP && r.leafLayers == 0);
	}

	static double jumpHeight(double v) {
		double y = 0, m = 0;
		for (int i = 0; i < 40; i++) {
			y += v;
			m = Math.max(m, y);
			v = (v - 0.08) * 0.98;
		}
		return m;
	}

	static void layersD() {
		// G7.4: snow (closed) H = max - 1, snowMaxSlow 0.4 at 7 of 8
		double[] snow = {1.0, 0.9, 0.8, 0.7, 0.6, 0.5, 0.4};
		boolean ok = true;
		for (int l = 1; l <= 7; l++) ok &= near(PassRule.layerWalk(l, 8, false, 0.4), snow[l - 1]);
		check("G7.4: snow 1 to 7 of 8: 1.0, 0.9, 0.8, 0.7, 0.6, 0.5, 0.4", ok);
		check("G7.4: snow 8 of 8 acts whole with snowFullEnterLayers 0", Double.isNaN(PassRule.layerWalk(8, 8, false, 0.4))
				&& PassRule.highestWalkThrough(8, false) == 7);
		// plan_passthrough.md 2.1a: full snow walks through, equal steps 1.0 at 1 to 0.4 at 8
		boolean full = PassRule.highestWalkThrough(8, false, true) == 8;
		for (int l = 2; l <= 8; l++) full &= near(PassRule.layerWalk(l, 8, false, 0.4, true), 1.0 - 0.6 * (l - 1) / 7.0);
		check("2.1a: snow with snowFullEnterLayers on: H 8, 7 layers 0.486, 8 layers 0.40", full
				&& near(PassRule.layerWalk(8, 8, false, 0.4, true), 0.4) && near(PassRule.layerWalk(1, 8, false, 0.4, true), 1.0)
				&& near(PassRule.layerWalk(7, 8, false, 0.4, true), 1.0 - 0.6 * 6 / 7.0));
		check("2.1a: leaf layers unchanged by fullWalks", near(PassRule.layerWalk(8, 8, true, 0.6, true), 0.6)
				&& near(PassRule.layerWalk(2, 4, true, 0.6, true), 1.0 - 0.4 / 3.0));
		// deep in snow beside a full layer: at least snowFullEnterLayers layers and feet below their top
		check("2.1a: deepEnough: 4 layers, feet on the ground -> deep", SnowLayers.deepEnough(64.0, 64, 4, 4));
		check("2.1a: deepEnough: 3 layers -> not deep", !SnowLayers.deepEnough(64.0, 64, 3, 4));
		check("2.1a: deepEnough: 5 layers, feet on top (64.625) -> not deep", !SnowLayers.deepEnough(64.625, 64, 5, 4));
		check("2.1a: deepEnough: 6 layers, feet at 64.5 (inside) -> deep", SnowLayers.deepEnough(64.5, 64, 6, 4));
		check("2.1a: deepEnough: 0 = off", !SnowLayers.deepEnough(64.0, 64, 8, 0));
		check("2.1a: default snowFullEnterLayers 4, defaults() and the config default agree",
				PassValues.DEFAULT_FULL_ENTER == 4 && PassValues.defaults().snowFullEnterLayers == 4
						&& PassValues.mismatch().snowFullEnterLayers == 0);
		// leaf layers (open) H = max, leafMaxSlow 0.6 at full
		check("G7.4: leaf pile 8 of 8 walk-through at 0.6, 2 of 8 at 1 - 0.4 / 7",
				near(PassRule.layerWalk(8, 8, true, 0.6), 0.6) && near(PassRule.layerWalk(2, 8, true, 0.6), 1.0 - 0.4 / 7.0)
						&& PassRule.highestWalkThrough(8, true) == 8);
		check("G7.4: bamboo leaves (max 4, open): 2 -> 0.867, 3 -> 0.733, 4 -> 0.6",
				near(PassRule.layerWalk(2, 4, true, 0.6), 1.0 - 0.4 / 3.0)
						&& near(PassRule.layerWalk(3, 4, true, 0.6), 1.0 - 0.8 / 3.0)
						&& near(PassRule.layerWalk(4, 4, true, 0.6), 0.6));
		check("G7.4: one layer never slows; H under 2 never slows", near(PassRule.layerWalk(1, 8, true, 0.6), 1.0)
				&& Double.isNaN(PassRule.layerWalk(1, 2, false, 0.4)) && Double.isNaN(PassRule.layerWalk(2, 2, false, 0.4)));
		check("G7.4: snowMaxSlow 0.3 at 7", near(PassRule.layerWalk(7, 8, false, 0.3), 0.3));

		// through the block: snow layers in the layer tier (no tags headless: snow is not a leaf layer)
		PassThrough.seedTier(Blocks.SNOW, PassTier.LAYERS);
		World w = new World();
		PassValues d = PassValues.defaults();
		// snow piles (plan_cold_sweat.md 6.1, blockrunner #26): walk by the pile's depth, half the layers capped at 16
		BlockState s5 = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 5);
		w.put(0, 0, 0, s5);
		PassRule.Cell five = PassThrough.cellAt(w, BlockPos.ZERO, s5, d);
		check("6.1: 5-layer pile -> depth 2, walk 0.906, fall 1.0, no density", five != null
				&& near(five.walk(), 1.0 - 0.75 * 2 / 16.0) && near(five.fall(), 1.0) && !five.dense());
		BlockState s7x = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 7);
		BlockState s8x = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 8);
		BlockState s1x = Blocks.SNOW.defaultBlockState();
		World w7 = new World().put(0, 0, 0, s7x), w16 = new World().put(0, 0, 0, s8x).put(0, 1, 0, s8x);
		World w1 = new World().put(0, 0, 0, s1x);
		PassRule.Cell seven = PassThrough.cellAt(w7, BlockPos.ZERO, s7x, d);
		PassRule.Cell sixteen = PassThrough.cellAt(w16, new BlockPos(0, 1, 0), s8x, d);
		PassRule.Cell one = PassThrough.cellAt(w1, BlockPos.ZERO, s1x, d);
		check("6.1: 7 layers 0.86 (depth 3), 16 layers 0.625 (depth 8), 1 layer 1.00 with a rule (SN-3)",
				seven != null && near(seven.walk(), 1.0 - 0.75 * 3 / 16.0) && sixteen != null
						&& near(sixteen.walk(), 1.0 - 0.75 * 8 / 16.0) && one != null && near(one.walk(), 1.0));
		check("G7.4: layers(state) = {5, 8}", java.util.Arrays.equals(PassThrough.layers(s5), new int[]{5, 8}));
		List<String> t = PassThroughFormat.lines(five, PassTier.LAYERS.defaults(), 1.0, true, 5, PassThroughFormat.PILE)
				.stream().map(l -> PassThroughFormat.english(l, false, null, null)).toList();
		check("SN-H15: WTHIT line 'Walk Through: 0.91x (5 layers)' " + t, t.equals(List.of("Walk Through: 0.91× (5 layers)")));
		List<String> t1 = PassThroughFormat.lines(one, PassTier.LAYERS.defaults(), 1.0, true, 1, PassThroughFormat.PILE)
				.stream().map(l -> PassThroughFormat.english(l, false, null, null)).toList();
		check("blockrunner #24: one layer shows 'Walk Through: 1.00x (1 layers)' even with hideNormal " + t1,
				t1.equals(List.of("Walk Through: 1.00× (1 layers)")));

		// snow walk-through and the full layer -> snow block (SnowLayers)
		Map<PassTier, PassTier.Values> m = new EnumMap<>(PassTier.class);
		for (PassTier tt : PassTier.values()) m.put(tt, tt.defaults());
		PassValues off = new PassValues(true, 12000, 128, 3, false, false, m);
		BlockState s7 = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 7);
		BlockState s8 = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 8);
		PassValues r5 = new PassValues(true, 12000, 128, 3, true, false, 0, LayerMotion.DEFAULTS, m);
		check("6.1: snow 1 to 8 walk-through, full layers included at any snowFullEnterLayers; switch off or system off: none",
				SnowLayers.walkThrough(s7, d) && SnowLayers.walkThrough(Blocks.SNOW.defaultBlockState(), d)
						&& SnowLayers.walkThrough(s8, d) && SnowLayers.walkThrough(s7, r5) && SnowLayers.walkThrough(s8, r5)
						&& !SnowLayers.walkThrough(s7, off)
						&& !SnowLayers.walkThrough(s7, PassValues.mismatch()));
		PassThrough.seedTier(Blocks.SNOW, null);
		check("G7.4: a snow layer outside the layer tier keeps vanilla collision", !SnowLayers.walkThrough(s7, d));
		PassThrough.seedTier(Blocks.SNOW, PassTier.LAYERS);
		PassValues toBlock = new PassValues(true, 12000, 128, 3, true, true, m);
		check("G7.4: snow 8 -> snow block only with snowFullBecomesBlock on (default off, SN-1); 7 stays; snow block unchanged",
				SnowLayers.fullToBlock(s8, toBlock).is(Blocks.SNOW_BLOCK) && SnowLayers.fullToBlock(s7, toBlock) == s7
						&& SnowLayers.fullToBlock(s8, d) == s8 && SnowLayers.fullToBlock(s8, off) == s8
						&& SnowLayers.fullToBlock(Blocks.SNOW_BLOCK.defaultBlockState(), d).is(Blocks.SNOW_BLOCK));
		// r1129cmr2 SQ-PS15B-13: a full snow layer holds the rest of a merge (it stays a layer under R5)
		check("R5: falling layers: 8 snow layers support (not free); 7 layers, air free; snow block support",
				!FallingLayers.free(s8) && FallingLayers.free(s7) && FallingLayers.free(Blocks.AIR.defaultBlockState())
						&& !FallingLayers.free(Blocks.SNOW_BLOCK.defaultBlockState()) && FallingLayers.fullSnow(s8)
						&& !FallingLayers.fullSnow(s7));
	}
}
