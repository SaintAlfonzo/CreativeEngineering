// SPDX-License-Identifier: GPL-3.0-only
package dyeing;

import com.SaintAlfonzo.creativecompat.dyeing.BlockParts;
import com.SaintAlfonzo.creativecompat.dyeing.BlockSwap;
import com.SaintAlfonzo.creativecompat.dyeing.ColorFamilies;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static dyeing.Game.block;
import static dyeing.Game.check;
import static dyeing.Game.eq;

/**
 * Dye and soap on placed blocks (Creative Compat's dyeing package) with the real blocks and block entities of the pack's
 * mods: contents stay, nothing is dropped or doubled, all parts change together, one item is used per change.
 */
public class DyeingTest {

	static final BlockPos POS = new BlockPos(5, 70, 5);

	public static void main(String[] a) throws Throwable {
		Game.boot(Path.of(a[1]), Mods.ALL);
		Mods.load();
		Game.MISSING.forEach(m -> System.out.println("not registered: " + m));
		tags(Path.of(a[0]));

		containers();
		banners();
		campfires();
		create();
		doors();
		beds();
		wells();
		sharestones();
		traders();
		refused();
		Clicks.run();
		OwnDye.run(Path.of(a[1]));
		System.out.println(Game.fails == 0 ? "ALL " + Game.checks + " OK" : Game.fails + " FAILED of " + Game.checks);
	}

	/** The tags as the pack fills them: the id patterns are read from the tag script. */
	static void tags(Path script) throws Exception {
		String js = Files.readString(script);
		Map<TagKey<Block>, List<Block>> out = new HashMap<>();
		out.put(ColorFamilies.KEEPS_DATA, matching(js, "b.t_world_dye_keeps_data, ["));
		List<Block> botania = matching(js, "const botaniaColors = [");
		out.put(ColorFamilies.NO_SOAP_WASH, botania);
		List<Block> dye = new ArrayList<>(matching(js, "b.t_no_world_dye, botaniaColors.concat(["));
		dye.addAll(botania);
		out.put(ColorFamilies.NO_WORLD_DYE, dye);
		Game.tags(out);
	}

	static List<Block> matching(String js, String start) {
		int from = js.indexOf(start);
		if (from < 0) throw new IllegalStateException("the tag script has no " + start);
		String list = js.substring(from, js.indexOf("])", from) < 0 ? js.indexOf("]", from) : js.indexOf("]", from + start.length()));
		List<Block> out = new ArrayList<>();
		Matcher m = Pattern.compile("'([a-z_]+:[^']+)'").matcher(list);
		while (m.find()) {
			Pattern id = Pattern.compile(m.group(1).replace("*", ".*"));
			for (ResourceLocation key : ForgeRegistries.BLOCKS.getKeys()) {
				if (id.matcher(key.toString()).matches()) out.add(ForgeRegistries.BLOCKS.getValue(key));
			}
		}
		return out;
	}

	// ── one swap, looked at from all sides ──

	enum Mode {
		/** The very same block entity stays. */
		SAME,
		/** A new block entity takes the data over. */
		MOVED
	}

	/** The block laid down with its parts, its block entities filled. */
	static Game.World laid(Map<BlockPos, BlockState> parts, Consumer<Game.World> fill) {
		Game.World w = Game.world(false);
		parts.forEach(w::lay);
		fill.accept(w);
		w.spawned.clear();
		w.sent.clear();
		w.told.clear();
		return w;
	}

	static Map<BlockPos, BlockState> single(Block b) {
		return Map.of(POS, b.defaultBlockState());
	}

	static Map<BlockPos, BlockState> tall(Block b) {
		BlockState s = b.defaultBlockState();
		return Map.of(POS, s.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER),
				POS.above(), s.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
	}

