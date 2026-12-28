// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.convert;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/**
 * One old framed or copycat block -> the block that took it over (feature_writeup/todo/build_1_4_0/step6b_premises.md 2).
 * A pure function of the saved state and the saved block entity: either everything the block holds has a place in the new one,
 * or the answer is "leave" with a reason and nothing changes. Used for chunks, stacks, contraptions and templates; tested
 * without the game (tools/test_frames.sh). Doors are two blocks: {@link NbtBlocks} converts both halves or neither.
 */
public final class FrameConverter {

	/** What the function has to ask the game. */
	public interface Env {
		/** Id of the item that places the block of this saved state, null when it has none of its own. */
		String itemOf(CompoundTag state);

		/** True when the target block keeps this inner block, tested as strictly as with a level. */
		boolean accepts(String target, CompoundTag state);
	}

	/**
	 * @param id     new block id, null when the block stays
	 * @param state  properties of the new state; those not named keep their default
	 * @param data   the new block entity without position; null when the block stays
	 * @param reason why the block stays, else null
	 */
	public record Result(String id, Map<String, String> state, CompoundTag data, String reason) {
		public boolean converted() {
			return id != null;
		}
	}

	/** Key of this mod's values in a block entity's Forge data. */
	public static final String EXTRA = "creativeframes";
	public static final String REINFORCED = "reinforced";
	public static final String GLOWING = "glowing";
	public static final String INTANGIBLE = "intangible";
	public static final String LOCKED = "locked";

	private static final String FORGE_DATA = "ForgeData";
	private static final String FORGE_CAPS = "ForgeCaps";
	private static final String CC = "copycats:copycat_";
	private static final String FB = "framedblocks:framed_";
	private static final String ONE = "copycats:copycat";
	private static final String MULTI = "copycats:multistate_copycat";
	private static final String CREATE = "create:copycat";
	private static final String FRAMED = "framedblocks:framed_tile";
	private static final String BASE = "create:copycat_base";

	private FrameConverter() {}

