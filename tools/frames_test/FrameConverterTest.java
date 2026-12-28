// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativecommon.swap.ItemMergeCore;
import com.SaintAlfonzo.creativeframes.convert.FrameConverter;
import com.SaintAlfonzo.creativeframes.convert.FrameStacks;
import com.SaintAlfonzo.creativeframes.convert.NbtBlocks;
import com.SaintAlfonzo.creativeframes.table.FrameTable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;

/**
 * FrameConverter against every state of the old and new blocks. states.csv: the states of both mods and their shapes in
 * 1/16 block, read from the mods' own classes outside the game (dry, not glowing, not solid).
 */
public class FrameConverterTest {
	static int ok, failed;
	static final Map<String, Map<Map<String, String>, String>> STATES = new TreeMap<>();
	static final FrameConverter.Env ENV = new FrameConverter.Env() {
		public String itemOf(CompoundTag state) {
			String n = state.getString("Name");
			return n.equals("minecraft:fire") ? null : n;
		}

		public boolean accepts(String target, CompoundTag state) {
			return !state.getString("Name").equals("minecraft:barrel");
		}
	};

	static void check(String what, Object want, Object got) {
		if (Objects.equals(want, got)) ok++;
		else {
			failed++;
			System.out.println("FAIL " + what + ": want " + want + ", got " + got);
		}
	}

	static CompoundTag nbt(String s) throws Exception {
		return TagParser.parseTag(s);
	}

	/** Share of the block two shapes do not agree on, sampled at the middle of every 1/32. */
	static double differ(String a, String b) {
		double[][] x = boxes(a), y = boxes(b);
		int n = 0;
		for (int i = 0; i < 32; i++) for (int j = 0; j < 32; j++) for (int k = 0; k < 32; k++) {
			if (in(x, i / 2.0 + .25, j / 2.0 + .25, k / 2.0 + .25) != in(y, i / 2.0 + .25, j / 2.0 + .25, k / 2.0 + .25)) n++;
		}
		return n / 32768.0;
	}

	static double[][] boxes(String s) {
		if (s.isEmpty()) return new double[0][];
		return Arrays.stream(s.split(";")).map(b -> Arrays.stream(b.split(" ")).mapToDouble(Double::parseDouble).toArray()).toArray(double[][]::new);
	}

	static boolean in(double[][] boxes, double x, double y, double z) {
		for (double[] b : boxes) if (x > b[0] && x < b[3] && y > b[1] && y < b[4] && z > b[2] && z < b[5]) return true;
		return false;
	}

	static Map<String, String> props(String s) {
		Map<String, String> out = new TreeMap<>();
		for (String kv : s.split(",")) if (!kv.isEmpty()) out.put(kv.substring(0, kv.indexOf('=')), kv.substring(kv.indexOf('=') + 1));
		return out;
	}

	/** The target's full state: the answer's properties over the default (every flag false, dry). */
	static Map<String, String> full(String id, Map<String, String> state) {
		Map<Map<String, String>, String> all = STATES.get(id);
		if (all == null) return null;
		for (Map<String, String> s : all.keySet()) {
			boolean fits = true;
			for (var e : s.entrySet()) {
				String want = state.get(e.getKey());
				if (want == null) want = e.getValue().equals("true") || e.getValue().equals("false") ? "false" : e.getKey().equals("power") ? "0" : e.getValue();
				fits &= want.equals(e.getValue());
			}
			if (fits && s.keySet().containsAll(dry(state).keySet())) return s;
		}
		return null;
	}

	static Map<String, String> dry(Map<String, String> state) {
		Map<String, String> out = new TreeMap<>(state);
		if ("false".equals(out.get("waterlogged"))) out.remove("waterlogged");
		return out;
	}

	public static void main(String[] args) throws Exception {
		List<String> lines = Files.readAllLines(Path.of(args[0]));
		for (String l : lines.subList(1, lines.size())) {
			List<String> c = new ArrayList<>();
			for (String q = l; ; ) {
				boolean quoted = q.startsWith("\"");
				int end = quoted ? q.indexOf('"', 1) + 1 : q.indexOf(',') < 0 ? q.length() : q.indexOf(',');
				c.add(quoted ? q.substring(1, end - 1) : q.substring(0, end));
				if (end >= q.length()) break;
				q = q.substring(end + 1);
			}
			while (c.size() < 3) c.add("");
			STATES.computeIfAbsent(c.get(0), k -> new LinkedHashMap<>()).put(props(c.get(1)), c.get(2));
		}
		shapes();
		data();
		stays();
		lists();
		stacks();
		System.out.println(failed == 0 ? "ALL " + ok + " OK" : failed + " FAILED");
	}

