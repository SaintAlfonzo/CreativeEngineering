// SPDX-License-Identifier: GPL-3.0-only
package dyeing;

import com.SaintAlfonzo.creativecompat.dyeing.BlockSwap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;
import java.nio.file.Path;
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

/**
 * Blocks whose own mod also dyes them. A click goes on to that mod's code when ours changed nothing, or was not asked:
 * then the block, its contents and the dye must stay. Campfires run with Unlit Campfire's mixins, as in the pack.
 */
final class OwnDye {

	private OwnDye() {}

	private static final Consumer<Game.World> FOOD =
			data("{CookingTimes:[I;10,20,0,0],CookingTotalTimes:[I;100,100,0,0],Items:[{Slot:0b,id:\"minecraft:beef\",Count:1b},{Slot:1b,id:\"minecraft:potato\",Count:1b}]}");

	static void run(Path game) throws Exception {
		cech12.unlitcampfire.config.ServerConfig.loadConfig(cech12.unlitcampfire.config.ServerConfig.SERVER_CONFIG, game.resolve("config/unlitcampfire-server.toml"));
		burnTime();
		tinted();
		tintedStillWorks();
		create();
	}

	/** Unlit Campfire's burn time is the only thing a dyed campfire loses. */
	private static void burnTime() throws ReflectiveOperationException {
		BooleanProperty endless = cech12.unlitcampfire.mixinaccess.ICampfireBlockMixin.INFINITE;
		for (String id : List.of("minecraft:campfire", "minecraft:soul_campfire")) {
			for (boolean lit : new boolean[]{false, true}) {
				String what = id + (lit ? " lit" : " unlit");
				BlockState from = block(id).defaultBlockState().setValue(CampfireBlock.LIT, lit).setValue(endless, true).setValue(CampfireBlock.FACING, Direction.EAST);
				Game.World w = laid(Map.of(POS, from), FOOD.andThen(data("{CampfireLitTime:1234}")));
				CompoundTag before = w.getBlockEntity(POS).saveWithoutMetadata();
				eq(before.getInt("CampfireLitTime"), 1234, what + ": Unlit Campfire's tag is there");

				ItemStack dye = new ItemStack(DyeItem.byColor(DyeColor.RED), 5), soap = new ItemStack(Clicks.soap(), 5);
				Clicks.click(w, Clicks.player(w, false, true), InteractionHand.MAIN_HAND, dye, POS);
				eq(w.getBlockState(POS), block("tintedcampfires:red_campfire").withPropertiesOf(from), what + " takes dye");
				Clicks.click(w, Clicks.player(w, false, true), InteractionHand.MAIN_HAND, soap, POS);
				eq(w.getBlockState(POS), block("minecraft:campfire").withPropertiesOf(from).setValue(endless, false), what + " dyed, then soap");
				eq(dye.getCount() + soap.getCount(), 8, what + ": one dye and one soap");
				eq(w.dropped(), List.of(), what + ": nothing dropped");
				CompoundTag after = w.getBlockEntity(POS).saveWithoutMetadata();
				eq(after.getInt("CampfireLitTime"), 0, what + ": a full burn time after soap");
				before.remove("CampfireLitTime");
				after.remove("CampfireLitTime");
				eq(after, before, what + ": the food and its progress");
			}
		}
		Method mayGo = BlockSwap.class.getDeclaredMethod("mayGo", BlockEntity.class, BlockEntity.class, String.class);
		mayGo.setAccessible(true);
		BlockEntity fire = laid(single(block("minecraft:campfire")), DyeingTest.NOTHING).getBlockEntity(POS);
		BlockEntity red = laid(single(block("tintedcampfires:red_campfire")), DyeingTest.NOTHING).getBlockEntity(POS);
		BlockEntity box = laid(single(block("minecraft:shulker_box")), DyeingTest.NOTHING).getBlockEntity(POS);
		check((boolean) mayGo.invoke(null, fire, red, "CampfireLitTime"), "the burn time may go");
		check(!(boolean) mayGo.invoke(null, fire, red, "Items"), "the food may not");
		check(!(boolean) mayGo.invoke(null, fire, red, "SomethingNew"), "an unknown tag may not");
		check(!(boolean) mayGo.invoke(null, red, fire, "CampfireLitTime"), "not the other way");
		check(!(boolean) mayGo.invoke(null, box, red, "CampfireLitTime"), "not from another block");
		check(!(boolean) mayGo.invoke(null, fire, box, "CampfireLitTime"), "not to another block");
	}