	/** @param be the saved block entity, null when the chunk has none for this block */
	public static Result convert(String id, Map<String, String> old, CompoundTag be, Env env) {
		CompoundTag data = be == null ? new CompoundTag() : be;
		String name = id.substring(id.indexOf(':') + 1);
		if (id.startsWith("copycats:")) return toFramed(name, old, data, env);
		if (!id.startsWith("framedblocks:")) return leave("not an old block");
		String facing = old.getOrDefault("facing", "north");
		boolean top = "true".equals(old.get("top"));
		String half = top ? "top" : "bottom";
		return switch (name) {
			case "framed_cube" -> one(CC + "block", ONE, Map.of(), old, data, env);
			case "framed_slab" -> multi(CC + "slab", Map.of("axis", "y", "type", half), List.of(half), old, data, env);
			case "framed_panel" -> {
				String part = facing.equals("south") || facing.equals("east") ? "top" : "bottom";
				yield multi(CC + "slab", Map.of("axis", axis(facing), "type", part), List.of(part), old, data, env);
			}
			case "framed_double_slab" -> multi(CC + "slab", Map.of("axis", "y", "type", "double"), List.of("bottom", "top"), old, data, env);
			case "framed_double_panel" -> multi(CC + "slab", Map.of("axis", axis(facing), "type", "double"),
					facing.equals("south") || facing.equals("east") ? List.of("top", "bottom") : List.of("bottom", "top"), old, data, env);
			case "framed_pillar" -> one(CC + "beam", ONE, same(old, "axis"), old, data, env);
			case "framed_horizontal_pane" -> one(CC + "flat_pane", ONE, Map.of("axis", "y"), old, data, env);
			case "framed_slab_edge" -> one("create:copycat_step", CREATE, Map.of("facing", facing, "half", half), old, data, env);
			case "framed_corner_pillar" -> one(CC + "vertical_step", ONE, same(old, "facing"), old, data, env);
			case "framed_slab_corner" -> {
				String corner = half + "_" + switch (facing) {
					case "north" -> "northwest";
					case "east" -> "northeast";
					case "south" -> "southeast";
					default -> "southwest";
				};
				yield multi(CC + "byte", Map.of(corner, "true"), List.of(corner), old, data, env);
			}
			case "framed_floor_board" -> {
				String side = top ? "up" : "down";
				yield multi(CC + "board", Map.of(side, "true"), List.of(side), old, data, env);
			}
			case "framed_wall_board" -> multi(CC + "board", Map.of(facing, "true"), List.of(facing), old, data, env);
			case "framed_pane" -> one(CC + "pane", ONE, same(old, "north", "east", "south", "west"), old, data, env);
			case "framed_fence" -> one(CC + "fence", ONE, same(old, "north", "east", "south", "west"), old, data, env);
			case "framed_wall" -> one(CC + "wall", ONE, same(old, "north", "east", "south", "west", "up"), old, data, env);
			case "framed_stairs" -> one(CC + "stairs", ONE, same(old, "facing", "half", "shape"), old, data, env);
			case "framed_vertical_stairs" -> "vertical".equals(old.get("type"))
					? one(CC + "vertical_stairs", ONE, Map.of("facing", facing, "side", "left", "vertical_stair_shape", "straight"), old, data, env)
					: leave("corner of vertical stairs");
			case "framed_slope" -> {
				if ("true".equals(old.get("yslope"))) yield leave("slope face turned by hand");
				yield "horizontal".equals(old.get("type")) ? one(CC + "vertical_slope", ONE, same(old, "facing"), old, data, env)
						: one(CC + "slope", ONE, Map.of("facing", facing, "half", old.getOrDefault("type", "bottom")), old, data, env);
			}
			case "framed_gate" -> one(CC + "fence_gate", ONE, same(old, "facing", "in_wall", "open", "powered"), old, data, env);
			case "framed_button" -> atRest(old) ? one(CC + "wooden_button", ONE, same(old, "face", "facing"), old, data, env) : leave("pressed");
			case "framed_trapdoor" -> one(CC + "trapdoor", ONE, same(old, "facing", "half", "open", "powered"), old, data, env);
			case "framed_ladder" -> one(CC + "ladder", ONE, Map.of("facing", opposite(facing), "rails", "true", "steps", "true"), old, data, env);
			case "framed_door" -> {
				Map<String, String> state = same(old, "facing", "half", "hinge", "open", "powered");
				state.put("ct", "true");
				yield one(CC + "door", ONE, state, old, data, env);
			}
			case "framed_gate_door" -> shortDoor("creativeframes:short_framed_door", old, data);
			case "framed_iron_gate_door" -> shortDoor("creativeframes:short_framed_iron_door", old, data);
			default -> leave("not an old block");
		};
	}

	/** True for the two-block doors, whose halves convert together. */
	public static boolean isDoor(String id) {
		return id.equals(FB + "door") || id.equals("copycats:copycat_iron_door");
	}

	private static Result leave(String reason) {
		return new Result(null, null, null, reason);
	}

	// ---------------------------------------------------------------- framed -> copycat

	/** The inner block of a framed block. */
	private record Inner(CompoundTag state, String item, String reason) {
		boolean empty() {
			return state == null;
		}
	}

	private static Inner inner(CompoundTag data, String key, String oldKey, String target, Env env) {
		CompoundTag state;
		if (data.contains(oldKey, Tag.TAG_COMPOUND)) {   // saves from before FramedBlocks 6: the state alone
			state = data.getCompound(oldKey);
		} else {
			CompoundTag camo = data.getCompound(key);
			String type = camo.getString("type");
			if (camo.isEmpty() || type.equals("framedblocks:empty")) return new Inner(null, null, null);
			if (!type.equals("framedblocks:block")) return new Inner(null, null, "holds " + type);
			state = camo.getCompound("state");
		}
		String block = state.getString("Name");
		if (block.isEmpty() || block.equals("minecraft:air")) return new Inner(null, null, null);
		String item = env.itemOf(state);
		if (item == null) return new Inner(null, null, "inner block without an item: " + block);
		if (!env.accepts(target, state)) return new Inner(null, null, "inner block refused: " + block);
		return new Inner(state.copy(), item, null);
	}

