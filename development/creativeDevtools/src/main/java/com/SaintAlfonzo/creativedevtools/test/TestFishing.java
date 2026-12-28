// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.test;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * {@code fishroll N X Y Z as=NAME [held=ROD] [detail]} (SQ-FP-03): N catches of a player's rod with the hook in the water at
 * X Y Z, as {@link FishingHook#retrieve} makes one: the fishing table with the hook (its real open-water check), the rod, the
 * rod's Luck of the Sea plus the player's luck, then Forge's ItemFishedEvent. No cast, no bite, no minigame screen, no
 * rod damage; nothing stays in the world. {@code items} is what the table gave, {@code extra} what the event's listeners
 * dropped beside it (Book Fishing's books).
 */
final class TestFishing {

	private static final Field OPEN = ObfuscationReflectionHelper.findField(FishingHook.class, "f_37093_"); // openWater
	private static final Method CHECK = ObfuscationReflectionHelper.findMethod(FishingHook.class, "m_37158_", BlockPos.class); // calculateOpenWater

	/** While a roll runs: the items joining the level (kept out of it). Server thread. */
	private static Tally extra;
	private static boolean listening;

	private static final class Tally {
		final Map<String, Integer> items = new TreeMap<>(), levels = new TreeMap<>(), enchants = new TreeMap<>();
		int enchanted;

		void add(ItemStack st) {
			items.merge(TestCtx.key(st.getItem()), st.getCount(), Integer::sum);
			ListTag list = st.getItem() instanceof EnchantedBookItem ? EnchantedBookItem.getEnchantments(st) : st.getEnchantmentTags();
			if (list.isEmpty()) return;
			enchanted++;
			for (Tag t : list) {
				CompoundTag e = (CompoundTag) t;
				levels.merge(String.valueOf(e.getInt("lvl")), 1, Integer::sum);
				enchants.merge(e.getString("id") + "@" + e.getInt("lvl"), 1, Integer::sum);
			}
		}
	}

	private TestFishing() {
	}

	static final class Verbs {
		static void register() {
			TestCommand.add("fishroll", c -> fishroll(c), "detail");
		}
	}

	private static void fishroll(TestCtx c) throws Exception {
		int n = c.args.integer("n");
		ServerLevel level = c.level();
		BlockPos water = c.pos("hook");
		c.args.end();
		c.args.checkOpts("dim", "as", "held", "detail");
		if (n < 1 || n > 20_000) throw new TestArgs.Bad("n out of range 1..20000");
		TestCtx.loaded(level, water);
		ServerPlayer p = c.actor(level, water);
		ItemStack rod = p.getMainHandItem();
		if (!rod.canPerformAction(ToolActions.FISHING_ROD_CAST)) throw new TestArgs.Bad("no fishing rod in the main hand: " + TestCtx.describe(rod));
		int bonus = EnchantmentHelper.getFishingLuckBonus(rod);
		if (!listening) {
			listening = true;
			MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, TestFishing::onJoin);
		}
		LootTable table = c.server.getLootTables().get(BuiltInLootTables.FISHING);
		Tally caught = new Tally(), books = new Tally();
		int canceled = 0;
		FishingHook before = p.fishing;
		FishingHook hook = new FishingHook(p, level, bonus, EnchantmentHelper.getFishingSpeedBonus(rod));
		boolean open;
		try {
			hook.moveTo(Vec3.atCenterOf(water));
			open = (Boolean) CHECK.invoke(hook, water);
			OPEN.setBoolean(hook, open);
			extra = books;
			for (int i = 0; i < n; i++) {
				LootContext ctx = new LootContext.Builder(level).withParameter(LootContextParams.ORIGIN, hook.position())
						.withParameter(LootContextParams.TOOL, rod).withParameter(LootContextParams.THIS_ENTITY, hook)
						.withParameter(LootContextParams.KILLER_ENTITY, p).withRandom(level.random).withLuck(bonus + p.getLuck())
						.create(LootContextParamSets.FISHING);
				List<ItemStack> got = table.getRandomItems(ctx);
				ItemFishedEvent event = new ItemFishedEvent(got, 1, hook);
				if (MinecraftForge.EVENT_BUS.post(event)) {
					canceled++;
					continue;
				}
				got.forEach(caught::add);
			}
		} finally {
			extra = null;
			hook.discard();
			p.fishing = before;
		}
		c.emit(c.line().kv("who", TestCtx.who(p)).kv("rolls", n).kv("luck", bonus + p.getLuck()).kv("open_water", open).kv("canceled", canceled)
				.kv("caught_enchanted", caught.enchanted).map("items", caught.items));
		c.emit(c.line().kv("part", "extra").kv("enchanted", books.enchanted).map("items", books.items).map("levels", books.levels));
		if (c.args.flag("detail")) c.emit(c.line().kv("part", "enchants").map("caught", caught.enchants).map("extra", books.enchants));
	}

	private static void onJoin(EntityJoinLevelEvent event) {
		if (extra == null || !(event.getEntity() instanceof ItemEntity item) || event.getLevel().isClientSide()) return;
		extra.add(item.getItem());
		event.setCanceled(true);
	}
}