	private static InteractionResult use(Game.World w, Player player, InteractionHand hand) {
		return w.getBlockState(POS).use(w, player, hand, new BlockHitResult(Vec3.atCenterOf(POS), Direction.UP, POS, false));
	}

	/** A level that refuses, by {@code how}: 0 nothing, 1 a claim or spawn, 2 a player in adventure mode. */
	private static Player who(Game.World w, int how) {
		w.closed = how == 1;
		return Clicks.player(w, false, how != 2);
	}

	/** Ours, then Tinted Campfires' listener, then the block's own use, as the game does; the listener also on its own. */
	private static void tinted() throws ReflectiveOperationException {
		var listener = new com.cozary.tintedcampfires.EventHandler();
		for (String id : List.of("minecraft:campfire", "minecraft:soul_campfire", "tintedcampfires:white_campfire", "tintedcampfires:red_campfire", "tintedcampfires:lime_campfire")) {
			for (InteractionHand hand : InteractionHand.values()) {
				for (int how = 0; how < 3; how++) {
					for (boolean oursFirst : new boolean[]{true, false}) {
						for (DyeColor color : new DyeColor[]{DyeColor.RED, DyeColor.LIME}) {
							String what = id + " with " + color + " in the " + hand + ", refused " + how + ", ours asked " + oursFirst;
							BlockState from = block(id).defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, true);
							Game.World w = laid(Map.of(POS, from), FOOD);
							Player player = who(w, how);
							ItemStack dye = new ItemStack(DyeItem.byColor(color), 5), other = new ItemStack(DyeItem.byColor(DyeColor.BLUE), 5);
							player.getInventory().setItem(player.getInventory().selected, hand == InteractionHand.MAIN_HAND ? dye : other);
							player.getInventory().offhand.set(0, hand == InteractionHand.MAIN_HAND ? other : dye);
							BlockEntity before = w.getBlockEntity(POS);
							String food = before.saveWithoutMetadata().get("Items").toString();
							boolean ours = oursFirst && Clicks.click(w, player, hand, dye, POS) != InteractionResult.PASS;
							if (!ours) {
								listener.ReplaceCampfire(Clicks.event(player, hand, dye));
								check(!use(w, player, hand).consumesAction(), what + ": the block has no use for a dye");
							}
							Block red = block("tintedcampfires:" + color.getName() + "_campfire");
							boolean want = oursFirst && how == 0 && !from.is(red);
							eq(ours, want, what + ": the answer");
							check(w.getBlockState(POS).is(want ? red : from.getBlock()), what + ": it is " + w.getBlockState(POS));
							eq(dye.getCount(), want ? 4 : 5, what + ": dye left");
							eq(other.getCount(), 5, what + ": the other hand's dye");
							eq(w.dropped(), List.of(), what + ": the food stays in");
							eq(w.getBlockEntity(POS).saveWithoutMetadata().get("Items").toString(), food, what + ": the food");
						}
					}
				}
			}
		}
	}

	/** Food, shovel, flint and steel and fire charge on a tinted campfire, with the listener asked first. */
	private static void tintedStillWorks() {
		var listener = new com.cozary.tintedcampfires.EventHandler();
		var lit = net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
		for (String id : List.of("tintedcampfires:white_campfire", "tintedcampfires:red_campfire", "tintedcampfires:lime_campfire")) {
			for (Item item : new Item[]{Items.BEEF, Items.IRON_SHOVEL, Items.FLINT_AND_STEEL, Items.FIRE_CHARGE}) {
				boolean burns = item == Items.BEEF || item == Items.IRON_SHOVEL;
				Game.World w = laid(Map.of(POS, block(id).defaultBlockState().setValue(lit, burns)), DyeingTest.NOTHING);
				w.recipes = new net.minecraft.world.item.crafting.RecipeManager(net.minecraftforge.common.crafting.conditions.ICondition.IContext.EMPTY);
				w.recipes.replaceRecipes(List.of(new net.minecraft.world.item.crafting.CampfireCookingRecipe(new net.minecraft.resources.ResourceLocation("test:beef"), "",
						net.minecraft.world.item.crafting.Ingredient.of(Items.BEEF), new ItemStack(Items.COOKED_BEEF), 0, 600)));
				ItemStack held = new ItemStack(item, item.getMaxStackSize() > 1 ? 5 : 1);
				Player player = Game.bare(Quiet.class);
				Clicks.dress(player, w, false, true);
				player.getInventory().setItem(player.getInventory().selected, held);
				listener.ReplaceCampfire(Clicks.event(player, InteractionHand.MAIN_HAND, held));
				String what = item + " on " + id;
				check(use(w, player, InteractionHand.MAIN_HAND).consumesAction(), what + " works");
				eq(w.getBlockState(POS), block(id).defaultBlockState().setValue(lit, item != Items.IRON_SHOVEL), what + ": lit or not");
				eq(w.getBlockEntity(POS).saveWithoutMetadata().toString().contains("minecraft:beef"), item == Items.BEEF, what + ": food in the fire");
				if (held.isDamageableItem()) eq(held.getDamageValue(), 1, what + ": used once");
				else eq(held.getCount(), 4, what + ": one used");
			}
		}
	}

	/** Statistics and screens need a connection. */
	static class Quiet extends ServerPlayer {
		Quiet() {
			super(null, null, null, null);
		}

		@Override
		public void awardStat(net.minecraft.stats.Stat<?> stat, int count) {
		}

		@Override
		public boolean isCrouching() {
			return false;
		}

		@Override
		public boolean isShiftKeyDown() {
			return false;
		}

		/** The first thing a screen being opened does. */
		@Override
		public void doCloseContainer() {
			throw new Opens();
		}
	}

	static class Opens extends RuntimeException {
	}

	/** What Create's own code does with a dye that ours refused, or was not asked about. */
	private static void create() throws ReflectiveOperationException {
		DyeItem red = DyeItem.byColor(DyeColor.RED), blue = DyeItem.byColor(DyeColor.BLUE);
		for (String kind : List.of("toolbox", "valve_handle", "seat", "sail")) {
			Block from = block("create:red_" + kind);
			Clicks.once("dye", from, blue, block("create:blue_" + kind), Clicks.NONE);
			Clicks.once("dye, same color", from, red, null, Clicks.NONE);
			for (InteractionHand hand : InteractionHand.values()) {
				for (int how = 0; how < 3; how++) {
					for (DyeItem item : new DyeItem[]{red, blue}) {
						String what = "Create's own dye on a red " + kind + " with " + item + " in the " + hand + ", refused " + how;
						Direction beside = from.defaultBlockState().getOptionalValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING)
								.map(f -> f.getAxis() == Direction.Axis.X ? Direction.SOUTH : Direction.EAST).orElse(Direction.EAST);
						BlockPos next = POS.relative(beside);
						Block plain = block("create:white_" + kind);
						Game.World w = laid(Map.of(POS, from.defaultBlockState(), next, plain.defaultBlockState()), DyeingTest.NOTHING);
						w.closed = how == 1;
						Player player = Game.bare(Quiet.class);
						Clicks.dress(player, w, false, how != 2);
						ItemStack dye = new ItemStack(item, 5);
						if (hand == InteractionHand.MAIN_HAND) player.getInventory().setItem(player.getInventory().selected, dye);
						else player.getInventory().offhand.set(0, dye);
						if (how != 0) eq(Clicks.click(w, player, hand, dye, POS), InteractionResult.PASS, what + ": ours refuses");
						boolean opens = false;
						if (kind.equals("valve_handle")) {
							turn(w, player, hand, dye);
							int turning = ((com.simibubi.create.content.kinetics.crank.ValveHandleBlockEntity) w.getBlockEntity(POS)).inUse;
							eq(turning > 0, how != 2, what + ": the handle turns for those who may build");
						}
						try {
							if (!kind.equals("seat")) use(w, player, hand);
							else seat(w, player, hand);
						} catch (Opens e) {
							opens = true;
						}
						eq(opens, kind.equals("toolbox"), what + ": opens a screen");
						check(w.getBlockState(POS).is(from), what + ": it is " + w.getBlockState(POS));
						// Create's own spreading, for those who may build
						Block beyond = kind.equals("sail") && item == red && how == 0 ? from : plain;
						check(w.getBlockState(next).is(beyond), what + ": the one beside it is " + w.getBlockState(next));
						eq(dye.getCount(), 5, what + ": dye left");
						eq(w.dropped(), List.of(), what + ": nothing dropped");
					}
				}
			}
		}
	}

	/** Create's listener. The handle is in use before its speed is worked out, which needs Create's configs. */
	private static void turn(Game.World w, Player player, InteractionHand hand, ItemStack dye) {
		try {
			com.simibubi.create.content.kinetics.crank.ValveHandleBlock.onBlockActivated(Clicks.event(player, hand, dye));
		} catch (NullPointerException e) {
			// reached the turning
		}
	}

	/** Sitting down makes an entity, which this level has no place for: only the recoloring before it counts. */
	private static void seat(Game.World w, Player player, InteractionHand hand) {
		try {
			use(w, player, hand);
		} catch (NullPointerException | IllegalStateException e) {
			// reached the sitting down
		}
	}
}
