// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.dyeing;

import com.SaintAlfonzo.creativecompat.compat.UndyedLook;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Which block a placed block becomes under dye and under soap (feature_writeup/dyeing.md 3.2 to 3.5). Moonlight's color
 * sets give most of it; {@link #OWN} adds the families Moonlight does not see (the color in the middle of the id, sets
 * short of 16 colors). Dye works on the undyed member too, soap goes to {@link UndyedLook} first.
 *
 * <p>A block with a block entity takes part only when it is in {@code #creativecompat:world_dye_keeps_data}: its removal
 * and its data were read, and {@link BlockSwap} keeps the data. Every other block with a block entity is left alone by dye
 * and soap. The tags are filled in kubejs/data/creativecompat/kubejs/tags/blocktags.js.
 */
public final class ColorFamilies {

	/** Dye does not change these in the world. */
	public static final TagKey<Block> NO_WORLD_DYE = tag("no_world_dye");
	/** Soap does not wash these. */
	public static final TagKey<Block> NO_SOAP_WASH = tag("no_soap_wash");
	/** Blocks with a block entity whose change was read and is safe. */
	public static final TagKey<Block> KEEPS_DATA = tag("world_dye_keeps_data");

	private static TagKey<Block> tag(String name) {
		return TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation("creativecompat", name));
	}

	/**
	 * A family by id: {@code {c}} stands for the color, {@code {x}} for the rest of a longer name.
	 *
	 * @param undyed  what soap gives, null: soap does nothing
	 * @param stands  the color the undyed block counts as (it has no dyed block of that color), null: none
	 * @param base    dye works on the undyed block
	 */
	record Own(String id, @Nullable String undyed, @Nullable DyeColor stands, boolean base) {
	}

	static final List<Own> OWN = List.of(
			new Own("clayworks:chiseled_{c}_terracotta_bricks", "clayworks:chiseled_terracotta_bricks", null, true),
			new Own("createframed:horizontal_{c}_stained_framed_glass", "create:horizontal_framed_glass", null, true),
			new Own("createframed:vertical_{c}_stained_framed_glass", "create:vertical_framed_glass", null, true),
			new Own("createframed:horizontal_{c}_stained_framed_glass_pane", "create:horizontal_framed_glass_pane", null, true),
			new Own("createframed:vertical_{c}_stained_framed_glass_pane", "create:vertical_framed_glass_pane", null, true),
			// two steps: the color off, then the glow off (see washed)
			new Own("glow_ink_plus:glow_{c}_wool", "glow_ink_plus:glow_white_wool", null, true),
			new Own("glow_ink_plus:glow_{c}_carpet", "glow_ink_plus:glow_white_carpet", null, true),
			new Own("create_dd:{c}_blueprint_block", "create_dd:blueprint_block", DyeColor.BLUE, true),
			new Own("createdeco:{c}_placard", "create:placard", DyeColor.WHITE, true),
			new Own("davebuildingmod:{c}_gilded_boiler", "davebuildingmod:white_gilded_boiler", null, true),
			new Own("dustrial_decor:{c}_neon_light", null, null, false),
			new Own("lightmanscurrency:vending_machine_{c}", "lightmanscurrency:vending_machine", DyeColor.WHITE, true),
			new Own("lightmanscurrency:vending_machine_large_{c}", "lightmanscurrency:vending_machine_large", DyeColor.WHITE, true),
			new Own("lightmanscurrency:freezer_{c}", "lightmanscurrency:freezer", DyeColor.BLACK, true),
			new Own("lightmanscurrency:card_display_{x}_{c}", "lightmanscurrency:card_display_{x}", DyeColor.RED, true));

	/** One block's place in its family. */
	private record Member(Map<DyeColor, Block> dyed, @Nullable Block undyed, @Nullable DyeColor color) {
	}

	private static volatile Map<Block, Member> own;
	private static volatile Map<Block, String> bases;

	private ColorFamilies() {}

	/** {@code block} dyed {@code color}; null when dye does nothing to it. */
	@Nullable
	public static Block dyed(Block block, DyeColor color) {
		if (barred(block, NO_WORLD_DYE)) return null;
		Block to;
		Member member = own().get(block);
		if (member != null) {
			to = member.dyed.get(color);
		} else if (block == Blocks.SOUL_CAMPFIRE) {
			to = block(new ResourceLocation("tintedcampfires", color.getName() + "_campfire"));
		} else if (BlocksColorAPI.getKey(block) != null) {
			to = BlocksColorAPI.changeColor(block, color);
		} else {
			String key = bases().get(block);
			to = key == null ? null : BlocksColorAPI.getColoredBlock(key, color);
		}
		return to == null || to == block || to == Blocks.AIR || barred(to, NO_WORLD_DYE) ? null : to;
	}

	/** {@code block} without its dye; null when soap takes none off. Air for a chalk mark. */
	@Nullable
	public static Block washed(Block block) {
		if (barred(block, NO_SOAP_WASH)) return null;
		Block to = undyed(block);
		return to == null || to == block || barred(to, NO_SOAP_WASH) ? null : to;
	}

	/** The undyed look by the families alone, whatever the tags say. */
	@Nullable
	private static Block undyed(Block block) {
		Member member = own().get(block);
		if (member != null) return member.undyed == block ? unglowed(block) : member.undyed;
		if (BlocksColorAPI.getKey(block) == null) return null;
		Block to = UndyedLook.block(block);
		if (to != null) return to;
		to = BlocksColorAPI.changeColor(block, null);
		return to == null || whiteGlass(to) ? null : to;
	}

	/** Soap never turns glass white: a glass set with no clear member is left as it is. */
	private static boolean whiteGlass(Block to) {
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(to);
		return id != null && id.getPath().contains("glass") && id.getPath().contains("white_");
	}

	/** Beds change by one half and hold their owner's sleep; blocks with data only when they are known to keep it. */
	private static boolean barred(Block block, TagKey<Block> tag) {
		BlockState state = block.defaultBlockState();
		return block instanceof BedBlock || state.is(tag) || state.hasBlockEntity() && !state.is(KEEPS_DATA);
	}

	// ── glow wool and carpet ──

	/** The glowing twin of a plain wool or carpet, same color; null for any other block. */
	@Nullable
	public static Block glowing(Block block) {
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
		if (id == null || !id.getNamespace().equals("minecraft") || !id.getPath().matches("[a-z_]+_(wool|carpet)")) return null;
		return block(new ResourceLocation("glow_ink_plus", "glow_" + id.getPath()));
	}

	/** The second step of soap on glow wool: the glow off a white one. */
	@Nullable
	private static Block unglowed(Block block) {
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
		if (id == null || !id.getNamespace().equals("glow_ink_plus")) return null;
		return block(new ResourceLocation("minecraft", id.getPath().substring("glow_".length())));
	}

	// ── tables, built once from the registry ──

	@Nullable
	private static Block block(ResourceLocation id) {
		return ForgeRegistries.BLOCKS.containsKey(id) ? ForgeRegistries.BLOCKS.getValue(id) : null;
	}

	private static Map<Block, Member> own() {
		Map<Block, Member> map = own;
		if (map == null) own = map = buildOwn();
		return map;
	}

	private static Map<Block, Member> buildOwn() {
		Map<Block, Member> out = new IdentityHashMap<>();
		for (Own family : OWN) {
			for (String x : middles(family)) {
				EnumMap<DyeColor, Block> dyed = new EnumMap<>(DyeColor.class);
				for (DyeColor c : DyeColor.values()) {
					String id = family.id.replace("{x}", x).replace("{c}", c.getName());
					Block b = block(new ResourceLocation(id));
					// Dave's Building registers its red and black gilded boiler as "guilded"
					if (b == null) b = block(new ResourceLocation(id.replace("_gilded_", "_guilded_")));
					if (b != null) dyed.put(c, b);
				}
				if (dyed.isEmpty()) continue;
				Block undyed = family.undyed == null ? null : block(new ResourceLocation(family.undyed.replace("{x}", x)));
				if (undyed != null && family.stands != null) dyed.putIfAbsent(family.stands, undyed);
				dyed.forEach((c, b) -> out.put(b, new Member(dyed, undyed, c)));
				if (undyed != null && family.base) out.putIfAbsent(undyed, new Member(dyed, null, family.stands));
			}
		}
		return out;
	}

	/** The values of {@code {x}}: found by the undyed member's ids. */
	private static List<String> middles(Own family) {
		if (!family.id.contains("{x}")) return List.of("");
		List<String> out = new ArrayList<>();
		String prefix = family.id.substring(0, family.id.indexOf("{x}"));
		String probe = "_" + DyeColor.LIGHT_BLUE.getName();
		for (ResourceLocation id : ForgeRegistries.BLOCKS.getKeys()) {
			String s = id.toString();
			if (s.startsWith(prefix) && s.endsWith(probe)) out.add(s.substring(prefix.length(), s.length() - probe.length()));
		}
		return out;
	}

	/** Undyed blocks outside their Moonlight set (glass, terracotta, a plain shulker box) -> the set's key. */
	private static Map<Block, String> bases() {
		Map<Block, String> map = bases;
		if (map == null) {
			map = new IdentityHashMap<>();
			for (String key : BlocksColorAPI.getBlockKeys()) {
				Block red = BlocksColorAPI.getColoredBlock(key, DyeColor.RED);
				if (red == null || red == Blocks.AIR || red instanceof BedBlock) continue;
				Block base = undyed(red);
				if (base != null && base != Blocks.AIR && BlocksColorAPI.getKey(base) == null) map.putIfAbsent(base, key);
			}
			bases = map;
		}
		return map;
	}

	/** For the dumps: every block with its result under each dye. */
	public static Map<DyeColor, Block> dyes(Block block) {
		Map<DyeColor, Block> out = new EnumMap<>(DyeColor.class);
		for (DyeColor c : DyeColor.values()) {
			Block to = dyed(block, c);
			if (to != null) out.put(c, to);
		}
		return out;
	}
}
