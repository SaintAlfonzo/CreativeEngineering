package com.SaintAlfonzo.creativeworldgen.worldgen;

import com.SaintAlfonzo.creativeworldgen.CWGConfig;

import com.SaintAlfonzo.creativecommon.util.WorldgenFiles;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

/**
 * Per-template, per-position block swaps, applied to a structure template once when it is loaded, so every later
 * placement (any rotation, any structure that uses the template) has the new block. Used for the lone "meat" blocks
 * (red glazed terracotta in butcher stalls) that become Architect's Palette fish blocks standing upright.
 *
 * Config: kubejs/generation_scripts/worldgen/meat_block_swaps.json (tools/meat_block_scan.py) and
 * nether_block_swaps.json (tools/gen_nether_swaps.py from nether_swap_rules.json) and misc_block_swaps.json (hand-written,
 * e.g. the village waystone's glowstone), all in the same format:
 * {"templates": {"template id": [{"pos": [x, y, z], "from": "block id", "to": {"Name": ..., "Properties": {...}}}]}}.
 * A swap applies only where the template still has "from" at "pos" (a mod update that moved things is skipped and
 * logged). A second table swaps every block of a kind in the templates of a pattern (structure-contents #3: duplicate
 * Philips Ruins blocks), after the positions: {"byBlock": {"namespace:path with *": {"from block": "to block"}}}; the
 * properties both blocks have (axis, facing, half, waterlogged) are carried over. Read at every world load; templates load lazily, so a template loaded before (none: they are per server)
 * would keep its blocks. Switch: CWGConfig [worldgen.systems] templateBlockSwaps.
 *
 * Mixin: StructureTemplateManagerSwapMixin (StructureTemplateManager#get RETURN).
 */
public final class TemplateBlockSwaps {

	private static final Logger LOG = LogManager.getLogger("creativeworldgen/template-swaps");
	/** Read in order; a later file's entry for the same template position replaces an earlier one's. */
	static final List<String> CONFIGS = List.of(BiomeLayoutTuner.WORLDGEN_DIR + "meat_block_swaps.json",
			BiomeLayoutTuner.WORLDGEN_DIR + "nether_block_swaps.json", BiomeLayoutTuner.WORLDGEN_DIR + "misc_block_swaps.json");

	static final Field PALETTES = ObfuscationReflectionHelper.findField(StructureTemplate.class, "f_74482_");
	static final Field PALETTE_BLOCKS = ObfuscationReflectionHelper.findField(StructureTemplate.Palette.class, "f_74645_");
	static final Field PALETTE_CACHE = ObfuscationReflectionHelper.findField(StructureTemplate.Palette.class, "f_74646_");

	record Swap(BlockPos pos, Block from, BlockState to) {}

	/** One "byBlock" entry: the templates it covers and block to block. */
	record BlockTable(Pattern templates, Map<Block, Block> blocks) {}

	private static volatile Map<ResourceLocation, List<Swap>> swaps = Map.of();
	private static volatile List<BlockTable> byBlock = List.of();
	private static final Set<StructureTemplate> DONE = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

	private TemplateBlockSwaps() {}

	@SubscribeEvent
	public static void onServerAboutToStart(ServerAboutToStartEvent event) {
		load();
	}

	static void load() {
		Map<ResourceLocation, Map<BlockPos, Swap>> byPos = new HashMap<>();
		List<BlockTable> tables = new ArrayList<>();
		String reading = null;
		try {
			for (String config : CONFIGS) {
			reading = config;
			String text = WorldgenFiles.readText(config);
			if (text != null) {
				JsonObject doc = PoolTuner.parseLenient(text);
				JsonObject templates = doc.has("templates") && doc.get("templates").isJsonObject() ? doc.getAsJsonObject("templates") : new JsonObject();
				for (Map.Entry<String, JsonElement> e : templates.entrySet()) {
					ResourceLocation id = ResourceLocation.tryParse(e.getKey());
					if (id == null) continue;
					List<Swap> list = new ArrayList<>();
					for (JsonElement el : e.getValue().getAsJsonArray()) {
						JsonObject o = el.getAsJsonObject();
						var p = o.getAsJsonArray("pos");
						ResourceLocation fromId = ResourceLocation.tryParse(o.get("from").getAsString());
						BlockState to = state(o.getAsJsonObject("to"));
						if (fromId == null || !ForgeRegistries.BLOCKS.containsKey(fromId) || to == null) {
							LOG.warn("[template-swaps] {}: bad entry {}, skipped", id, o);
							continue;
						}
						list.add(new Swap(new BlockPos(p.get(0).getAsInt(), p.get(1).getAsInt(), p.get(2).getAsInt()),
								ForgeRegistries.BLOCKS.getValue(fromId), to));
					}
					Map<BlockPos, Swap> at = byPos.computeIfAbsent(id, k -> new java.util.LinkedHashMap<>());
					for (Swap sw : list) at.put(sw.pos(), sw);
				}
				if (doc.has("byBlock")) readByBlock(doc.getAsJsonObject("byBlock"), tables);
			}
			}
		} catch (Exception ex) {
			LOG.error("[template-swaps] could not read {}, no swaps this session", reading, ex);
			byPos.clear();
			tables.clear();
		}
		Map<ResourceLocation, List<Swap>> out = new HashMap<>();
		int n = 0;
		for (Map.Entry<ResourceLocation, Map<BlockPos, Swap>> e : byPos.entrySet()) {
			out.put(e.getKey(), List.copyOf(e.getValue().values()));
			n += e.getValue().size();
		}
		swaps = Map.copyOf(out);
		byBlock = List.copyOf(tables);
		DONE.clear();
		LOG.info("[template-swaps] {} block swap(s) in {} template(s), {} block table(s){}", n, out.size(), tables.size(),
				WorldgenConfig.templateBlockSwapsEnabled() ? "" : " (off in CWGConfig [worldgen.systems])");
	}