	/** Every state of every old block gives a state the new block has, with the same shape. */
	static void shapes() throws Exception {
		// the copycat's own shape differs: slope collision reaches half its height until plan step 3f (CF31), the ladder is 1/16 thicker
		Map<String, Double> near = Map.of("framedblocks:framed_slope", 0.34, "framedblocks:framed_ladder", 0.07);
		Map<String, Integer> stay = Map.of("framedblocks:framed_vertical_stairs", 16, "framedblocks:framed_slope", 12, "framedblocks:framed_button", 12);
		for (var e : FrameTable.get().converts().entrySet()) {
			String id = e.getKey();
			boolean framed = id.startsWith("framedblocks:");
			Map<Map<String, String>, String> states = STATES.get(framed ? id : e.getValue());
			check(id + " has states", true, states != null);
			double worst = 0;
			String where = "";
			int left = 0;
			for (var s : states.entrySet()) {
				var r = FrameConverter.convert(id, s.getKey(), nbt(framed ? "{camo:{type:\"framedblocks:empty\"}}" : "{}"), ENV);
				if (!r.converted()) {
					left++;
					continue;
				}
				boolean upright = "horizontal".equals(s.getKey().get("type"));
				check(id + " target", upright ? "copycats:copycat_vertical_slope" : e.getValue(), r.id());
				if (r.id().startsWith("creativeframes:")) continue;
				Map<String, String> to = full(r.id(), r.state());
				if (to == null) {
					check(id + s.getKey() + " state exists", "a state", r.state());
					continue;
				}
				double d = differ(s.getValue(), STATES.get(r.id()).get(to));
				if (d > worst) {
					worst = d;
					where = s.getKey() + " -> " + to;
				}
				// where shapes differ at all, no other state of the new block fits better
				if (d > 0.001) {
					double best = 1;
					for (var o : STATES.get(r.id()).entrySet()) best = Math.min(best, differ(s.getValue(), o.getValue()));
					check(id + s.getKey() + " best fit", best, d);
				}
			}
			check(id + " shape (" + where + ")", true, worst <= near.getOrDefault(id, 0.0));
			if (framed) check(id + " states that stay", stay.getOrDefault(id, 0), left);
		}
	}

	static final String STONE = "{Name:\"minecraft:stone\"}";
	static final String LOG = "{Name:\"minecraft:oak_log\",Properties:{axis:\"x\"}}";

	static String camo(String state) {
		return "{type:\"framedblocks:block\",state:" + state + "}";
	}

	static FrameConverter.Result go(String id, String state, String data) throws Exception {
		return FrameConverter.convert(id, props(state), nbt(data), ENV);
	}

	static void gives(String what, FrameConverter.Result r, String id, String data) throws Exception {
		check(what + " (" + r.reason() + ")", id, r.id());
		check(what + " data", nbt(data), r.data());
	}

