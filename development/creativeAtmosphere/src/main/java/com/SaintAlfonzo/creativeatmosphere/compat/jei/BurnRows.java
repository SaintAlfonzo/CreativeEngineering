package com.SaintAlfonzo.creativeatmosphere.compat.jei;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.SaintAlfonzo.creativeatmosphere.itemphysic.ItemBurnTransform;
import com.SaintAlfonzo.creativeatmosphere.itemphysic.ItemFireBurn;
import com.SaintAlfonzo.creativeatmosphere.itemphysic.ToolSalvage;
import com.SaintAlfonzo.creativeatmosphere.itemphysic.ItemPhysicSplit;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Burning tab: what a dropped item leaves behind when fire or lava destroys it: the built-in kinds of
 * {@link ItemFireBurn} (drinks, glass, bowl foods, coral, end products, tool salvage; item-physics #16, #12), the
 * {@link ItemBurnTransform} REPLACE rules
 * set by kubejs/startup_scripts/func/item_physics.js {@code burnReplace}; the burnExplode rules are not shown), plus
 * which items survive fire or lava ({@link ItemPhysicSplit} tags) and Supplementaries' ash from burned blocks.
 *
 * <p>Built when JEI starts: the rules are registered by KubeJS startup on the client too, and tag membership (synced
 * by then) decides which items each rule catches and whether fire, lava or both destroy them. Rows in the
 * {@link WorldRow} JSON format.
 */
public final class BurnRows {
	private BurnRows() {}

	public static List<JsonObject> rows() {
		List<JsonObject> rows = new ArrayList<>();
		rows.addAll(builtInRows());
		rows.addAll(transformRows());
		rows.addAll(survivalRows());
		JsonObject ash = ashRow();
		if (ash != null) rows.add(ash);
		return rows;
	}

	// ------------------------------------------------------------------------------------------------------------
	// Burn transforms

	/** One group: a rule plus where the items burn. Items in a group share a row. */
	private record Group(ItemBurnTransform.Rule rule, boolean fire, boolean lava) {}

	private static List<JsonObject> transformRows() {
		Map<Group, List<String>> groups = new LinkedHashMap<>();
		for (Item item : ForgeRegistries.ITEMS) {
			ItemStack stack = new ItemStack(item);
			ItemBurnTransform.Rule rule = ItemBurnTransform.ruleFor(stack);
			if (rule == null || rule.kind != ItemBurnTransform.Kind.REPLACE) continue;
			ItemFireBurn.Kind built = ItemFireBurn.kind(stack);
			if (built != ItemFireBurn.Kind.NONE && built != ItemFireBurn.Kind.RULE) continue;   // a built-in row shows it
			// null = no pack rule: ItemPhysic's own list decides, and the pack's config burns everything (blacklist, empty)
			boolean fire = !Boolean.FALSE.equals(ItemPhysicSplit.burnDecision(stack, false));
			boolean lava = !Boolean.FALSE.equals(ItemPhysicSplit.burnDecision(stack, true));
			if (!fire && !lava) continue;
			ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
			groups.computeIfAbsent(new Group(rule, fire, lava), k -> new ArrayList<>()).add(Objects.requireNonNull(id).toString());
		}
		List<JsonObject> rows = new ArrayList<>();
		for (Map.Entry<Group, List<String>> entry : groups.entrySet()) {
			Group g = entry.getKey();
			JsonObject input = new JsonObject();
			input.add("items", array(entry.getValue()));

			JsonObject action;
			String where;
			if (g.fire && g.lava) {
				action = ing("block", "minecraft:fire", "Open fire or lava");
				where = "fire or lava";
			} else if (g.lava) {
				action = ing("fluid", "minecraft:lava", "Lava only: survives open fire");
				where = "lava";
			} else {
				action = ing("block", "minecraft:fire", "Open fire only: survives lava");
				where = "open fire";
			}

			JsonObject output = ing("item", g.rule.result.toString(),
					g.rule.keepCount ? "Rolled for each item in the stack" : "Rolled once for the whole stack");
			if (g.rule.chance < 1f) output.addProperty("chance", g.rule.chance);

			List<String> notes = new ArrayList<>();
			notes.add("Burned by " + where + ": leaves this.");
			notes.add("The result burns if dropped back in.");
			rows.add(row(List.of(input), action, List.of(output), notes, false));
		}
		return rows;
	}

	// ------------------------------------------------------------------------------------------------------------
	// Built-in fire transforms (ItemFireBurn, ToolSalvage; item_physics.md 2.3): drinks, glass paths, bowl foods, coral,
	// end products, tool salvage. One row per kind, product and delay.

