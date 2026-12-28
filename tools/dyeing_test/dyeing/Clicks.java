// SPDX-License-Identifier: GPL-3.0-only
package dyeing;

import com.SaintAlfonzo.creativecompat.dyeing.ColorFamilies;
import com.SaintAlfonzo.creativecompat.dyeing.DyeClicks;
import com.SaintAlfonzo.creativecompat.dyeing.UncleanBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static dyeing.DyeingTest.POS;
import static dyeing.DyeingTest.data;
import static dyeing.DyeingTest.laid;
import static dyeing.DyeingTest.single;
import static dyeing.Game.block;
import static dyeing.Game.check;
import static dyeing.Game.eq;

/** The clicks themselves, through Supplementaries' own dye and soap handlers with this pack's mixins in them. */
final class Clicks {

	private Clicks() {}

	/** Like the client's own player: not a server player. */
	static class Own extends Player {
		Own() {
			super(null, null, 0, null, null);
		}

		@Override
		public boolean isSpectator() {
			return false;
		}

		@Override
		public boolean isCreative() {
			return getAbilities().instabuild;
		}
	}

	static Player player(Game.World w, boolean creative, boolean mayBuild) {
		return dress(w.isClientSide ? Game.bare(Own.class) : Game.bare(ServerPlayer.class), w, creative, mayBuild);
	}

	/** What a player made without a constructor needs. */
	static Player dress(Player p, Game.World w, boolean creative, boolean mayBuild) {
		Abilities can = new Abilities();
		can.instabuild = creative;
		can.mayBuild = mayBuild;
		Game.set(p, Player.class, "abilities", can);
		p.level = w;
		Game.set(p, Player.class, "inventory", new net.minecraft.world.entity.player.Inventory(p));
		if (p instanceof ServerPlayer server) {
			ServerPlayerGameMode mode = Game.bare(ServerPlayerGameMode.class);
			Game.set(mode, ServerPlayerGameMode.class, "gameModeForPlayer", creative ? GameType.CREATIVE : mayBuild ? GameType.SURVIVAL : GameType.ADVENTURE);
			Game.set(server, ServerPlayer.class, "gameMode", mode);
		}
		Game.set(p, net.minecraft.world.entity.Entity.class, "blockPosition", POS);
		return p;
	}

	static InteractionResult click(Game.World w, Player player, InteractionHand hand, ItemStack stack, BlockPos pos) throws ReflectiveOperationException {
		String name = stack.getItem() instanceof DyeItem ? "DyeBehavior" : "SoapBehavior";
		Constructor<?> c = Class.forName("net.mehvahdjukaar.supplementaries.common.events.overrides." + name).getDeclaredConstructor();
		c.setAccessible(true);
		Method m = c.getDeclaringClass().getMethod("tryPerformingAction", Level.class, Player.class, InteractionHand.class, ItemStack.class, BlockHitResult.class);
		m.setAccessible(true);
		return (InteractionResult) m.invoke(c.newInstance(), w, player, hand, stack, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
	}

	static Item soap() {
		return ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("supplementaries:soap"));
	}

	/** One click with a stack of five: {@code to} null = nothing may happen and nothing may be used. */
	static void once(String what, Block from, Item item, Block to, Consumer<Game.World> fill) throws ReflectiveOperationException {
		for (InteractionHand hand : InteractionHand.values()) {
			for (boolean creative : new boolean[]{false, true}) {
				String at = what + ": " + ForgeRegistries.BLOCKS.getKey(from).getPath() + " with " + item + " in the " + hand + (creative ? ", creative" : "");
				Game.World w = laid(single(from), fill);
				ItemStack stack = new ItemStack(item, 5);
				InteractionResult said = click(w, player(w, creative, true), hand, stack, POS);
				eq(ForgeRegistries.BLOCKS.getKey(w.getBlockState(POS).getBlock()), ForgeRegistries.BLOCKS.getKey(to == null ? from : to), at);
				eq(said.consumesAction(), to != null, at + ": the answer");
				eq(stack.getCount(), to == null || creative ? 5 : 4, at + ": items left");
				eq(w.dropped(), List.of(), at + ": nothing dropped");

				Game.World client = Game.world(true);
				client.setBlock(POS, from.defaultBlockState(), 2 | 16);
				ItemStack shown = new ItemStack(item, 5);
				InteractionResult guess = click(client, player(client, creative, true), hand, shown, POS);
				eq(guess.consumesAction(), said.consumesAction(), at + ": the client answers the same");
				check(client.getBlockState(POS).is(from) && shown.getCount() == 5, at + ": the client changes nothing itself");
			}
		}
	}