	static void data() throws Exception {
		String at = "x:1,y:2,z:3,keepPacked:0b,";
		String stack = "Item:{id:\"minecraft:oak_log\",Count:1b}";
		gives("cube", go("framedblocks:framed_cube", "", "{id:\"framedblocks:framed_tile\"," + at + "camo:" + camo(LOG) + ",glowing:0b,updated:2b}"),
				"copycats:copycat_block", "{id:\"copycats:copycat\"," + at + "Material:" + LOG + "," + stack + ",EnableCT:1b}");
		gives("empty cube", go("framedblocks:framed_cube", "", "{camo:{type:\"framedblocks:empty\"}}"), "copycats:copycat_block", "{id:\"copycats:copycat\"}");
		gives("air counts as empty", go("framedblocks:framed_cube", "", "{camo:" + camo("{Name:\"minecraft:air\"}") + "}"), "copycats:copycat_block",
				"{id:\"copycats:copycat\"}");
		gives("old save", go("framedblocks:framed_cube", "", "{camo_state:" + LOG + ",camo_stack:{id:\"minecraft:oak_log\",Count:1b}}"),
				"copycats:copycat_block", "{id:\"copycats:copycat\",Material:" + LOG + "," + stack + ",EnableCT:1b}");
		gives("extras", go("framedblocks:framed_stairs", "facing=north,locked=true", "{reinforced:1b,glowing:1b,intangible:1b,ForgeData:{other:1}}"),
				"copycats:copycat_stairs", "{id:\"copycats:copycat\",ForgeData:{other:1,creativeframes:{reinforced:1b,glowing:1b,intangible:1b,locked:1b}}}");
		check("step has Create's block entity", "create:copycat", go("framedblocks:framed_slab_edge", "facing=east,top=true", "{}").data().getString("id"));
		String base = "{material:{Name:\"create:copycat_base\"},consumedItem:{id:\"minecraft:air\",Count:0b},enableCT:1b}";
		String log = "{material:" + LOG + ",consumedItem:{id:\"minecraft:oak_log\",Count:1b},enableCT:1b}";
		String stone = "{material:" + STONE + ",consumedItem:{id:\"minecraft:stone\",Count:1b},enableCT:1b}";
		String two = "{camo:" + camo(LOG) + ",camo_two:" + camo(STONE) + "}";
		for (String[] c : new String[][] {{"framed_double_slab", "", log, stone}, {"framed_double_panel", "facing=north", log, stone},
				{"framed_double_panel", "facing=east", stone, log}}) {
			gives(c[0] + " " + c[1], go("framedblocks:" + c[0], c[1], two), "copycats:copycat_slab",
					"{id:\"copycats:multistate_copycat\",material_data:{bottom:" + c[2] + ",top:" + c[3] + "}}");
		}
		gives("half empty double slab", go("framedblocks:framed_double_slab", "", "{camo_two:" + camo(STONE) + "}"), "copycats:copycat_slab",
				"{id:\"copycats:multistate_copycat\",material_data:{bottom:" + base + ",top:" + stone + "}}");
		// each single part goes into the slot of the part that exists
		for (String[] c : new String[][] {{"framed_slab", "top=true", "top"}, {"framed_slab", "top=false", "bottom"}, {"framed_panel", "facing=south", "top"},
				{"framed_panel", "facing=west", "bottom"}, {"framed_floor_board", "top=false", "down"}, {"framed_wall_board", "facing=west", "west"},
				{"framed_slab_corner", "facing=south,top=true", "top_southeast"}}) {
			var r = go("framedblocks:" + c[0], c[1], "{camo:" + camo(LOG) + "}");
			check(c[0] + " " + c[1] + " slot", nbt("{" + c[2] + ":" + log + "}"), r.data().getCompound("material_data"));
			check(c[0] + " " + c[1] + " part", true, r.state().containsValue(c[2]) || "true".equals(r.state().get(c[2])));
		}
		gives("gate", go("framedblocks:framed_gate_door", "facing=north,hinge=left,open=true,powered=false", two), "creativeframes:short_framed_door",
				two.substring(0, two.length() - 1) + ",id:\"creativeframes:framed_tile\"}");
		check("water stays", "true", go("framedblocks:framed_slab", "top=true,waterlogged=true", "{}").state().get("waterlogged"));
		check("water stays in an iron door", "true", go("copycats:copycat_iron_door", "half=lower,facing=north,waterlogged=true", "{}").state().get("waterlogged"));

		gives("iron door", go("copycats:copycat_iron_door", "half=lower,facing=north,ct=true", "{" + at + "Material:" + LOG + "," + stack
				+ ",EnableCT:1b,ForgeData:{creativeframes:{glowing:1b}}}"), "framedblocks:framed_iron_door",
				"{id:\"framedblocks:framed_tile\"," + at + "camo:" + camo(LOG) + ",reinforced:0b,glowing:1b,intangible:0b}");
		check("copycat only state is dropped", false, go("copycats:copycat_iron_door", "half=lower,ct=true", "{}").state().containsKey("ct"));
		gives("empty plate", go("copycats:copycat_stone_pressure_plate", "powered=false", "{Material:{Name:\"create:copycat_base\"},Item:{id:\"minecraft:air\",Count:0b}}"),
				"framedblocks:framed_stone_pressure_plate",
				"{id:\"framedblocks:framed_tile\",camo:{type:\"framedblocks:empty\"},reinforced:0b,glowing:0b,intangible:0b}");
	}

