// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.oxidizedtest;

import com.SaintAlfonzo.creativecommon.util.WorldgenFiles;
import com.SaintAlfonzo.creativedevtools.DevtoolsConfig;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * The Oxidized Test world type (generators-and-tests #66, feature_writeup/creative_oxidation.md): on the first start of a
 * world of preset {@code creativedevtools:oxidized_test} it lays out one line per Creative Oxidation target block
 * ({@code OxidationTargets.ORDERED_BLOCK_IDS}, read reflectively so the jar needs no Creative Oxidation at compile time).
 * Along each line (+X) come seven sets: plain, exposed, weathered, oxidized, then waxed exposed, weathered, oxidized;
 * each set holds every other property state of the block (facings, connections, waterlogged ...), 16 to a row, one
 * block of air between states. Placed without neighbor or shape updates, random ticks off, so nothing ages or
 * reconnects. Report with the box and count of every line and set: {@link #REPORT}.
 */
public final class OxidizedTestWorld {
	private static final Logger LOG = LogManager.getLogger("creativedevtools/oxidizedtest");
	static final String FEATURE = "oxidizedTest";
	static final String REPORT = "kubejs/exported/oxidized_test_report.json";
	private static final String MARKER = "creativedevtools_oxidized_test";
	private static final String TARGETS_CLASS = "com.SaintAlfonzo.creativeoxidation.OxidationTargets";
	private static final String STAGE_PROP = "creativeoxidation_stage";
	private static final String WAXED_PROP = "creativeoxidation_waxed";
	/** Preset layers (data/creativedevtools/worldgen/world_preset/oxidized_test.json): the signature this class looks for. */
	private static final Block[] PRESET_BLOCKS = {Blocks.BEDROCK, Blocks.STONE, Blocks.SMOOTH_STONE};
	private static final int[] PRESET_HEIGHTS = {1, 3, 1};

	/** {set name, stage value, waxed value}. */
	static final String[][] SETS = {
			{"plain", "unaffected", "false"},
			{"exposed", "exposed", "false"},
			{"weathered", "weathered", "false"},
			{"oxidized", "oxidized", "false"},
			{"waxed_exposed", "exposed", "true"},
			{"waxed_weathered", "weathered", "true"},
			{"waxed_oxidized", "oxidized", "true"},
	};
	static final int X0 = 4, Z0 = 4;
	static final int COLS = 16;          // states per row in a set
	static final int STEP = 2;           // one air block between states
	static final int SET_GAP = 4;        // air between sets along a line
	static final int LINE_GAP = 3;       // air between lines
	static final int SET_WIDTH = (COLS - 1) * STEP + 1;

	private static final int UPDATE = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;   // 18: no neighbor or shape updates

	private OxidizedTestWorld() {}

	private static final class Marker extends SavedData {
		boolean handled;

		static Marker load(CompoundTag tag) {
			Marker m = new Marker();
			m.handled = tag.getBoolean("handled");
			return m;
		}

		@Override
		public CompoundTag save(CompoundTag tag) {
			tag.putBoolean("handled", handled);
			return tag;
		}
	}

	@SubscribeEvent
	public static void onServerStarted(ServerStartedEvent event) {
		if (!DevtoolsConfig.feature(FEATURE)) return;
		MinecraftServer server = event.getServer();
		ServerLevel level = server.overworld();
		if (!isPreset(level)) return;
		Marker marker = level.getDataStorage().computeIfAbsent(Marker::load, Marker::new, MARKER);
		if (marker.handled) return;
		marker.handled = true;
		marker.setDirty();

		GameRules rules = level.getGameRules();
		rules.getRule(GameRules.RULE_RANDOMTICKING).set(0, server);   // nothing ages
		rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
		rules.getRule(GameRules.RULE_DOFIRETICK).set(false, server);
		rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
		rules.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
		level.setDayTime(6000);

		level.getChunk(0, 0);
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, 0, 0);
		level.setDefaultSpawnPos(new BlockPos(0, y, 0), 0f);
		long t0 = System.currentTimeMillis();
		String report;
		int[] totals;
		try {
			List<String> ids = targets();
			totals = new int[2];
			report = build(level, y, ids, totals);
		} catch (Exception e) {
			LOG.error("[oxidizedtest] could not build", e);
			return;
		}
		try {
			WorldgenFiles.writeText(REPORT, report);
		} catch (Exception e) {
			LOG.error("[oxidizedtest] could not write {}", REPORT, e);
		}
		String line = "Oxidized Test built: " + totals[0] + " lines, " + totals[1] + " blocks, "
				+ (System.currentTimeMillis() - t0) + " ms. Report: " + REPORT;
		LOG.info("[oxidizedtest] {}", line);
		server.getPlayerList().broadcastSystemMessage(Component.literal(line).withStyle(ChatFormatting.GOLD), false);
	}

	private static boolean isPreset(ServerLevel level) {
		if (!(level.getChunkSource().getGenerator() instanceof FlatLevelSource flat)) return false;
		List<FlatLayerInfo> layers = flat.settings().getLayersInfo();
		if (layers.size() != PRESET_HEIGHTS.length) return false;
		for (int i = 0; i < PRESET_BLOCKS.length; i++)
			if (layers.get(i).getHeight() != PRESET_HEIGHTS[i] || !layers.get(i).getBlockState().is(PRESET_BLOCKS[i])) return false;
		return true;
	}

	@SuppressWarnings("unchecked")
	private static List<String> targets() throws ReflectiveOperationException {
		return (List<String>) Class.forName(TARGETS_CLASS).getField("ORDERED_BLOCK_IDS").get(null);
	}

	/** States of {@code block} in one set, in state definition order. */
	static List<BlockState> statesOf(Block block, String stage, String waxed) {
		Property<?> sp = block.getStateDefinition().getProperty(STAGE_PROP);
		Property<?> wp = block.getStateDefinition().getProperty(WAXED_PROP);
		List<BlockState> out = new ArrayList<>();
		if (sp == null || wp == null) return out;
		for (BlockState s : block.getStateDefinition().getPossibleStates())
			if (name(s, sp).equals(stage) && name(s, wp).equals(waxed)) out.add(s);
		return out;
	}

	private static <T extends Comparable<T>> String name(BlockState s, Property<T> p) {
		return p.getName(s.getValue(p));
	}

	private static String build(ServerLevel level, int y, List<String> ids, int[] totals) {
		JsonObject root = new JsonObject();
		root.addProperty("y", y);
		root.addProperty("count_hint", "/cdevtest count x1 y z1 x2 y z2 ID per line or set; forceload the box first");
		JsonArray sets = new JsonArray();
		for (int s = 0; s < SETS.length; s++) {
			sets.add(SETS[s][0]);
			int sx = setX(s);
			sign(level, new BlockPos(sx, y, Z0 - 2), List.of(SETS[s][0].replace('_', ' ')));
		}
		root.add("sets", sets);
		JsonArray lines = new JsonArray();
		JsonArray skipped = new JsonArray();
		int z = Z0;
		for (String id : ids) {
			Block block = Registry.BLOCK.getOptional(new ResourceLocation(id)).orElse(null);
			if (block == null || block == Blocks.AIR) {
				skipped.add(id + ": not registered");
				continue;
			}
			List<List<BlockState>> perSet = new ArrayList<>();
			int rows = 1;
			for (String[] set : SETS) {
				List<BlockState> st = statesOf(block, set[1], set[2]);
				perSet.add(st);
				rows = Math.max(rows, (st.size() + COLS - 1) / COLS);
			}
			if (perSet.get(0).isEmpty()) {
				skipped.add(id + ": no Creative Oxidation properties");
				continue;
			}
			int depth = (rows - 1) * STEP + 1;
			JsonObject line = new JsonObject();
			line.addProperty("id", id);
			line.addProperty("x1", setX(0));
			line.addProperty("x2", setX(SETS.length - 1) + SET_WIDTH - 1);
			line.addProperty("z1", z);
			line.addProperty("z2", z + depth - 1);
			JsonObject counts = new JsonObject();
			int lineTotal = 0;
			for (int s = 0; s < SETS.length; s++) {
				List<BlockState> st = perSet.get(s);
				for (int k = 0; k < st.size(); k++) {
					BlockPos pos = new BlockPos(setX(s) + (k % COLS) * STEP, y, z + (k / COLS) * STEP);
					level.setBlock(pos, st.get(k), UPDATE);
				}
				counts.addProperty(SETS[s][0], st.size());
				lineTotal += st.size();
			}
			sign(level, new BlockPos(X0 - 2, y, z), label(id));
			line.add("per_set", counts);
			line.addProperty("total", lineTotal);
			lines.add(line);
			totals[0]++;
			totals[1] += lineTotal;
			z += depth + LINE_GAP;
		}
		root.addProperty("set_width", SET_WIDTH);
		root.addProperty("set_x", "x1 + set index * " + (SET_WIDTH + SET_GAP));
		root.add("lines", lines);
		root.add("skipped", skipped);
		return new GsonBuilder().setPrettyPrinting().create().toJson(root) + "\n";
	}

	static int setX(int s) {
		return X0 + s * (SET_WIDTH + SET_GAP);
	}

	private static List<String> label(String id) {
		int c = id.indexOf(':');
		List<String> out = new ArrayList<>();
		out.add(id.substring(0, c));
		String path = id.substring(c + 1);
		while (path.length() > 15 && out.size() < 3) {
			int cut = path.lastIndexOf('_', 15);
			if (cut <= 0) cut = 15;
			out.add(path.substring(0, cut));
			path = path.substring(cut).replaceFirst("^_", "");
		}
		out.add(path);
		return out;
	}

	private static void sign(ServerLevel level, BlockPos pos, List<String> lines) {
		level.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
		BlockState state = Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, 8);
		level.setBlock(pos, state, Block.UPDATE_ALL);
		if (level.getBlockEntity(pos) instanceof SignBlockEntity be) {
			for (int i = 0; i < 4 && i < lines.size(); i++) be.setMessage(i, Component.literal(lines.get(i)));
			be.setChanged();
			level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
		}
	}
}
