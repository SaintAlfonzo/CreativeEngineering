// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.lunchbox;

import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import net.minecraft.SharedConstants;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;

/**
 * FT06 (tooling/generators-and-tests #8): the lunchbox upgrade, shaped, skin, dye and soap recipes give back the same
 * box: its food, name, dye and skin. And the order it feeds in ({@link LunchboxOrder}). Runs the pack's own recipe classes on Spice of Life's own item.
 */
public class LunchboxRecipesTest {
	static int fails = 0, checks = 0;
	static final RandomSource RANDOM = RandomSource.create(7);

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	static <T extends Item> T register(ResourceLocation id, T item) {
		ForgeRegistries.ITEMS.register(id, item);
		return item;
	}

	static IItemHandlerModifiable food(ItemStack box) {
		return (IItemHandlerModifiable) box.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
	}

	static CraftingContainer grid(ItemStack... stacks) {
		CraftingContainer inv = new CraftingContainer(new AbstractContainerMenu(null, 0) {
			@Override
			public ItemStack quickMoveStack(Player p, int i) {
				return ItemStack.EMPTY;
			}

			@Override
			public boolean stillValid(Player p) {
				return true;
			}

			@Override
			public void slotsChanged(net.minecraft.world.Container c) {}
		}, 3, 3);
		for (int i = 0; i < stacks.length; i++) inv.setItem(i, stacks[i]);
		return inv;
	}

	/** A named box with 5 bread in the first and 3 apples in the last slot. */
	static ItemStack packed(Item item) {
		ItemStack box = new ItemStack(item);
		box.setHoverName(Component.literal("Lunch"));
		food(box).setStackInSlot(0, new ItemStack(Items.BREAD, 5));
		food(box).setStackInSlot(food(box).getSlots() - 1, new ItemStack(Items.APPLE, 3));
		return box;
	}

	static void keeps(ItemStack out, int slots, int appleSlot, String what) {
		check(!out.isEmpty() && Lunchboxes.slots(out) == slots, what + ": " + slots + " slots");
		if (out.isEmpty()) return;
		check(food(out).getStackInSlot(0).is(Items.BREAD) && food(out).getStackInSlot(0).getCount() == 5
				&& food(out).getStackInSlot(appleSlot).is(Items.APPLE) && food(out).getStackInSlot(appleSlot).getCount() == 3, what + ": food kept");
		check("Lunch".equals(out.getHoverName().getString()), what + ": name kept");
	}

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		((ForgeRegistry<?>) ForgeRegistries.ITEMS).unfreeze();
		((net.minecraft.core.MappedRegistry<?>) (Object) net.minecraft.core.Registry.ITEM).unfreeze();
		Item bag = register(Lunchboxes.LUNCHBAG, new FoodContainerItem(5, "lunchbag"));
		Item copper = register(Lunchboxes.LUNCHBOX, new FoodContainerItem(9, "lunchbox"));
		Item iron = register(Lunchboxes.GOLDEN_LUNCHBOX, new FoodContainerItem(14, "golden_lunchbox"));
		Item netherite = register(Lunchboxes.NETHERITE_LUNCHBOX, new LunchboxItems.NetheriteLunchboxItem());
		Item basket = register(Lunchboxes.SKINS.get(3), new Item(new Item.Properties()));
		Item soap = register(new ResourceLocation("supplementaries", "soap"), new Item(new Item.Properties()));
		ResourceLocation id = new ResourceLocation("test", "recipe");