	private static void readByBlock(JsonObject o, List<BlockTable> into) {
		for (Map.Entry<String, JsonElement> e : o.entrySet()) {
			Map<Block, Block> blocks = new HashMap<>();
			for (Map.Entry<String, JsonElement> b : e.getValue().getAsJsonObject().entrySet()) {
				ResourceLocation from = ResourceLocation.tryParse(b.getKey()), to = ResourceLocation.tryParse(b.getValue().getAsString());
				if (from == null || to == null || !ForgeRegistries.BLOCKS.containsKey(from) || !ForgeRegistries.BLOCKS.containsKey(to)) {
					LOG.warn("[template-swaps] byBlock {}: {} -> {} names no block, skipped", e.getKey(), b.getKey(), b.getValue());
					continue;
				}
				blocks.put(ForgeRegistries.BLOCKS.getValue(from), ForgeRegistries.BLOCKS.getValue(to));
			}
			if (!blocks.isEmpty()) into.add(new BlockTable(glob(e.getKey()), Map.copyOf(blocks)));
		}
	}

	/** "philipsruins:*" as a pattern over whole template ids. */
	private static Pattern glob(String templates) {
		return Pattern.compile("\\Q" + templates.replace("*", "\\E.*\\Q") + "\\E");
	}

	private static Map<Block, Block> blocksFor(ResourceLocation id) {
		Map<Block, Block> out = Map.of();
		for (BlockTable t : byBlock) {
			if (!t.templates().matcher(id.toString()).matches()) continue;
			if (out.isEmpty()) out = t.blocks();
			else {
				out = new HashMap<>(out);
				out.putAll(t.blocks());
			}
		}
		return out;
	}

	private static BlockState withSharedProperties(BlockState from, Block to) {
		BlockState out = to.defaultBlockState();
		for (Property<?> p : from.getProperties()) out = copy(from, out, p);
		return out;
	}

	private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> p) {
		return to.hasProperty(p) ? to.setValue(p, from.getValue(p)) : to;
	}

	/** {"Name": id, "Properties": {...}}: null for an unknown block. */
	private static BlockState state(JsonObject o) {
		ResourceLocation id = ResourceLocation.tryParse(o.get("Name").getAsString());
		if (id == null || !ForgeRegistries.BLOCKS.containsKey(id)) return null;
		CompoundTag tag = new CompoundTag();
		tag.putString("Name", id.toString());
		if (o.has("Properties")) {
			CompoundTag props = new CompoundTag();
			for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("Properties").entrySet()) props.putString(e.getKey(), e.getValue().getAsString());
			tag.put("Properties", props);
		}
		BlockState s = NbtUtils.readBlockState(tag);
		return s.isAir() && !id.equals(ForgeRegistries.BLOCKS.getKey(Blocks.AIR)) ? null : s;
	}

	/** StructureTemplateManager#get: swap the template's marked blocks, once per loaded template. */
	@SuppressWarnings("unchecked")
	public static void apply(ResourceLocation id, StructureTemplate template) {
		List<Swap> list = swaps.getOrDefault(id, List.of());
		Map<Block, Block> kinds = blocksFor(id);
		if (list.isEmpty() && kinds.isEmpty() || !WorldgenConfig.templateBlockSwapsEnabled() || !DONE.add(template)) return;
		int done = 0, missed = 0;
		try {
			for (Object palette : (List<Object>) PALETTES.get(template)) {
				List<StructureTemplate.StructureBlockInfo> blocks = new ArrayList<>((List<StructureTemplate.StructureBlockInfo>) PALETTE_BLOCKS.get(palette));
				for (Swap s : list) {
					boolean hit = false;
					for (int i = 0; i < blocks.size(); i++) {
						StructureTemplate.StructureBlockInfo info = blocks.get(i);
						if (info.pos.equals(s.pos()) && info.state.is(s.from())) {
							blocks.set(i, new StructureTemplate.StructureBlockInfo(info.pos, s.to(), null));
							hit = true;
							done++;
							break;
						}
					}
					if (!hit) missed++;
				}
				if (!kinds.isEmpty()) {
					for (int i = 0; i < blocks.size(); i++) {
						StructureTemplate.StructureBlockInfo info = blocks.get(i);
						Block to = kinds.get(info.state.getBlock());
						if (to == null) continue;
						blocks.set(i, new StructureTemplate.StructureBlockInfo(info.pos, withSharedProperties(info.state, to), info.nbt));
						done++;
					}
				}
				PALETTE_BLOCKS.set(palette, blocks);
				((Map<?, ?>) PALETTE_CACHE.get(palette)).clear();
			}
		} catch (ReflectiveOperationException | RuntimeException e) {
			LOG.error("[template-swaps] {}: could not swap, template left as it is", id, e);
			return;
		}
		if (missed > 0) LOG.warn("[template-swaps] {}: {} marked position(s) no longer hold their block (template changed?), skipped", id, missed);
		LOG.debug("[template-swaps] {}: {} block(s) swapped", id, done);
	}
}