	/** Changes {@code from} into {@code to} at every one of its parts in turn, and back. */
	static void swaps(String what, Map<BlockPos, BlockState> parts, Block to, Mode mode, Consumer<Game.World> fill) {
		for (BlockPos clicked : parts.keySet()) {
			String at = what + (parts.size() > 1 ? " clicked at " + clicked.subtract(POS).toShortString() : "");
			Game.World w = laid(parts, fill);
			Block from = w.getBlockState(clicked).getBlock();
			Map<BlockPos, BlockEntity> before = new HashMap<>();
			Map<BlockPos, CompoundTag> data = new HashMap<>();
			for (BlockPos p : parts.keySet()) {
				BlockEntity e = w.getBlockEntity(p);
				before.put(p, e);
				if (e != null) data.put(p, e.saveWithoutMetadata());
			}
			for (Block next : List.of(to, from)) {
				String step = at + " -> " + ForgeRegistries.BLOCKS.getKey(next);
				check(BlockSwap.swap(w, clicked, w.getBlockState(clicked), next), step + " changes");
				eq(w.dropped(), List.of(), step + " drops nothing");
				for (BlockPos p : parts.keySet()) {
					BlockState now = w.getBlockState(p);
					check(now.is(next), step + ": the part at " + p.subtract(POS).toShortString() + " is " + now);
					eq(now, next.withPropertiesOf(parts.get(p)), step + " keeps the state");
					BlockEntity e = w.getBlockEntity(p);
					eq(e == null, before.get(p) == null, step + " has a block entity as before");
					if (e == null) continue;
					check(!e.isRemoved(), step + ": the block entity is live");
					check(e.getBlockState() == now, step + ": the block entity knows its state");
					check(e.getType().isValid(now), step + ": the block entity fits the block");
					CompoundTag kept = e.saveWithoutMetadata();
					if (mode == Mode.SAME) eq(kept, data.get(p), step + " keeps the data");
					// a new one may write an empty list the old one had not
					else for (String key : data.get(p).getAllKeys()) if (!burned(from, to, key)) eq(kept.get(key), data.get(p).get(key), step + " keeps " + key);
					if (mode == Mode.SAME) check(e == before.get(p), step + ": it is the same block entity");
				}
				check(w.sent.containsAll(parts.keySet()), step + ": clients are told");
			}
			check(!BlockSwap.skips(w, clicked), at + ": other changes run their code again");
		}
	}

	/** Unlit Campfire's burn time, which a tinted campfire has not: see OwnDye. */
	private static boolean burned(Block from, Block to, String key) {
		return key.equals("CampfireLitTime") && from instanceof net.minecraft.world.level.block.CampfireBlock
				&& ForgeRegistries.BLOCKS.getKey(to).getNamespace().equals("tintedcampfires");
	}

	/** What the change did before, to show the level notices spilled items: a plain block change. */
	static int spills(Map<BlockPos, BlockState> parts, Block to, Consumer<Game.World> fill) {
		Game.World w = laid(parts, fill);
		w.setBlock(POS, to.withPropertiesOf(w.getBlockState(POS)), 3);
		return w.spawned.size();
	}

	static final Consumer<Game.World> NOTHING = w -> {};

	/** Different items in every slot of a container block. */
	static void fill(Game.World w) {
		Container c = (Container) w.getBlockEntity(POS);
		for (int i = 0; i < c.getContainerSize(); i++) c.setItem(i, new ItemStack(Items.DIAMOND, i % 60 + 1));
	}

	/** Data every block entity of the block takes in; checked to have been taken, so no row runs on an empty one. */
	static Consumer<Game.World> data(String snbt) {
		return w -> {
			for (int y = 0; y < 2; y++) {
				BlockEntity e = w.getBlockEntity(POS.above(y));
				if (e == null) continue;
				try {
					CompoundTag tag = net.minecraft.nbt.TagParser.parseTag(snbt);
					e.load(tag.copy());
					CompoundTag back = e.saveWithoutMetadata();
					for (String key : tag.getAllKeys()) eq(back.get(key), tag.get(key), "test data of " + e.getType() + " " + key);
				} catch (com.mojang.brigadier.exceptions.CommandSyntaxException x) {
					throw new IllegalStateException(x);
				}
			}
		};
	}

	static void colors(String what, String undyed, String dyed, Mode mode, Consumer<Game.World> fill) {
		Block red = block(dyed.replace("{c}", "red")), blue = block(dyed.replace("{c}", "blue"));
		if (undyed != null) swaps(what, single(block(undyed)), red, mode, fill);
		swaps(what, single(red), blue, mode, fill);
	}