		// upgrade: iron -> netherite by smithing
		LunchboxUpgradeRecipe up = new LunchboxUpgradeRecipe(id, Ingredient.of(iron), Ingredient.of(Items.NETHERITE_INGOT), new ItemStack(netherite));
		ItemStack box = Lunchboxes.withSkin(Lunchboxes.withColor(packed(iron), 0x123456), Lunchboxes.LUNCHBAG);
		SimpleContainer smith = new SimpleContainer(box, new ItemStack(Items.NETHERITE_INGOT));
		check(up.matches(smith, null), "upgrade matches a full iron box");
		ItemStack out = up.assemble(smith);
		keeps(out, 18, 13, "upgrade");
		check(out.is(netherite) && Lunchboxes.getColor(out) == 0x123456 && Lunchboxes.LUNCHBAG.equals(Lunchboxes.getSkin(out)), "upgrade: dye and skin kept");
		food(out).setStackInSlot(0, ItemStack.EMPTY);
		check(food(box).getStackInSlot(0).getCount() == 5, "upgrade: the result shares no stack with the source");
		// a smaller result that would lose food is refused
		LunchboxUpgradeRecipe down = new LunchboxUpgradeRecipe(id, Ingredient.of(iron), Ingredient.of(Items.STICK), new ItemStack(bag));
		check(!down.matches(new SimpleContainer(packed(iron), new ItemStack(Items.STICK)), null), "a box whose food does not fit the result is refused");
		check(down.matches(new SimpleContainer(new ItemStack(iron), new ItemStack(Items.STICK)), null), "an empty one is taken");

		// shaped: copper -> iron in the grid
		NonNullList<Ingredient> row = NonNullList.of(Ingredient.EMPTY, Ingredient.of(Items.IRON_INGOT), Ingredient.of(copper), Ingredient.of(Items.IRON_INGOT, Items.BUNDLE));
		LunchboxShapedRecipe shaped = new LunchboxShapedRecipe(new ShapedRecipe(id, "", 3, 1, row, new ItemStack(iron)));
		CraftingContainer g = grid(new ItemStack(Items.IRON_INGOT), packed(copper), new ItemStack(Items.IRON_INGOT));
		check(shaped.matches(g, null), "shaped upgrade matches");
		keeps(shaped.assemble(g), 14, 8, "shaped upgrade");
		ItemStack bundle = new ItemStack(Items.BUNDLE);
		check(shaped.matches(grid(new ItemStack(Items.IRON_INGOT), packed(copper), bundle), null), "an empty bundle is taken");
		ListTag in = new ListTag();
		in.add(new ItemStack(Items.DIAMOND).save(new CompoundTag()));
		bundle.getOrCreateTag().put("Items", in);
		check(!shaped.matches(grid(new ItemStack(Items.IRON_INGOT), packed(copper), bundle), null), "a bundle with items in it is refused");

		// skin
		LunchboxSkinRecipe skin = new LunchboxSkinRecipe(id);
		ItemStack dyed = Lunchboxes.withColor(packed(iron), 0x00FF00);
		out = skin.assemble(new SimpleContainer(dyed, new ItemStack(basket)));
		check(skin.matches(new SimpleContainer(dyed, new ItemStack(basket)), null), "a berry basket is a skin");
		keeps(out, 14, 13, "skin");
		check(out.is(iron) && Lunchboxes.SKINS.get(3).equals(Lunchboxes.getSkin(out)) && Lunchboxes.getColor(out) == 0x00FF00, "skin set, box and dye kept");
		check(!skin.matches(new SimpleContainer(out, new ItemStack(basket)), null), "the same skin twice is refused");
		check(skin.matches(new SimpleContainer(new ItemStack(iron), new ItemStack(copper)), null), "an empty lower box is a skin");
		check(!skin.matches(new SimpleContainer(new ItemStack(iron), packed(copper)), null), "a lower box with food in it is refused");
		check(!skin.matches(new SimpleContainer(new ItemStack(copper), new ItemStack(iron)), null)
				&& !skin.matches(new SimpleContainer(new ItemStack(iron), new ItemStack(iron)), null), "a box of the same or a higher tier is refused");
		check(!skin.matches(new SimpleContainer(new ItemStack(iron), new ItemStack(Items.DIRT)), null), "any other item is refused");