	static final Consumer<Game.World> NONE = w -> {};

	static void run() throws Exception {
		DyeItem red = DyeItem.byColor(DyeColor.RED), white = DyeItem.byColor(DyeColor.WHITE);
		Block redBox = block("minecraft:red_shulker_box"), box = block("minecraft:shulker_box");
		once("dye", box, red, redBox, DyeingTest::fill);
		once("dye, same color", redBox, red, null, DyeingTest::fill);
		once("dye", block("minecraft:white_wool"), red, block("minecraft:red_wool"), NONE);
		once("dye", block("minecraft:glass"), red, block("minecraft:red_stained_glass"), NONE);
		once("dye", block("minecraft:terracotta"), red, block("minecraft:red_terracotta"), NONE);
		once("dye", block("minecraft:campfire"), red, block("tintedcampfires:red_campfire"), data("{Items:[{Slot:0b,id:\"minecraft:beef\",Count:1b}]}"));
		once("dye", block("minecraft:soul_campfire"), red, block("tintedcampfires:red_campfire"), NONE);
		once("dye", block("create:placard"), red, block("createdeco:red_placard"), NONE);
		once("dye, plain placard is white", block("create:placard"), white, null, NONE);
		once("dye, back to the plain placard", block("createdeco:red_placard"), white, block("create:placard"), NONE);
		check(ColorFamilies.dyed(block("lightmanscurrency:vending_machine"), DyeColor.WHITE) == null, "the plain vending machine is the white one");
		for (String no : List.of("minecraft:white_bed", "minecraft:stone", "minecraft:chest", "minecraft:air")) once("dye", block(no), red, null, NONE);

		once("soap", redBox, soap(), box, DyeingTest::fill);
		once("soap", box, soap(), null, DyeingTest::fill);
		once("soap", block("suppsquared:sack_red"), soap(), block("supplementaries:sack"), DyeingTest::fill);
		once("soap", block("twigs:red_silt_pot"), soap(), block("twigs:silt_pot"), DyeingTest::fill);
		once("soap", block("minecraft:red_stained_glass"), soap(), block("minecraft:glass"), NONE);
		once("soap", block("minecraft:red_bed"), soap(), null, NONE);
		once("soap", block("minecraft:mossy_cobblestone"), soap(), block("minecraft:cobblestone"), NONE);
		once("soap", block("minecraft:waxed_cut_copper"), soap(), block("minecraft:cut_copper"), NONE);
		once("soap", block("minecraft:oxidized_copper"), soap(), block("minecraft:copper_block"), NONE);
		once("soap", block("minecraft:stone"), soap(), null, NONE);

		once("soap, color first", block("glow_ink_plus:glow_red_wool"), soap(), block("glow_ink_plus:glow_white_wool"), NONE);
		once("soap, then the glow", block("glow_ink_plus:glow_white_wool"), soap(), block("minecraft:white_wool"), NONE);
		once("dye", block("glow_ink_plus:glow_white_carpet"), red, block("glow_ink_plus:glow_red_carpet"), NONE);
		once("dye", block("create:horizontal_framed_glass"), red, block("createframed:horizontal_red_stained_framed_glass"), NONE);
		once("soap", block("createframed:red_stained_framed_glass"), soap(), block("create:framed_glass"), NONE);

		// those who may not build or whose click the level refuses
		for (boolean spawn : new boolean[]{false, true}) {
			for (Item item : new Item[]{DyeItem.byColor(DyeColor.BLUE), soap()}) {
				Game.World w = laid(single(redBox), DyeingTest::fill);
				w.closed = spawn;
				ItemStack stack = new ItemStack(item, 5);
				click(w, player(w, false, spawn), InteractionHand.MAIN_HAND, stack, POS);
				check(w.getBlockState(POS).is(redBox) && stack.getCount() == 5, item + " by somebody who may not: nothing changes");
			}
		}
		adapters();
		sequence();
		trader();
		sharestoneOwner();
		mossyWaystone();
		families();
		tools();
	}