	static void stay(String what, String id, String state, String data, String reason) throws Exception {
		CompoundTag before = nbt(data), given = nbt(data);
		var r = FrameConverter.convert(id, props(state), given, ENV);
		check(what + " stays", null, r.id());
		check(what + " reason", true, r.reason() != null && r.reason().contains(reason));
		check(what + " untouched", before, given);
	}

	static void stays() throws Exception {
		String fb = "framedblocks:framed_", cc = "copycats:copycat_";
		stay("fluid", fb + "cube", "", "{camo:{type:\"framedblocks:fluid\",fluid:{FluidName:\"minecraft:water\"}}}", "holds framedblocks:fluid");
		stay("no item", fb + "cube", "", "{camo:" + camo("{Name:\"minecraft:fire\"}") + "}", "without an item");
		stay("refused", fb + "cube", "", "{camo:" + camo("{Name:\"minecraft:barrel\"}") + "}", "refused");
		stay("second refused", fb + "double_slab", "", "{camo:" + camo(LOG) + ",camo_two:" + camo("{Name:\"minecraft:barrel\"}") + "}", "refused");
		stay("stairs corner", fb + "vertical_stairs", "type=top_corner", "{}", "corner");
		stay("turned slope", fb + "slope", "type=bottom,yslope=true", "{}", "by hand");
		stay("pressed button", fb + "button", "powered=true", "{}", "pressed");
		stay("pressed plate", cc + "light_weighted_pressure_plate", "power=3", "{}", "pressed");
		stay("sibling", fb + "wall_torch", "", "{}", "not an old block");
		stay("vanilla", "minecraft:stone", "", "{}", "not an old block");
		stay("new block", cc + "slab", "", "{}", "not an old block");
		String m = "{Material:" + LOG + ",EnableCT:1b,";
		stay("lost item", cc + "iron_door", "half=lower", m + "Item:{id:\"minecraft:air\",Count:0b}}", "without its own item");
		stay("other item", cc + "iron_door", "half=lower", m + "Item:{id:\"minecraft:stone\",Count:1b}}", "without its own item");
		stay("item data", cc + "iron_door", "half=lower", m + "Item:{id:\"minecraft:oak_log\",Count:1b,tag:{a:1}}}", "holds data");
		stay("ct off", cc + "iron_door", "half=lower", "{Material:" + LOG + ",EnableCT:0b,Item:{id:\"minecraft:oak_log\",Count:1b}}", "switched off");
	}

	static final Set<String> OLD = FrameTable.get().converts().keySet();

	/** Templates and contraptions: palette numbers of other blocks stay, doors convert in pairs. */
	static void lists() throws Exception {
		String door = "facing:\"north\",hinge:\"left\",open:\"false\",powered:\"false\"";
		String lower = "{Name:\"framedblocks:framed_door\",Properties:{half:\"lower\"," + door + "}}", upper = lower.replace("lower", "upper");
		String good = "{camo:" + camo(LOG) + "}", bad = "{camo:" + camo("{Name:\"minecraft:barrel\"}") + "}";
		CompoundTag t = nbt("{palette:[" + STONE + ",{Name:\"framedblocks:framed_cube\"}," + lower + "," + upper + "],blocks:["
				+ "{pos:[0,0,0],state:0},{pos:[1,0,0],state:1,nbt:" + good + "},{pos:[2,0,0],state:1,nbt:" + bad + "},{pos:[3,0,0],state:1},"
				+ "{pos:[0,1,0],state:2,nbt:" + good + "},{pos:[0,2,0],state:3,nbt:" + good + "},"   // a good door
				+ "{pos:[0,3,0],state:2,nbt:" + good + "},{pos:[0,4,0],state:3,nbt:" + bad + "},"   // one half refused, on top of it
				+ "{pos:[5,0,0],state:2,nbt:" + good + "}]}");   // no upper half
		Map<String, Integer> log = new TreeMap<>();
		int n = NbtBlocks.template(t, OLD, ENV, (id, why) -> log.merge(String.valueOf(why), 1, Integer::sum));
		check("template count", 4, n);
		check("template log", "{inner block refused: minecraft:barrel=2, null=4, the other door half stays=2}", log.toString());
		var palette = t.getList("palette", 10);
		var blocks = t.getList("blocks", 10);
		StringBuilder names = new StringBuilder();
		for (int i = 0; i < blocks.size(); i++) names.append(palette.getCompound(blocks.getCompound(i).getInt("state")).getString("Name").replaceAll(".*:", "")).append(' ');
		check("template blocks", "stone copycat_block framed_cube copycat_block copycat_door copycat_door framed_door framed_door framed_door ", names.toString());
		check("template kept data", nbt(bad), blocks.getCompound(2).getCompound("nbt"));
		check("palette grows by its new states", 7, palette.size());

		CompoundTag c = nbt("{Blocks:{Palette:[{Name:\"framedblocks:framed_pillar\",Properties:{axis:\"x\",waterlogged:\"false\"}}],BlockList:[{State:0,Data:" + good + "}]}}");
		c.getCompound("Blocks").getList("BlockList", 10).getCompound(0).putLong("Pos", new net.minecraft.core.BlockPos(1, -2, 3).asLong());
		check("contraption count", 1, NbtBlocks.contraption(c, OLD, ENV, (id, why) -> {}));
		check("contraption state", nbt("{Name:\"copycats:copycat_beam\",Properties:{axis:\"x\",waterlogged:\"false\"}}"),
				c.getCompound("Blocks").getList("Palette", 10).getCompound(1));
	}