	/** Items of one built-in row: kind, product key (container, shard, dead coral, material) and fire delay. */
	private record Built(ItemFireBurn.Kind kind, String product, int delay) {}

	private static List<JsonObject> builtInRows() {
		Map<Built, List<ItemStack>> groups = new LinkedHashMap<>();
		Level level = clientLevel();
		for (Item item : ForgeRegistries.ITEMS) {
			ItemStack stack = new ItemStack(item);
			ItemFireBurn.Kind kind;
			try {
				kind = ItemFireBurn.kind(stack);
			} catch (RuntimeException e) {
				continue;
			}
			if (kind == ItemFireBurn.Kind.NONE || kind == ItemFireBurn.Kind.RULE) continue;
			String product = "";
			if (kind == ItemFireBurn.Kind.DRINK) {
				ItemStack c = stack.getCraftingRemainingItem();
				if (c.isEmpty() && item instanceof PotionItem) c = new ItemStack(Items.GLASS_BOTTLE);
				product = c.isEmpty() ? "" : String.valueOf(ForgeRegistries.ITEMS.getKey(c.getItem()));
			} else if (kind == ItemFireBurn.Kind.GLASS_BLOCK || kind == ItemFireBurn.Kind.GLASS_PANE) {
				product = shardOf(stack);
			} else if (kind == ItemFireBurn.Kind.CORAL) {
				product = String.valueOf(ForgeRegistries.ITEMS.getKey(item));
			} else if (kind == ItemFireBurn.Kind.TOOL_SALVAGE || kind == ItemFireBurn.Kind.TOOL_DIAMOND) {
				Object[] mat = level == null ? null : ToolSalvage.materialOf(level, item);
				if (mat == null || mat[0] == null) continue;
				product = ForgeRegistries.ITEMS.getKey((Item) mat[0]) + "|" + mat[1];
			}
			int delay = ItemFireBurn.delayTicks(stack, kind);
			groups.computeIfAbsent(new Built(kind, product, delay), k -> new ArrayList<>()).add(stack);
		}
		List<JsonObject> rows = new ArrayList<>();
		for (Map.Entry<Built, List<ItemStack>> entry : groups.entrySet()) {
			JsonObject row = builtRow(entry.getKey(), entry.getValue());
			if (row != null) rows.add(row);
		}
		return rows;
	}