	/** Soap on a placed block at {@code at}: the answer, one soap less or none. */
	private static void soaps(String what, Game.World w, BlockPos at, boolean want) throws ReflectiveOperationException {
		ItemStack stack = new ItemStack(soap(), 5);
		InteractionResult said = click(w, player(w, false, true), InteractionHand.MAIN_HAND, stack, at);
		eq(said.consumesAction(), want, what + ": the answer");
		eq(stack.getCount(), want ? 4 : 5, what + ": soap left");
		eq(w.dropped(), List.of(), what + ": nothing dropped");
	}

	/** Colors kept in a block entity or block state: a row of nixie tubes, a belt, a flap display, a large fridge. */
	private static void adapters() throws ReflectiveOperationException {
		BlockState tube = block("create:red_nixie_tube").defaultBlockState();
		var left = tube.getValue(com.simibubi.create.content.redstone.nixieTube.NixieTubeBlock.FACING).getOpposite();
		Game.World w = Game.world(false);
		for (int i = 0; i < 3; i++) w.lay(POS.relative(left, i), tube);
		((com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity) w.getBlockEntity(POS)).displayCustomText("{\"text\":\"abc\"}", 0);
		String before = w.getBlockEntity(POS).saveWithoutMetadata().toString();
		check(before.contains("abc"), "the nixie tube shows a text: " + before);
		soaps("nixie tubes", w, POS.relative(left), true);
		for (int i = 0; i < 3; i++) check(w.getBlockState(POS.relative(left, i)).is(block("create:nixie_tube")), "nixie tube " + i + " is orange");
		eq(w.getBlockEntity(POS).saveWithoutMetadata().toString(), before, "a nixie tube keeps its text");
		soaps("orange nixie tubes", w, POS, false);

		BlockState belt = block("create:belt").defaultBlockState();
		var ahead = belt.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
		w = Game.world(false);
		var part = com.simibubi.create.content.kinetics.belt.BeltBlock.PART;
		List<BlockPos> all = List.of(POS, POS.relative(ahead), POS.relative(ahead, 2));
		for (int i = 0; i < 3; i++) {
			w.lay(all.get(i), belt.setValue(part, i == 0 ? com.simibubi.create.content.kinetics.belt.BeltPart.START
					: i == 1 ? com.simibubi.create.content.kinetics.belt.BeltPart.MIDDLE : com.simibubi.create.content.kinetics.belt.BeltPart.END));
			var e = (com.simibubi.create.content.kinetics.belt.BeltBlockEntity) w.getBlockEntity(all.get(i));
			e.setController(POS);
			e.color = java.util.Optional.of(DyeColor.RED);
		}
		soaps("belt", w, all.get(2), true);
		for (BlockPos p : all) eq(((com.simibubi.create.content.kinetics.belt.BeltBlockEntity) w.getBlockEntity(p)).color, java.util.Optional.empty(), "the belt is plain");
		soaps("plain belt", w, POS, false);

		w = laid(single(block("create:display_board")), NONE);
		var board = (com.simibubi.create.content.trains.display.FlapDisplayBlockEntity) w.getBlockEntity(POS);
		board.isController = true;
		board.colour[1] = DyeColor.BLUE;
		soaps("display board", w, POS, true);
		eq(java.util.Arrays.asList(board.colour), java.util.Arrays.asList(null, null), "its lines are plain");
		soaps("plain display board", w, POS, false);

		Block fridge = block("cookingforblockheads:fridge");
		var colored = (net.minecraft.world.level.block.state.properties.BooleanProperty) fridge.getStateDefinition().getProperty("has_color");
		var model = net.blay09.mods.cookingforblockheads.block.FridgeBlock.MODEL_TYPE;
		var lower = net.blay09.mods.cookingforblockheads.block.FridgeBlock.FridgeModelType.LARGE_LOWER;
		var upper = net.blay09.mods.cookingforblockheads.block.FridgeBlock.FridgeModelType.LARGE_UPPER;
		for (BlockPos clicked : List.of(POS, POS.above())) {
			w = Game.world(false);
			w.lay(POS, fridge.defaultBlockState().setValue(colored, true).setValue(model, lower));
			w.lay(POS.above(), fridge.defaultBlockState().setValue(colored, true).setValue(model, upper));
			var low = (net.blay09.mods.cookingforblockheads.tile.FridgeBlockEntity) w.getBlockEntity(POS);
			low.getContainer().setItem(3, new ItemStack(Items.DIAMOND, 9));
			var top = w.getBlockEntity(POS.above());
			soaps("large fridge", w, clicked, true);
			for (BlockPos p : List.of(POS, POS.above())) check(!w.getBlockState(p).getValue(colored), "both halves of the fridge are plain");
			check(w.getBlockEntity(POS) == low && w.getBlockEntity(POS.above()) == top, "the fridge is the same one");
			eq(low.getContainer().getItem(3).getCount(), 9, "the fridge keeps its food");
			soaps("plain fridge", w, clicked, false);
		}
	}