	static void containers() {
		colors("shulker box", "minecraft:shulker_box", "minecraft:{c}_shulker_box", Mode.SAME, DyeingTest::fill);
		colors("sack", "supplementaries:sack", "suppsquared:sack_{c}", Mode.SAME, DyeingTest::fill);
		colors("silt pot", "twigs:silt_pot", "twigs:{c}_silt_pot", Mode.SAME, DyeingTest::fill);
		check(spills(single(block("twigs:silt_pot")), block("twigs:red_silt_pot"), DyeingTest::fill) > 0, "a plain change of a silt pot spills it");
		for (String kind : List.of("present", "trapped_present")) {
			Block closed = block("supplementaries:" + kind), red = block("supplementaries:" + kind + "_red");
			var packed = net.mehvahdjukaar.supplementaries.common.block.blocks.AbstractPresentBlock.PACKED;
			String note = kind.equals("present") ? "{Recipient:\"Alex\",Sender:\"Steve\",Description:\"hi\",Items:[{Slot:0b,id:\"minecraft:diamond\",Count:7b}]}"
					: "{Items:[{Slot:0b,id:\"minecraft:diamond\",Count:7b}]}";
			for (boolean shut : new boolean[]{true, false}) {
				swaps(kind + (shut ? " packed" : " open"), Map.of(POS, closed.defaultBlockState().setValue(packed, shut)), red, Mode.SAME, data(note));
			}
		}
		Consumer<Game.World> box = w -> {
			var inventory = (net.minecraftforge.items.ItemStackHandler) Game.get(w.getBlockEntity(POS),
					com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity.class, "inventory");
			for (int i = 0; i < inventory.getSlots(); i++) inventory.setStackInSlot(i, new ItemStack(i < 4 ? Items.DIAMOND : Items.STICK, i % 9 + 1));
			check(w.getBlockEntity(POS).saveWithoutMetadata().toString().contains("diamond"), "the toolbox is filled");
		};
		colors("toolbox", null, "create:{c}_toolbox", Mode.SAME, box);
		botany();
	}

	static void botany() {
		List<Block> pots = ForgeRegistries.BLOCKS.getEntries().stream().filter(e -> e.getKey().location().getNamespace().equals("botanypots"))
				.map(Map.Entry::getValue).toList();
		check(pots.size() > 30, "botany pots are there: " + pots.size());
		Consumer<Game.World> planted = w -> {
			Container c = ((net.darkhax.botanypots.block.BlockEntityBotanyPot) w.getBlockEntity(POS)).getInventory();
			for (int i = 0; i < c.getContainerSize(); i++) c.setItem(i, new ItemStack(Items.WHEAT, i + 1));
		};
		for (String kind : List.of("terracotta_botany_pot", "terracotta_hopper_botany_pot")) {
			String dyed = "botanypots:{c}_" + kind;
			colors("botany pot", "botanypots:" + kind, dyed, Mode.SAME, planted);
			check(spills(single(block("botanypots:" + kind)), block(dyed.replace("{c}", "red")), planted) > 0, "a plain change of a " + kind + " spills it");
		}
	}

	static void banners() {
		Consumer<Game.World> named = data("{CustomName:'{\"text\":\"Flag\"}'}");
		colors("banner", null, "minecraft:{c}_banner", Mode.MOVED, named);
		colors("wall banner", null, "minecraft:{c}_wall_banner", Mode.MOVED, named);
		colors("ceiling banner", null, "supplementaries:ceiling_banner_{c}", Mode.MOVED, NOTHING);
		colors("flag", null, "supplementaries:flag_{c}", Mode.MOVED, NOTHING);
		// the color itself, which the block entity of a banner keeps
		Game.World w = laid(single(block("minecraft:red_banner")), named);
		BlockSwap.swap(w, POS, w.getBlockState(POS), block("minecraft:blue_banner"));
		eq(((net.minecraft.world.level.block.entity.BannerBlockEntity) w.getBlockEntity(POS)).getBaseColor(), DyeColor.BLUE, "the banner's own color");
		for (String id : List.of("minecraft:red_banner", "minecraft:red_wall_banner", "supplementaries:ceiling_banner_red", "supplementaries:flag_red")) {
			w = laid(single(block(id)), data("{Patterns:[{Pattern:\"cre\",Color:0}]}"));
			CompoundTag before = w.getBlockEntity(POS).saveWithoutMetadata();
			check(!BlockSwap.swap(w, POS, w.getBlockState(POS), block(id.replace("red", "blue"))), id + " with a pattern is not changed");
			check(w.getBlockState(POS).is(block(id)) && w.getBlockEntity(POS).saveWithoutMetadata().equals(before), id + " with a pattern keeps it");
		}
	}

	static void campfires() {
		Consumer<Game.World> food = data("{CookingTimes:[I;10,20,0,0],CookingTotalTimes:[I;100,100,0,0],Items:[{Slot:0b,id:\"minecraft:beef\",Count:1b},{Slot:1b,id:\"minecraft:potato\",Count:1b}]}");
		swaps("campfire", single(block("minecraft:campfire")), block("tintedcampfires:red_campfire"), Mode.MOVED, food);
		swaps("campfire", single(block("minecraft:soul_campfire")), block("tintedcampfires:blue_campfire"), Mode.MOVED, food);
		swaps("campfire", single(block("tintedcampfires:red_campfire")), block("tintedcampfires:blue_campfire"), Mode.MOVED, food);
		check(spills(single(block("minecraft:campfire")), block("tintedcampfires:red_campfire"), food) > 0, "a plain change of a campfire spills it");
	}