	private static JsonObject builtRow(Built b, List<ItemStack> stacks) {
		List<String> ids = new ArrayList<>();
		for (ItemStack s : stacks) ids.add(String.valueOf(ForgeRegistries.ITEMS.getKey(s.getItem())));
		JsonObject input = new JsonObject();
		input.add("items", array(ids));
		JsonObject fire = ing("block", "minecraft:fire", "Open fire");
		String after = b.delay > 0 ? "After " + seconds(b.delay) + " in fire" : "In fire";
		String lava = ItemFireBurn.lavaDestroys(b.kind) ? "Lava destroys it at once, nothing left." : null;
		List<JsonObject> out = new ArrayList<>();
		List<String> notes = new ArrayList<>();
		ItemFireBurn.Kind k = b.kind;
		// if-chains, not enum switches (ItemPhysicSplit F1)
		if (k == ItemFireBurn.Kind.END_PRODUCT) {
			out.add(input.deepCopy());
			notes.add("The last product of a burn: survives open fire.");
		} else if (k == ItemFireBurn.Kind.DRINK) {
			if (b.product.isEmpty()) out.add(ing("block", "minecraft:fire", "Nothing left"));
			else out.add(ing("item", b.product, "The empty container"));
			notes.add(after + ": leaves its empty container.");
		} else if (k == ItemFireBurn.Kind.BURST) {
			out.add(withLabel(input.deepCopy(), "Bursts where it lies"));
			notes.add(after + ": bursts, applying its splash or cloud.");
		} else if (k == ItemFireBurn.Kind.POP) {
			out.add(ing("block", "minecraft:fire", "Pops with a hiss; nothing left"));
			notes.add(after + ": pops with a hiss, nothing left.");
		} else if (k == ItemFireBurn.Kind.GLASS_BLOCK || k == ItemFireBurn.Kind.GLASS_PANE) {
			boolean pane = k == ItemFireBurn.Kind.GLASS_PANE;
			double dirty = configDirtyChance();
			JsonObject d = ing("item", pane ? "quark:dirty_glass_pane" : "quark:dirty_glass", "Same count");
			d.addProperty("chance", dirty);
			JsonObject sh = ing("item", b.product, pane ? "0 to 2 per pane" : "1 to 4 per block");
			sh.addProperty("chance", 1.0 - dirty);
			out.add(d);
			out.add(sh);
			notes.add(after + ": dirty glass or shards, rolled once per stack.");
		} else if (k == ItemFireBurn.Kind.DIRTY_GLASS || k == ItemFireBurn.Kind.DIRTY_PANE) {
			out.add(ing("item", "quark:dirty_shard", k == ItemFireBurn.Kind.DIRTY_PANE ? "0 to 2 each" : "1 to 4 each"));
			notes.add(after + ": breaks into dirty shards.");
		} else if (k == ItemFireBurn.Kind.SHARD) {
			out.add(ing("item", "quark:dirty_shard", "1 each"));
			notes.add(after + ": turns into dirty shards.");
		} else if (k == ItemFireBurn.Kind.GLASS_CONTAINER) {
			out.add(ing("item", "quark:clear_shard", "0 to 2 each"));
			notes.add(after + ": breaks into clear shards.");
		} else if (k == ItemFireBurn.Kind.BOWL_FOOD) {
			out.add(ing("item", "supplementaries:ash", "1 to 2 each; no bowl"));
			notes.add(after + ": burns to ash, bowl and all.");
		} else if (k == ItemFireBurn.Kind.CORAL) {
			String id = b.product;
			int colon = id.indexOf(':');
			out.add(ing("item", id.substring(0, colon + 1) + "dead_" + id.substring(colon + 1), "Its dead form"));
			notes.add("In fire: dies, and the dead form survives fire.");
		} else if (k == ItemFireBurn.Kind.TOOL_WOOD) {
			JsonObject ash = ing("item", "supplementaries:ash", "Per tool");
			ash.addProperty("chance", configDouble("woodToolAshChance", 0.25));
			out.add(ash);
			notes.add(after + ": a wooden tool burns, sometimes leaving ash.");
		} else if (k == ItemFireBurn.Kind.TOOL_SALVAGE || k == ItemFireBurn.Kind.TOOL_DIAMOND) {
			String[] mat = b.product.split("\\|");
			int units = Integer.parseInt(mat[1]);
			JsonObject m = ing("item", mat[0], "Full durability: " + units + "; less as it wears");
			m.addProperty("count", units);
			out.add(m);
			Item nugget = ToolSalvage.nuggetOf(ForgeRegistries.ITEMS.getValue(new ResourceLocation(mat[0])));
			if (nugget != null) out.add(ing("item", String.valueOf(ForgeRegistries.ITEMS.getKey(nugget)), "Below 1/3 durability: 1 to 3"));
			if (k == ItemFireBurn.Kind.TOOL_DIAMOND) {
				notes.add("Survives open fire.");
				notes.add("Lava salvages it into its material, no ash.");
				return row(List.of(input), ing("fluid", "minecraft:lava", "Lava"), out, notes, false);
			}
			JsonObject ash = ing("item", "supplementaries:ash", "Per tool");
			ash.addProperty("chance", configDouble("salvageAshChance", 0.1));
			out.add(ash);
			notes.add("In fire: salvaged into its crafting material by durability.");
		} else {
			return null;
		}
		if (lava != null) notes.add(lava);
		return row(List.of(input), fire, out, notes, false);
	}

	private static JsonObject withLabel(JsonObject o, String label) {
		o.addProperty("label", label);
		return o;
	}

	private static String seconds(int ticks) {
		double s = ticks / 20.0;
		return (s == Math.floor(s) ? String.valueOf((int) s) : String.valueOf(s)) + " s";
	}

	/** Clear shard, or Quark's colored shard of stained glass (ItemFireBurn.shardFor). */
	private static String shardOf(ItemStack stack) {
		if (stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof BeaconBeamBlock beam) {
			String colored = "quark:" + beam.getColor().getName() + "_shard";
			if (ForgeRegistries.ITEMS.containsKey(new ResourceLocation(colored))) return colored;
		}
		return "quark:clear_shard";
	}

	private static double configDirtyChance() {
		return configDouble("glassDirtyChance", 0.5);
	}

	private static double configDouble(String key, double fallback) {
		try {
			var cfg = com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig.ITEM_PHYSICS;
			if (key.equals("glassDirtyChance")) return cfg.glassDirtyChance.get();
			if (key.equals("woodToolAshChance")) return cfg.woodToolAshChance.get();
			if (key.equals("salvageAshChance")) return cfg.salvageAshChance.get();
		} catch (RuntimeException e) {
			// config not loaded
		}
		return fallback;
	}