	/** Soap on both halves of a block of two, and on a block that waits for a tick. */
	private static void sequence() throws ReflectiveOperationException {
		for (BlockPos clicked : List.of(POS, POS.above())) {
			Game.World w = laid(DyeingTest.tall(block("well:red_well")), data("{FluidName:\"minecraft:water\",Amount:3000}"));
			var tank = w.getBlockEntity(POS);
			soaps("red well", w, clicked, true);
			check(w.getBlockState(POS).is(block("well:well")) && w.getBlockState(POS.above()).is(block("well:well")), "soap washes both halves of a well");
			check(w.getBlockEntity(POS) == tank && tank.saveWithoutMetadata().getInt("Amount") == 3000, "the well keeps its water");
		}
		Game.World w = laid(single(block("suppsquared:sack_red")), DyeingTest::fill);
		w.scheduleTick(POS, block("suppsquared:sack_red"), 5);
		soaps("open sack", w, POS, true);
		check(w.ticks.hasScheduledTick(POS, block("supplementaries:sack")), "a waiting tick goes on for the new block");
	}

	/** A trading machine with stock, money and an owner, in the mod's own saved list. */
	private static void trader() throws ReflectiveOperationException {
		for (Item item : new Item[]{DyeItem.byColor(DyeColor.BLUE), soap()}) {
			for (boolean owner : new boolean[]{false, true}) {
				for (BlockPos clicked : List.of(POS, POS.above())) {
					String what = item + " on a vending machine by " + (owner ? "its owner" : "a stranger") + (clicked == POS ? "" : " at the top");
					Block from = block("lightmanscurrency:vending_machine_red");
					var bottom = net.minecraft.world.level.block.state.properties.BlockStateProperties.BOTTOM;
					Game.World w = laid(Map.of(POS, from.defaultBlockState().setValue(bottom, true), POS.above(), from.defaultBlockState().setValue(bottom, false)), NONE);
					w.serve(Game.dir);
					var list = Game.bare(io.github.lightman314.lightmanscurrency.common.traders.TraderSaveData.class);
					Map<Long, io.github.lightman314.lightmanscurrency.api.traders.TraderData> traders = new java.util.HashMap<>();
					Game.set(list, io.github.lightman314.lightmanscurrency.common.traders.TraderSaveData.class, "traderData", traders);
					w.saved.set("lightmanscurrency_trader_data", list);

					Player mine = player(w, false, true), other = player(w, false, true);
					Game.set(mine, Player.class, "gameProfile", new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "Owner"));
					Game.set(other, Player.class, "gameProfile", new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "Stranger"));
					Game.set(mine, net.minecraft.world.entity.Entity.class, "uuid", mine.getGameProfile().getId());
					Game.set(other, net.minecraft.world.entity.Entity.class, "uuid", other.getGameProfile().getId());
					@SuppressWarnings("unchecked")
					var names = (Map<java.util.UUID, String>) Game.get(null, net.minecraftforge.common.UsernameCache.class, "map");
					names.put(mine.getUUID(), "Owner");
					var trader = new io.github.lightman314.lightmanscurrency.common.traders.item.ItemTraderData(4, w, POS);
					trader.setID(77);
					trader.getOwner().SetOwner(mine);
					trader.getStorage().forceAddItem(new ItemStack(Items.DIAMOND, 640));
					traders.put(77L, trader);
					var tag = new net.minecraft.nbt.CompoundTag();
					tag.putLong("TraderID", 77);
					for (BlockPos p : List.of(POS, POS.above())) if (w.getBlockEntity(p) != null) w.getBlockEntity(p).load(tag);
					var before = trader.save();
					check(before.toString().contains("diamond"), "the machine has stock");

					ItemStack stack = new ItemStack(item, 5);
					InteractionResult said = click(w, owner ? mine : other, InteractionHand.MAIN_HAND, stack, clicked);
					Block want = !owner ? from : item instanceof DyeItem ? block("lightmanscurrency:vending_machine_blue") : block("lightmanscurrency:vending_machine");
					check(w.getBlockState(POS).is(want) && w.getBlockState(POS.above()).is(want), what + ": the look of both halves is " + w.getBlockState(POS));
					eq(said.consumesAction(), owner, what + ": the answer");
					eq(stack.getCount(), owner ? 4 : 5, what + ": items left");
					eq(w.dropped(), List.of(), what + ": nothing dropped");
					check(traders.get(77L) == trader && traders.size() == 1, what + ": the trader is still in the list");
					var after = trader.save();
					if (owner) eq(after.getString("TraderBlock"), ForgeRegistries.BLOCKS.getKey(want).toString(), what + ": the trader's own block");
					before.remove("TraderBlock");
					after.remove("TraderBlock");
					eq(after, before, what + ": stock, trades, money and owner");
				}
			}
		}
		Game.set(null, net.minecraftforge.server.ServerLifecycleHooks.class, "currentServer", null);
	}

	/** Waystones' own rule decides who may dye a sharestone: anyone, or with its option only the owner. */
	private static void sharestoneOwner() throws ReflectiveOperationException {
		var config = new net.blay09.mods.waystones.config.WaystonesConfigData();
		((net.blay09.mods.balm.api.config.AbstractBalmConfig) net.blay09.mods.balm.api.Balm.getConfig()).setActiveConfig(net.blay09.mods.waystones.config.WaystonesConfigData.class, config);
		for (boolean ownersOnly : new boolean[]{false, true}) {
			config.restrictions.restrictRenameToOwner = ownersOnly;
			for (boolean owner : new boolean[]{false, true}) {
				Block from = block("waystones:red_sharestone");
				Game.World w = laid(DyeingTest.tall(from), NONE);
				Player who = player(w, false, true);
				Game.set(who, net.minecraft.world.entity.Entity.class, "uuid", java.util.UUID.randomUUID());
				Game.set(who, Player.class, "gameProfile", new com.mojang.authlib.GameProfile(who.getUUID(), "Player"));
				var record = new net.blay09.mods.waystones.core.Waystone(net.blay09.mods.waystones.core.WaystoneTypes.getSharestone(DyeColor.RED),
						java.util.UUID.randomUUID(), Level.OVERWORLD, POS, false, owner ? who.getUUID() : java.util.UUID.randomUUID());
				var low = (net.blay09.mods.waystones.block.entity.WaystoneBlockEntityBase) w.getBlockEntity(POS);
				low.initializeFromExisting(w, record, ItemStack.EMPTY);
				((net.blay09.mods.waystones.block.entity.WaystoneBlockEntityBase) w.getBlockEntity(POS.above())).initializeFromBase(low);
				ItemStack stack = new ItemStack(DyeItem.byColor(DyeColor.BLUE), 5);
				boolean may = owner || !ownersOnly;
				InteractionResult said = click(w, who, InteractionHand.MAIN_HAND, stack, POS);
				String what = "sharestone, owner " + owner + ", owners only " + ownersOnly;
				eq(said.consumesAction(), may, what);
				eq(stack.getCount(), may ? 4 : 5, what + ": dye left");
				check(w.getBlockState(POS).is(may ? block("waystones:blue_sharestone") : from), what + ": its color");
			}
		}
	}

	/** Soap on a mossy waystone: the same waystone, both halves clean. */
	private static void mossyWaystone() throws ReflectiveOperationException {
		Game.World w = laid(DyeingTest.tall(block("waystones:mossy_waystone")), NONE);
		var record = new net.blay09.mods.waystones.core.Waystone(net.blay09.mods.waystones.core.WaystoneTypes.WAYSTONE, java.util.UUID.randomUUID(),
				Level.OVERWORLD, POS, true, null);
		var low = (net.blay09.mods.waystones.block.entity.WaystoneBlockEntityBase) w.getBlockEntity(POS);
		low.initializeFromExisting(w, record, ItemStack.EMPTY);
		((net.blay09.mods.waystones.block.entity.WaystoneBlockEntityBase) w.getBlockEntity(POS.above())).initializeFromBase(low);
		soaps("mossy waystone", w, POS.above(), true);
		check(w.getBlockState(POS).is(block("waystones:waystone")) && w.getBlockState(POS.above()).is(block("waystones:waystone")), "both halves are clean");
		check(w.getBlockEntity(POS) == low && low.getWaystone() == record, "it is the same waystone");
	}

	/** Every colored block of the loaded mods: dye gives another block of the same shape, soap ends at one look. */
	static void families() {
		int dyed = 0, washed = 0;
		for (Block b : ForgeRegistries.BLOCKS) {
			String id = ForgeRegistries.BLOCKS.getKey(b).toString();
			for (Map.Entry<DyeColor, Block> e : ColorFamilies.dyes(b).entrySet()) {
				dyed++;
				Block to = e.getValue();
				check(to != b && !to.defaultBlockState().isAir(), id + " dyed is another block");
				eq(to.defaultBlockState().hasBlockEntity(), b.defaultBlockState().hasBlockEntity(), id + " dyed " + e.getKey() + ": block entity");
				// Unlit Campfire's "burns without end": a tinted campfire always does
				int own = b.defaultBlockState().hasProperty(cech12.unlitcampfire.mixinaccess.ICampfireBlockMixin.INFINITE) ? 1 : 0;
				eq(to.defaultBlockState().getProperties().size(), b.defaultBlockState().getProperties().size() - own, id + " dyed " + e.getKey() + ": properties");
				check(ColorFamilies.dyed(to, e.getKey()) == null, id + " dyed " + e.getKey() + " again: nothing");
			}
			Block clean = ColorFamilies.washed(b);
			int steps = 0;
			while (clean != null && steps++ < 4) {
				washed++;
				check(!clean.defaultBlockState().isAir(), id + " washed is a block");
				clean = ColorFamilies.washed(clean);
			}
			check(steps < 3, id + ": soap ends");
		}
		System.out.println("ok families: " + dyed + " dye results, " + washed + " soap results");
		check(dyed > 2000 && washed > 300, "the families are there");
	}

	static PlayerInteractEvent.RightClickBlock event(Player player, InteractionHand hand, ItemStack stack) {
		return new PlayerInteractEvent.RightClickBlock(player, hand, POS, new BlockHitResult(Vec3.atCenterOf(POS), Direction.UP, POS, false)) {
			@Override
			public ItemStack getItemStack() {
				return stack;
			}
		};
	}

	static void tools() {
		int pairs = 0;
		for (Map.Entry<Block, UncleanBlocks.Pair> e : UncleanBlocks.pairs().entrySet()) {
			pairs++;
			BlockState from = e.getKey().defaultBlockState();
			eq(e.getValue().to().defaultBlockState().hasBlockEntity(), from.hasBlockEntity(), e.getKey() + ": block entity");
			check(e.getValue().to().withPropertiesOf(from).getBlock() == e.getValue().to(), e.getKey() + " has a clean twin");
		}
		check(pairs > 5, "mossy pairs of the loaded mods: " + pairs);

		for (InteractionHand hand : InteractionHand.values()) {
			for (boolean creative : new boolean[]{false, true}) {
				Game.World w = laid(single(block("minecraft:red_carpet")), NONE);
				ItemStack ink = new ItemStack(Items.GLOW_INK_SAC, 5);
				PlayerInteractEvent.RightClickBlock event = event(player(w, creative, true), hand, ink);
				DyeClicks.onBlock(event);
				check(w.getBlockState(POS).is(block("glow_ink_plus:glow_red_carpet")) && event.isCanceled(), "glow ink on red carpet");
				eq(ink.getCount(), creative ? 5 : 4, "glow ink left");
				DyeClicks.onBlock(event(player(w, creative, true), hand, ink));
				eq(ink.getCount(), creative ? 5 : 4, "glow ink on glowing carpet uses nothing");
			}
			Game.World w = laid(single(block("minecraft:muddy_mangrove_roots")), NONE);
			ItemStack hoe = new ItemStack(Items.IRON_HOE);
			PlayerInteractEvent.RightClickBlock event = event(player(w, false, true), hand, hoe);
			DyeClicks.onBlock(event);
			check(w.getBlockState(POS).is(block("minecraft:mangrove_roots")) && event.isCanceled(), "a hoe on muddy mangrove roots");
			eq(hoe.getDamageValue(), 1, "the hoe is used once");
		}
	}
}