	static void create() {
		Consumer<Game.World> item = data("{Item:{id:\"minecraft:diamond_sword\",Count:1b,tag:{Damage:5}}}");
		swaps("placard", single(block("create:placard")), block("createdeco:red_placard"), Mode.MOVED, item);
		swaps("placard", single(block("createdeco:red_placard")), block("createdeco:blue_placard"), Mode.SAME, item);
		colors("valve handle", "create:copper_valve_handle", "create:{c}_valve_handle", Mode.SAME, NOTHING);
	}

	static void doors() {
		swaps("framed glass door", tall(block("create:framed_glass_door")), block("createframed:red_stained_framed_glass_door"), Mode.MOVED, NOTHING);
		swaps("framed glass door", tall(block("createframed:red_stained_framed_glass_door")), block("createframed:blue_stained_framed_glass_door"), Mode.SAME, NOTHING);
	}

	static void beds() {
		colors("pet bed", null, "domesticationinnovation:pet_bed_{c}", Mode.SAME, NOTHING);
		var part = com.SaintAlfonzo.creativecompat.pets.MountBedBlock.PART;
		BlockState bed = block("creativecompat:large_pet_bed_red").defaultBlockState();
		Map<BlockPos, BlockState> four = new HashMap<>();
		for (int i = 0; i < 4; i++) four.put(POS.offset(i & 1, 0, i >> 1), bed.setValue(part, i));
		swaps("large pet bed", four, block("creativecompat:large_pet_bed_blue"), Mode.SAME, NOTHING);
	}

	static void wells() {
		var down = net.minecraft.world.level.block.state.properties.BooleanProperty.create("upside_down");
		Consumer<Game.World> water = data("{FluidName:\"minecraft:water\",Amount:3000}");
		for (boolean hanging : new boolean[]{false, true}) {
			Map<BlockPos, BlockState> parts = new HashMap<>();
			tall(block("well:well")).forEach((p, s) -> parts.put(p, s.setValue(down, hanging)));
			if (hanging) {
				// the half with the tank is the upper one
				Map<BlockPos, BlockState> turned = new HashMap<>();
				parts.forEach((p, s) -> turned.put(p.equals(POS) ? POS.above() : POS, s));
				swaps("hanging well", turned, block("well:red_well"), Mode.SAME, water);
			} else {
				swaps("well", parts, block("well:red_well"), Mode.SAME, water);
			}
		}
	}

	static void sharestones() throws ReflectiveOperationException {
		var saved = net.blay09.mods.waystones.core.WaystoneManager.get(null);
		for (String[] pair : new String[][]{{"waystones:sharestone", "waystones:red_sharestone"}, {"waystones:red_sharestone", "waystones:blue_sharestone"},
				{"waystones:red_sharestone", "waystones:sharestone"}}) {
			for (BlockPos clicked : List.of(POS, POS.above())) {
				String what = pair[0] + " -> " + pair[1] + (clicked == POS ? "" : " at the top");
				Game.World w = laid(tall(block(pair[0])), NOTHING);
				var low = (net.blay09.mods.waystones.block.entity.WaystoneBlockEntityBase) w.getBlockEntity(POS);
				var top = (net.blay09.mods.waystones.block.entity.WaystoneBlockEntityBase) w.getBlockEntity(POS.above());
				java.util.UUID owner = java.util.UUID.randomUUID(), id = java.util.UUID.randomUUID();
				var record = new net.blay09.mods.waystones.core.Waystone(kind(pair[0]), id, net.minecraft.world.level.Level.OVERWORLD, POS, false, owner);
				record.setName("Harbor");
				saved.addWaystone(record);
				low.initializeFromExisting(w, record, ItemStack.EMPTY);
				top.initializeFromBase(low);
				check(BlockSwap.swap(w, clicked, w.getBlockState(clicked), block(pair[1])), what + " changes");
				check(w.getBlockState(POS).is(block(pair[1])) && w.getBlockState(POS.above()).is(block(pair[1])), what + ": both halves");
				check(w.getBlockEntity(POS) == low && w.getBlockEntity(POS.above()) == top, what + ": the same block entities");
				for (var e : List.of(low, top)) {
					var now = e.getWaystone();
					check(now.isValid(), what + ": the stone is still in the list");
					eq(now.getWaystoneUid(), id, what + ": the same stone");
					eq(now.getName(), "Harbor", what + ": its name");
					eq(now.getOwnerUid(), owner, what + ": its owner");
					eq(now.getPos(), POS, what + ": its place");
					eq(now.getWaystoneType(), kind(pair[1]), what + ": it links to its new color");
				}
				eq(saved.getWaystoneById(id).map(x -> x.getWaystoneType()).orElse(null), kind(pair[1]), what + ": the saved list");
				eq(w.dropped(), List.of(), what + " drops nothing");
			}
		}
	}