		// dye
		LunchboxDyeRecipe dye = new LunchboxDyeRecipe(id);
		g = grid(new ItemStack(Items.RED_DYE), packed(copper), new ItemStack(Items.BLUE_DYE));
		check(dye.matches(g, null), "box and dyes match");
		out = dye.assemble(g);
		keeps(out, 9, 8, "dye");
		check(out.is(copper) && Lunchboxes.isDyed(out), "dyed");
		CraftingContainer black = grid(packed(copper), new ItemStack(Items.BLACK_DYE));
		int one = Lunchboxes.getColor(dye.assemble(black));
		check(one >= 0 && one <= 0xFFFFFF && Lunchboxes.getColor(dye.assemble(grid(Lunchboxes.withColor(packed(copper), 0), new ItemStack(Items.WHITE_DYE)))) >= 0,
				"black and white give a color in range");
		check(!dye.matches(grid(packed(copper), packed(iron), new ItemStack(Items.RED_DYE)), null) && !dye.matches(grid(packed(copper)), null)
				&& !dye.matches(grid(packed(copper), new ItemStack(Items.RED_DYE), new ItemStack(Items.STICK)), null), "two boxes, no dye or another item: refused");
		check(!dye.matches(grid(Lunchboxes.withSkin(packed(copper), Lunchboxes.SKINS.get(3)), new ItemStack(Items.RED_DYE)), null), "a box that looks like a basket takes no dye");

		// soap: dye first, then the skin
		LunchboxSoapRecipe wash = new LunchboxSoapRecipe(id);
		ItemStack both = Lunchboxes.withSkin(Lunchboxes.withColor(packed(iron), 0xABCDEF), Lunchboxes.LUNCHBOX);
		g = grid(both, new ItemStack(soap));
		check(wash.matches(g, null), "soap matches a dyed box");
		out = wash.assemble(g);
		keeps(out, 14, 13, "soap on dye");
		check(!Lunchboxes.isDyed(out) && Lunchboxes.LUNCHBOX.equals(Lunchboxes.getSkin(out)), "soap takes the dye, the skin stays");
		out = wash.assemble(grid(out, new ItemStack(soap)));
		keeps(out, 14, 13, "soap on skin");
		check(Lunchboxes.getSkin(out) == null, "the next soap takes the skin");
		check(!wash.matches(grid(out, new ItemStack(soap)), null) && !wash.matches(grid(both, new ItemStack(soap), new ItemStack(soap)), null)
				&& !wash.matches(grid(both), null), "a plain box, two soaps or no soap: refused");
		ItemStack plain = Lunchboxes.withoutSkin(Lunchboxes.withoutColor(Lunchboxes.withSkin(Lunchboxes.withColor(new ItemStack(iron), 1), Lunchboxes.LUNCHBAG)));
		check(!plain.hasTag(), "an empty tag is dropped, so clean boxes stay equal");