	static void stack(String what, Map<String, ItemMergeCore.StackRule> rules, String in, boolean nested, String want) throws Exception {
		CompoundTag s = nbt(in);
		boolean changed = ItemMergeCore.applyRule(s, rules, nested);
		check(what, want == null ? nbt(in) : nbt(want), s);
		check(what + " changed", want != null, changed);
	}

	static void stacks() throws Exception {
		var rules = FrameStacks.rules(FrameTable.get().converts(), id -> !id.startsWith("creativeframes:"), ENV, () -> true);
		check("rules for registered pairs", 30, rules.size());
		stack("plain stack keeps its name", rules, "{id:\"framedblocks:framed_cube\",Count:12b,tag:{display:{Name:\"x\"}}}", false,
				"{id:\"copycats:copycat_block\",Count:12b,tag:{display:{Name:\"x\"}}}");
		stack("filled stack", rules, "{id:\"framedblocks:framed_cube\",Count:1b,tag:{BlockEntityTag:{camo:" + camo(LOG) + "}}}", false,
				"{id:\"copycats:copycat_block\",Count:1b,tag:{BlockEntityTag:{Material:" + LOG + ",Item:{id:\"minecraft:oak_log\",Count:1b},EnableCT:1b}}}");
		stack("filled slab stays", rules, "{id:\"framedblocks:framed_slab\",Count:1b,tag:{BlockEntityTag:{camo:" + camo(LOG) + "}}}", false, null);
		stack("fluid stays", rules, "{id:\"framedblocks:framed_cube\",Count:1b,tag:{BlockEntityTag:{camo:{type:\"framedblocks:fluid\"}}}}", false, null);
		stack("other item", rules, "{id:\"minecraft:stone\",Count:1b}", false, null);
		stack("nested double slab", rules, "{id:\"framedblocks:framed_double_slab\",Count:20b}", true, "{id:\"copycats:copycat_slab\",Count:40b}");
		stack("nested double slab that does not fit", rules, "{id:\"framedblocks:framed_double_slab\",Count:33b}", true, null);
		check("factor", 2, rules.get("framedblocks:framed_double_panel").factor());
		CompoundTag box = nbt("{id:\"minecraft:shulker_box\",Count:1b,tag:{BlockEntityTag:{Items:[{Slot:3b,id:\"framedblocks:framed_slope\",Count:7b},{Slot:4b,id:\"minecraft:dirt\",Count:1b}]}}}");
		check("in a box", 1, ItemMergeCore.rulesInside(box, rules));
		check("box content", nbt("{Slot:3b,id:\"copycats:copycat_slope\",Count:7b}"), box.getCompound("tag").getCompound("BlockEntityTag").getList("Items", 10).getCompound(0));
		var off = FrameStacks.rules(FrameTable.get().converts(), id -> true, ENV, () -> false);
		stack("switched off", off, "{id:\"framedblocks:framed_cube\",Count:12b}", false, null);
	}
}