	/** The level refuses one part in the middle of a change: everything is put back. */
	static void refused() {
		for (String[] pair : new String[][]{{"well:well", "well:red_well"}, {"minecraft:campfire", "tintedcampfires:red_campfire"}}) {
			Block from = block(pair[0]);
			boolean tall = from.defaultBlockState().hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF);
			Game.World w = laid(tall ? tall(from) : single(from), tall ? data("{FluidName:\"minecraft:water\",Amount:3000}")
					: data("{Items:[{Slot:0b,id:\"minecraft:beef\",Count:1b}]}"));
			BlockEntity before = w.getBlockEntity(POS);
			CompoundTag data = before.saveWithoutMetadata();
			w.refuse = tall ? POS.above() : POS;
			check(!BlockSwap.swap(w, POS, w.getBlockState(POS), block(pair[1])), pair[0] + " refused by the level: no change");
			w.refuse = null;
			check(w.getBlockState(POS).is(from) && (!tall || w.getBlockState(POS.above()).is(from)), pair[0] + " refused: the old block stays");
			check(w.getBlockEntity(POS) == before && !before.isRemoved(), pair[0] + " refused: the old block entity stays");
			eq(before.saveWithoutMetadata(), data, pair[0] + " refused: its data");
			eq(w.dropped(), List.of(), pair[0] + " refused: nothing dropped");
			check(!BlockSwap.skips(w, POS), pair[0] + " refused: other changes run their code again");
		}
	}

	private static ResourceLocation kind(String id) {
		String color = id.substring("waystones:".length()).replace("sharestone", "").replace("_", "");
		return net.blay09.mods.waystones.core.WaystoneTypes.getSharestone(color.isEmpty() ? null : DyeColor.byName(color, null));
	}

	static void traders() {
		Consumer<Game.World> owned = w -> {
			int holders = 0;
			for (BlockEntity e : new ArrayList<>(w.chunk.getBlockEntities().values())) {
				if (!(e instanceof io.github.lightman314.lightmanscurrency.api.traders.blockentity.TraderBlockEntity<?>)) continue;
				holders++;
				CompoundTag t = new CompoundTag();
				t.putLong("TraderID", 77);
				e.load(t);
				eq(e.saveWithoutMetadata().getLong("TraderID"), 77L, "the trader's number is set");
			}
			eq(holders, 1, "one part holds the trader");
		};
		int tested = 0;
		for (String[] kind : new String[][]{{"vending_machine", "vending_machine_{c}"}, {"vending_machine_large", "vending_machine_large_{c}"},
				{"freezer", "freezer_{c}"}, {"card_display_oak", "card_display_oak_{c}"}}) {
			Block plain = block("lightmanscurrency:" + kind[0]), blue = block("lightmanscurrency:" + kind[1].replace("{c}", "blue"));
			for (var facing : net.minecraft.core.Direction.Plane.HORIZONTAL) {
				Map<BlockPos, BlockState> parts = new HashMap<>();
				BlockState s = plain.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
				boolean tall = s.hasProperty(BlockStateProperties.BOTTOM), wide = s.hasProperty(BlockStateProperties.ATTACHED);
				for (int x = 0; x < (wide ? 2 : 1); x++) {
					for (int y = 0; y < (tall ? 2 : 1); y++) {
						BlockState at = s;
						if (tall) at = at.setValue(BlockStateProperties.BOTTOM, y == 0);
						if (wide) at = at.setValue(BlockStateProperties.ATTACHED, x == 0);
						parts.put(POS.relative(facing.getClockWise(), x).above(y), at);
					}
				}
				swaps(kind[0] + " facing " + facing + " of " + parts.size(), parts, blue, Mode.SAME, owned);
				tested += parts.size();
			}
		}
		eq(tested, 4 * (2 + 4 + 2 + 1), "parts of the trading machines");
	}
}