	private static Result one(String target, String beId, Map<String, String> state, Map<String, String> old, CompoundTag data, Env env) {
		Inner inner = inner(data, "camo", "camo_state", target, env);
		if (inner.reason() != null) return leave(inner.reason());
		CompoundTag out = start(beId, data);
		if (!inner.empty()) {
			out.put("Material", inner.state());
			out.put("Item", stack(inner.item()));
			out.putBoolean("EnableCT", true);
		}
		extrasToCopycat(old, data, out);
		return new Result(target, watered(state, old), out, null);
	}

	/** @param slots the slot of the block's first inner block and, for a double block, of its second */
	private static Result multi(String target, Map<String, String> state, List<String> slots, Map<String, String> old, CompoundTag data, Env env) {
		CompoundTag parts = new CompoundTag();
		for (int i = 0; i < slots.size(); i++) {
			Inner inner = i == 0 ? inner(data, "camo", "camo_state", target, env) : inner(data, "camo_two", "camo_state_two", target, env);
			if (inner.reason() != null) return leave(inner.reason());
			CompoundTag part = new CompoundTag();
			if (inner.empty()) {
				CompoundTag base = new CompoundTag();
				base.putString("Name", BASE);
				part.put("material", base);
				part.put("consumedItem", stack(null));
			} else {
				part.put("material", inner.state());
				part.put("consumedItem", stack(inner.item()));
			}
			part.putBoolean("enableCT", true);
			parts.put(slots.get(i), part);
		}
		CompoundTag out = start(MULTI, data);
		out.put("material_data", parts);
		extrasToCopycat(old, data, out);
		return new Result(target, watered(state, old), out, null);
	}

	/** The short framed doors keep FramedBlocks' own data: only the block changes. */
	private static Result shortDoor(String target, Map<String, String> old, CompoundTag data) {
		CompoundTag out = data.copy();
		out.putString("id", "creativeframes:framed_tile");
		Map<String, String> state = same(old, "facing", "hinge", "open", "powered", "glowing", "solid");
		state.put("waterlogged", "false");
		return new Result(target, state, out, null);
	}

	// ---------------------------------------------------------------- copycat -> framed