		order(copper, iron);
		next(copper);
		sync(bag, copper, iron, netherite);
		creativeMenu(register(new ResourceLocation("test", "lunchbox"), new SyncedBox()));

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}

	/** Eats once in loop order as the box's finishUsingItem does, and gives the slot. */
	static int eat(ItemStack box) {
		int slot = LunchboxOrder.nextInLoop(box, food(box));
		if (slot >= 0) {
			box.getOrCreateTag().putInt(LunchboxOrder.TAG_LAST, slot);
			food(box).extractItem(slot, 1, false);
		}
		LunchboxOrder.afterMeal(box, food(box), false, RANDOM);
		return slot;
	}

	/** The eating order (kitchen #43): slot by slot with a wrap-around, over empty slots and removed food. */
	static void order(Item copper, Item iron) {
		ItemStack box = new ItemStack(copper), fresh = new ItemStack(copper);
		check(LunchboxOrder.of(box) == LunchboxOrder.LOOP && LunchboxOrder.nextInLoop(box, food(box)) == -1, "an empty box loops and has no next slot");
		eat(box);
		check(!box.hasTag(), "asking an empty box writes nothing");
		food(box).setStackInSlot(1, new ItemStack(Items.APPLE, 2));
		food(box).setStackInSlot(4, new ItemStack(Items.BREAD, 2));
		food(box).setStackInSlot(8, new ItemStack(Items.CARROT, 1));
		check(!box.hasTag(), "filling a box writes no tag");
		check(eat(box) == 1 && eat(box) == 4 && eat(box) == 8, "slots in turn, empty ones skipped");
		check(eat(box) == 1, "back to the first filled slot after the last");
		food(box).setStackInSlot(4, ItemStack.EMPTY);
		check(eat(box) == -1 && !box.hasTag(), "removed food is skipped, and an eaten-up box has no tag left");
		check(ItemStack.isSameItemSameTags(box, fresh), "an eaten-up box compares like a new one");

		food(box).setStackInSlot(3, new ItemStack(Items.APPLE, 3));
		check(eat(box) == 3 && eat(box) == 3, "a single filled slot feeds every time");
		food(box).setStackInSlot(2, new ItemStack(Items.BREAD));
		food(box).setStackInSlot(5, new ItemStack(Items.CARROT));
		check(eat(box) == 5, "food added behind the last slot comes next");
		box.getOrCreateTag().putInt(LunchboxOrder.TAG_LAST, 13);
		check(LunchboxOrder.nextInLoop(box, food(box)) == 2 || LunchboxOrder.nextInLoop(box, food(box)) == 3, "a slot past the box's end wraps");
		food(box).setStackInSlot(0, new ItemStack(Items.STICK));
		check(LunchboxOrder.after(food(box), 8) != 0, "a slot that is not food is skipped");

		ItemStack larger = Lunchboxes.upgraded(box, new ItemStack(iron));
		check(larger.getTag() != null && larger.getTag().getInt(LunchboxOrder.TAG_LAST) == 13, "an upgrade keeps the place");

		check(LunchboxOrder.set(box, LunchboxOrder.RANDOM.ordinal()) && LunchboxOrder.of(box) == LunchboxOrder.RANDOM
				&& !box.getTag().contains(LunchboxOrder.TAG_LAST), "random order is set and forgets the place");
		check(LunchboxOrder.set(box, LunchboxOrder.BEST.ordinal()) && LunchboxOrder.of(box) == LunchboxOrder.BEST, "best order is set");
		check(!LunchboxOrder.set(box, 3) && !LunchboxOrder.set(box, -1) && LunchboxOrder.of(box) == LunchboxOrder.BEST, "other button ids change nothing");
		check(LunchboxOrder.set(box, 0) && LunchboxOrder.of(box) == LunchboxOrder.LOOP && !box.hasTag(), "back to slot by slot leaves no tag");
		check(!LunchboxOrder.set(new ItemStack(Items.APPLE), 1), "only a lunchbox takes an order");
		check(LunchboxOrder.LOOP.next().next().next() == LunchboxOrder.LOOP, "the button goes around");

		java.util.Set<Integer> seen = new java.util.HashSet<>();
		for (int roll = 0; roll < 12; roll++) seen.add(LunchboxOrder.random(food(packed(copper)), roll));
		check(seen.equals(java.util.Set.of(0, 8)), "random picks filled slots only: " + seen);
		check(LunchboxOrder.random(food(new ItemStack(copper)), 5) == -1, "random in an empty box picks nothing");
		check(LunchboxOrder.random(food(packed(copper)), -3) >= 0 && LunchboxOrder.random(food(packed(copper)), Integer.MIN_VALUE) >= 0, "a negative seed picks too");
	}

	/** Diversity a food adds in these tests: the carrot most, bread and apple the same but for a rounding error. */
	static double gain(ItemStack food) {
		return food.is(Items.CARROT) ? 2 : food.is(Items.APPLE) ? 1 + 1.0E-13 : 1;
	}

	/** One meal as LunchboxOrderMixin runs it on one side; the food eaten. */
	static Item meal(ItemStack box, boolean client) {
		int slot = LunchboxOrder.eatFrom(box, food(box), LunchboxRecipesTest::gain);
		Item eaten = slot < 0 ? Items.AIR : food(box).extractItem(slot, 1, false).getItem();
		LunchboxOrder.afterMeal(box, food(box), client, RANDOM);
		return eaten;
	}

	static Item named(ItemStack box) {
		int slot = LunchboxOrder.next(box, food(box), LunchboxRecipesTest::gain);
		return slot < 0 ? Items.AIR : food(box).getStackInSlot(slot).getItem();
	}

	/** What the client gets for a stack: through a packet's bytes, as FriendlyByteBuf.writeItem and readItem do. */
	static ItemStack sent(ItemStack box) {
		FriendlyByteBuf buf = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
		buf.writeNbt(LunchboxSync.write(box));
		ItemStack out = new ItemStack(box.getItem(), box.getCount());
		LunchboxSync.read(out, buf.readNbt());
		return out;
	}

	/** The food named is the food eaten, on both sides, in every order; the seed is the server's (B118). */
	static void next(Item copper) {
		for (LunchboxOrder order : LunchboxOrder.values()) {
			ItemStack server = new ItemStack(copper);
			food(server).setStackInSlot(1, new ItemStack(Items.APPLE, 4));
			food(server).setStackInSlot(4, new ItemStack(Items.BREAD, 4));
			food(server).setStackInSlot(6, new ItemStack(Items.CARROT, 4));
			LunchboxOrder.set(server, order.ordinal());
			// a box set to random before it had a seed, then one with it
			boolean same = true, agree = true;
			int meals = 0;
			java.util.Set<Item> kinds = new java.util.HashSet<>();
			while (named(server) != Items.AIR && meals < 50) {
				ItemStack client = sent(server);
				Item shown = named(client);
				same &= shown == named(server);
				Item server1 = meal(server, false);
				agree &= shown == server1 && meal(client, true) == server1;
				kinds.add(server1);
				for (int i = 0; i < 9; i++) agree &= food(client).getStackInSlot(i).getCount() == food(server).getStackInSlot(i).getCount();
				meals++;
			}
			check(same && agree, order + ": the client names the food both sides eat");
			check(meals == 12 && kinds.size() == 3, order + ": 12 foods make 12 meals, none lost or doubled: " + meals);
			LunchboxOrder.set(server, 0);
			check(!server.hasTag(), order + ": the eaten-up box has no tag but its order");
		}
		ItemStack box = packed(copper);
		box.setTag(null);
		LunchboxOrder.set(box, 1);
		check(!box.getTag().contains(LunchboxOrder.TAG_SEED), "the button alone writes no seed (the client's half)");
		LunchboxOrder.settle(box, food(box), RANDOM);
		check(box.getTag().contains(LunchboxOrder.TAG_SEED), "the server gives a random box with food a seed");
		int seed = box.getTag().getInt(LunchboxOrder.TAG_SEED);
		LunchboxOrder.settle(box, food(box), RANDOM);
		check(box.getTag().getInt(LunchboxOrder.TAG_SEED) == seed, "closing the box keeps the seed");
		LunchboxOrder.set(box, 2);
		check(!box.getTag().contains(LunchboxOrder.TAG_SEED), "another order drops the seed");
		LunchboxOrder.set(box, 1);
		LunchboxOrder.settle(box, food(box), RANDOM);
		for (int i = 0; i < 9; i++) food(box).setStackInSlot(i, ItemStack.EMPTY);
		LunchboxOrder.settle(box, food(box), RANDOM);
		ItemStack plain = new ItemStack(copper);
		LunchboxOrder.set(plain, 1);
		check(ItemStack.matches(box, plain), "a box emptied by hand drops the seed and compares like a new random one");
		ItemStack tie = new ItemStack(copper);
		food(tie).setStackInSlot(0, new ItemStack(Items.BREAD));
		food(tie).setStackInSlot(1, new ItemStack(Items.APPLE));
		check(LunchboxOrder.best(food(tie), LunchboxRecipesTest::gain) == 0, "best: a rounding error is a tie, the first slot wins");
		check(LunchboxOrder.best(food(tie), s -> s.is(Items.APPLE) ? -1 : -2) == 1, "best picks among foods that add nothing");
	}

	/** A lunchbox with what LunchboxSyncMixin adds in game. */
	static final class SyncedBox extends FoodContainerItem {
		SyncedBox() {
			super(9, "lunchbox");
		}

		@Override
		public CompoundTag getShareTag(ItemStack stack) {
			return LunchboxSync.write(stack);
		}

		@Override
		public void readShareTag(ItemStack stack, CompoundTag tag) {
			LunchboxSync.read(stack, tag);
		}
	}

	/** LB-25: a box the client puts down in the creative menu, through Minecraft's own packet and byte code. */
	static void creativeMenu(Item item) {
		ItemStack server = packed(item);
		LunchboxOrder.set(server, LunchboxOrder.RANDOM.ordinal());
		server.getOrCreateTag().putInt(LunchboxOrder.TAG_SEED, 7);
		FriendlyByteBuf buf = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
		ItemStack client = buf.writeItem(server).readItem();
		check(ItemStack.matches(server, client), "creative menu: the client holds the whole box");

		new ServerboundSetCreativeModeSlotPacket(36, client).write(buf);
		ItemStack plain = new ServerboundSetCreativeModeSlotPacket(buf).getItem();
		check(Lunchboxes.isEmpty(plain) && plain.getTag().equals(server.getTag()), "creative menu: the plain packet has the tag and no food (the cause)");

		// the packet's own call with the flag LunchboxCreativePacketMixin gives it
		ItemStack back = buf.writeItemStack(client, LunchboxSync.carries(client)).readItem();
		check(ItemStack.matches(server, back), "creative menu: food, name, order and seed come back, nothing doubled");
		keeps(back, 9, 8, "creative menu");
		check(!back.save(new CompoundTag()).toString().contains(LunchboxSync.TAG_FOOD), "creative menu: the packet key stays on no stack");
		check(!LunchboxSync.carries(new ItemStack(Items.BREAD)) && !LunchboxSync.carries(new ItemStack(Items.SHULKER_BOX))
				&& !LunchboxSync.carries(ItemStack.EMPTY), "creative menu: other items are sent as before");
	}

	/** The food travels with the stack's packet and leaves no trace on a stack (B118). */
	static void sync(Item... boxes) {
		for (Item item : boxes) {
			ItemStack box = packed(item);
			CompoundTag tag = box.getTag().copy(), saved = box.save(new CompoundTag());
			ItemStack client = sent(box);
			keeps(client, Lunchboxes.slots(box), Lunchboxes.slots(box) - 1, "sent " + item);
			check(ItemStack.matches(box, client), item + ": the client's box compares equal (container click)");
			check(box.getTag().equals(tag) && box.save(new CompoundTag()).equals(saved), item + ": the server's box and its save are unchanged");
			check(!client.save(new CompoundTag()).toString().contains(LunchboxSync.TAG_FOOD), item + ": the packet key stays on no stack");
			food(client).setStackInSlot(0, ItemStack.EMPTY);
			check(food(box).getStackInSlot(0).getCount() == 5, item + ": the two boxes share no stack");
		}
		ItemStack box = new ItemStack(boxes[1]);
		check(LunchboxSync.write(box) == null && !sent(box).hasTag(), "an empty box sends nothing");
		food(box).setStackInSlot(0, new ItemStack(Items.BREAD));
		check(!box.hasTag() && !sent(box).hasTag() && ItemStack.matches(box, sent(box)), "a box with food and no tag gets none");
		CompoundTag big = LunchboxSync.write(box);
		big.getCompound(LunchboxSync.TAG_FOOD).putInt("Size", 1 << 30);
		ItemStack read = new ItemStack(boxes[1]);
		LunchboxSync.read(read, big);
		check(food(read).getSlots() == 9 && food(read).getStackInSlot(0).is(Items.BREAD), "a sender cannot make a box larger");
		LunchboxSync.read(read, null);
		check(!read.hasTag(), "no tag reads as no tag");
	}
}