	/** The client's level (JEI builds rows after joining a world), for the crafting recipes tool salvage reads. */
	private static Level clientLevel() {
		try {
			return net.minecraft.client.Minecraft.getInstance().level;
		} catch (Throwable t) {
			return null;
		}
	}

	// ------------------------------------------------------------------------------------------------------------
	// Fire vs lava survival (ItemPhysicSplit tags)

	private static List<JsonObject> survivalRows() {
		List<JsonObject> rows = new ArrayList<>();
		JsonObject fireproof = new JsonObject();
		fireproof.addProperty("tag", ItemPhysicSplit.FIREPROOF.location().toString());
		rows.add(row(List.of(fireproof), ing("block", "minecraft:fire", "Open fire"), List.of(fireproof.deepCopy()),
				List.of("Dropped, these survive open fire.", "Lava destroys them."), true));

		JsonObject lavaproof = new JsonObject();
		lavaproof.addProperty("tag", ItemPhysicSplit.LAVAPROOF.location().toString());
		rows.add(row(List.of(lavaproof), ing("fluid", "minecraft:lava", "Fire or lava"), List.of(lavaproof.deepCopy()),
				List.of("Dropped, these survive fire and lava.", "Other items burn in both."), true));
		return rows;
	}

	// ------------------------------------------------------------------------------------------------------------
	// Supplementaries ash (AshLayerBlock.tryConvertToAsh, read from the 2.4.20 jar): a block that fire burns away
	// becomes ash layers, clamp(random(burnTime / 100, +2 for #minecraft:logs_that_burn), 1, 8). Logs (300) give
	// 1 to 4, planks (300) 1 to 2, anything with a fuel value of 100 to 199 one layer; no fuel value, no ash.

	private static JsonObject ashRow() {
		if (!ModList.get().isLoaded("supplementaries")) return null;
		Path file = FMLPaths.CONFIGDIR.get().resolve("supplementaries-common.toml");
		if (!tomlBool(file, "building.ash.enabled", true) || !tomlBool(file, "building.ash.ash_from_fire", true)) return null;

		JsonObject logs = ing("block_tag", "minecraft:logs_that_burn", "1 to 4 layers");
		JsonObject planks = ing("block_tag", "minecraft:planks", "1 to 2 layers");
		JsonObject ash = ing("item", "supplementaries:ash", "Ash layers; each layer drops one ash");
		List<String> notes = new ArrayList<>();
		notes.add("A burned block leaves 1 to 8 ash layers, by fuel value.");
		if (tomlBool(file, "building.ash.rain_wash_ash", true)) notes.add("Rain washes ash away.");
		return row(List.of(logs, planks), ing("block", "minecraft:fire", "Fire burns the block"), List.of(ash), notes, false);
	}

	/** A boolean from a TOML config file, or {@code fallback} when the file or key is missing. */
	static boolean tomlBool(Path file, String path, boolean fallback) {
		Object value = tomlValue(file, path);
		return value instanceof Boolean b ? b : fallback;
	}

	/** A raw value from a TOML config file, or null. */
	static Object tomlValue(Path file, String path) {
		if (!Files.isRegularFile(file)) return null;
		try (CommentedFileConfig config = CommentedFileConfig.of(file)) {
			config.load();
			return config.get(path);
		} catch (RuntimeException e) {
			return null;
		}
	}

	// ------------------------------------------------------------------------------------------------------------
	// JSON helpers (Creative Delight's CampfireRows has its own copies)

	static JsonObject ing(String kind, String id, String label) {
		JsonObject o = new JsonObject();
		o.addProperty(kind, id);
		if (kind.equals("fluid")) o.addProperty("amount", 1000);
		if (label != null) o.addProperty("label", label);
		return o;
	}

	static JsonArray array(List<String> values) {
		JsonArray a = new JsonArray();
		values.forEach(a::add);
		return a;
	}

	static JsonObject row(List<JsonObject> inputs, JsonObject action, List<JsonObject> outputs, List<String> notes, boolean linked) {
		JsonObject r = new JsonObject();
		JsonArray in = new JsonArray();
		inputs.forEach(in::add);
		r.add("inputs", in);
		if (action != null) r.add("action", action);
		JsonArray out = new JsonArray();
		outputs.forEach(out::add);
		r.add("outputs", out);
		if (notes != null && !notes.isEmpty()) r.add("notes", array(notes));
		if (linked) r.addProperty("linked", true);
		return r;
	}
}