	private static Result toFramed(String name, Map<String, String> old, CompoundTag data, Env env) {
		Map<String, String> state;
		String target;
		switch (name) {
			case "copycat_wooden_pressure_plate" -> target = FB + "pressure_plate";
			case "copycat_stone_pressure_plate" -> target = FB + "stone_pressure_plate";
			case "copycat_light_weighted_pressure_plate" -> target = FB + "gold_pressure_plate";
			case "copycat_heavy_weighted_pressure_plate" -> target = FB + "iron_pressure_plate";
			case "copycat_stone_button" -> target = FB + "stone_button";
			case "copycat_iron_trapdoor" -> target = FB + "iron_trapdoor";
			case "copycat_iron_door" -> target = FB + "iron_door";
			default -> {
				return leave("not an old block");
			}
		}
		switch (name) {
			case "copycat_iron_trapdoor" -> state = same(old, "facing", "half", "open", "powered", "waterlogged");
			case "copycat_iron_door" -> state = same(old, "facing", "half", "hinge", "open", "powered", "waterlogged");
			case "copycat_stone_button" -> state = same(old, "face", "facing");
			default -> state = new TreeMap<>();
		}
		if ((name.endsWith("plate") || name.endsWith("button")) && !atRest(old)) return leave("pressed");
		CompoundTag out = start(FRAMED, data);
		CompoundTag camo = new CompoundTag();
		CompoundTag material = data.getCompound("Material");
		String block = material.getString("Name");
		if (block.isEmpty() || block.equals(BASE) || block.equals("minecraft:air")) {
			if (!isEmpty(data.getCompound("Item"))) return leave("holds an item without a block");
			camo.putString("type", "framedblocks:empty");
		} else {
			CompoundTag item = data.getCompound("Item");
			String own = env.itemOf(material);
			if (own == null || isEmpty(item) || !own.equals(item.getString("id"))) return leave("inner block without its own item: " + block);
			if (item.contains("tag") || item.contains("ForgeCaps")) return leave("inner block's item holds data: " + block);
			if (data.contains("EnableCT") && !data.getBoolean("EnableCT")) return leave("connected textures switched off");
			if (!env.accepts(target, material)) return leave("inner block refused: " + block);
			camo.putString("type", "framedblocks:block");
			camo.put("state", material.copy());
		}
		out.put("camo", camo);
		// no `updated` key: FramedBlocks then works out the state's `solid` value again when the block loads
		CompoundTag extra = data.getCompound(FORGE_DATA).getCompound(EXTRA);
		for (String key : List.of(REINFORCED, GLOWING, INTANGIBLE)) out.putBoolean(key, extra.getBoolean(key));
		CompoundTag forge = out.getCompound(FORGE_DATA);
		forge.remove(EXTRA);
		if (forge.isEmpty()) out.remove(FORGE_DATA);
		return new Result(target, state, out, null);
	}

	// ---------------------------------------------------------------- parts

	private static CompoundTag start(String beId, CompoundTag data) {
		CompoundTag out = new CompoundTag();
		out.putString("id", beId);
		for (String key : List.of("x", "y", "z", "keepPacked", FORGE_DATA, FORGE_CAPS)) {
			Tag value = data.get(key);
			if (value != null) out.put(key, value.copy());
		}
		return out;
	}

	private static void extrasToCopycat(Map<String, String> old, CompoundTag data, CompoundTag out) {
		CompoundTag extra = new CompoundTag();
		for (String key : List.of(REINFORCED, GLOWING, INTANGIBLE)) if (data.getBoolean(key)) extra.putBoolean(key, true);
		if ("true".equals(old.get(LOCKED))) extra.putBoolean(LOCKED, true);
		if (extra.isEmpty()) return;
		CompoundTag forge = out.getCompound(FORGE_DATA);
		forge.put(EXTRA, extra);
		out.put(FORGE_DATA, forge);
	}

	private static CompoundTag stack(String item) {
		CompoundTag out = new CompoundTag();
		out.putString("id", item == null ? "minecraft:air" : item);
		out.putByte("Count", (byte) (item == null ? 0 : 1));
		return out;
	}

	private static boolean isEmpty(CompoundTag stack) {
		String id = stack.getString("id");
		return id.isEmpty() || id.equals("minecraft:air") || stack.getByte("Count") <= 0;
	}

	private static boolean atRest(Map<String, String> old) {
		return !"true".equals(old.get("powered")) && "0".equals(old.getOrDefault("power", "0"));
	}

	private static Map<String, String> watered(Map<String, String> state, Map<String, String> old) {
		if (!old.containsKey("waterlogged")) return Collections.unmodifiableMap(new TreeMap<>(state));
		Map<String, String> out = new TreeMap<>(state);
		out.put("waterlogged", old.get("waterlogged"));
		return Collections.unmodifiableMap(out);
	}

	private static Map<String, String> same(Map<String, String> old, String... keys) {
		Map<String, String> out = new TreeMap<>();
		for (String key : keys) if (old.containsKey(key)) out.put(key, old.get(key));
		return out;
	}

	private static String axis(String facing) {
		return facing.equals("north") || facing.equals("south") ? "z" : "x";
	}

	private static String opposite(String facing) {
		return switch (facing) {
			case "north" -> "south";
			case "south" -> "north";
			case "east" -> "west";
			default -> "east";
		};
	}
}
