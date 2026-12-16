// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.coldsweat;

import java.util.List;

import com.SaintAlfonzo.creativeatmosphere.temperature.BlockHeat;
import com.SaintAlfonzo.creativeatmosphere.temperature.BodyTemperature;
import com.SaintAlfonzo.creativeatmosphere.temperature.HeatParams;
import com.SaintAlfonzo.creativeatmosphere.temperature.HeatRules;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale;
import com.SaintAlfonzo.creativeatmosphere.temperature.Wetness;
import com.SaintAlfonzo.creativeatmosphere.temperature.WorldTemperature;
import com.momosoftworks.coldsweat.util.registries.ModItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Supercooled water (plan_cold_sweat.md 11.2, 11.7; row temperature #88, CS-141). A filled waterskin whose water is
 * below freezing (0 C) shows the Supercooled tooltip. A Cooking for Blockheads fridge cools waterskins to
 * [temperature.water] fridgeWater (30, chilly: not freezing): opening or closing the fridge stamps each new skin with
 * its water, the day time it went in and the cool rate; at every opening or closing the skins get the water the fixed
 * updates since entry left (fridgeUpdatesPerDay, fridgeCoolPerUpdate; hotter water takes longer). A skin back in a
 * player's inventory loses its stamp. Drinking or pouring a supercooled skin gives Frost (Frostbitten Backport's
 * Freezing) for 10 s and soaks the player with freezing water; Frost is negated (not given, or taken off) while the
 * body is warm or above, read before the drink moves it (r1211 CSW-88: the drink had already cooled a warm body).
 */
public final class Supercooled {

	private Supercooled() {}

	static final String STAMP = "creativeatmosphere:fridge", FROST = "creativeatmosphere:supercooled_frost",
			LAST_FRIDGE = "creativeatmosphere:last_fridge";
	/** The stamp before CS-141 (a long): skins carrying it are stamped anew. */
	static final String OLD_STAMP = "creativeatmosphere:fridge_since";
	static final int FROST_TICKS = 200;
	private static final ResourceLocation FRIDGE = new ResourceLocation("cookingforblockheads", "fridge");
	private static final ResourceLocation FREEZING = new ResourceLocation("frostbittenbackport", "freezing");

	static void register() {
		// Frost reads the body before WaterskinBridge's drink moves it (HIGHEST); the soak stays last (normal order)
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Supercooled::onFinishFrost);
		MinecraftForge.EVENT_BUS.addListener(Supercooled::onFinish);
		MinecraftForge.EVENT_BUS.addListener(Supercooled::onContainerClose);
		MinecraftForge.EVENT_BUS.addListener(Supercooled::onRightClickBlock);
		MinecraftForge.EVENT_BUS.addListener(Supercooled::onPlayerTick);
	}

	/** Water below 0 C on the pack scale. */
	public static boolean supercooled(ItemStack skin) {
		if (!skin.is(ModItems.FILLED_WATERSKIN) || skin.getTag() == null) return false;
		return HeatRules.supercooled(WaterskinBridge.water(skin), WorldTemperature.params());
	}

	/** Client tooltip (ItemTooltipEvent). */
	static void onTooltip(ItemTooltipEvent event) {
		if (!supercooled(event.getItemStack())) return;
		List<Component> lines = event.getToolTip();
		lines.add(Math.min(1, lines.size()), Component.translatable("tooltip.creativeatmosphere.supercooled")
				.withStyle(ChatFormatting.AQUA));
	}

	/** Drink or pour: a freezing soak (registered after WaterskinBridge's, so this soak is the last). */
	private static void onFinish(LivingEntityUseItemEvent.Finish event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || !WorldTemperature.enabled()) return;
		if (!supercooled(event.getItem())) return;
		Wetness.soak(player, 1, TempScale.center(TempScale.Level.FREEZING, WorldTemperature.params()));
	}

	/** Drink or pour: Frost unless the body is warm or above before the drink. */
	private static void onFinishFrost(LivingEntityUseItemEvent.Finish event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || !WorldTemperature.enabled()) return;
		if (!supercooled(event.getItem())) return;
		if (warm(player)) return;
		MobEffect frost = ForgeRegistries.MOB_EFFECTS.getValue(FREEZING);
		if (frost == null) return;
		player.addEffect(new MobEffectInstance(frost, FROST_TICKS, 0, false, true, true));
		player.getPersistentData().putLong(FROST, player.level.getGameTime() + FROST_TICKS);
	}

	private static boolean warm(ServerPlayer player) {
		return BodyTemperature.get(player) >= WorldTemperature.params().edges[3];
	}

	/** Opening a fridge: cool and stamp the skins inside, and remember the fridge for the closing. */
	private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		if (event.getLevel().isClientSide || !WorldTemperature.enabled()) return;
		if (!FRIDGE.equals(ForgeRegistries.BLOCKS.getKey(event.getLevel().getBlockState(event.getPos()).getBlock()))) return;
		event.getEntity().getPersistentData().putLong(LAST_FRIDGE, event.getPos().asLong());
		coolFridge(event.getLevel(), event.getPos());
	}

	/** Closing a container: when it was the fridge opened last, stamp the skins just put in. */
	private static void onContainerClose(PlayerContainerEvent.Close event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || !WorldTemperature.enabled()) return;
		CompoundTag d = player.getPersistentData();
		if (!d.contains(LAST_FRIDGE)) return;
		BlockPos pos = BlockPos.of(d.getLong(LAST_FRIDGE));
		d.remove(LAST_FRIDGE);
		if (!player.level.isLoaded(pos)) return;
		if (!FRIDGE.equals(ForgeRegistries.BLOCKS.getKey(player.level.getBlockState(pos).getBlock()))) return;
		coolFridge(player.level, pos);
	}

	/** Each skin in the fridge: stamped on entry (water, day time, rate), then given the water the updates since left. */
	private static void coolFridge(Level level, BlockPos pos) {
		BlockEntity be = level.getBlockEntity(pos);
		if (be == null) return;
		IItemHandler items = be.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
		if (!(items instanceof IItemHandlerModifiable mod)) return;
		HeatParams h = BlockHeat.heat();
		long now = level.getDayTime();
		for (int i = 0; i < mod.getSlots(); i++) {
			ItemStack s = mod.getStackInSlot(i);
			if (!s.is(ModItems.FILLED_WATERSKIN)) continue;
			ItemStack c = s.copy();
			com.SaintAlfonzo.creativeatmosphere.OldKeys.tag(c);
			CompoundTag tag = c.getOrCreateTag();
			tag.remove(OLD_STAMP);
			if (!tag.contains(STAMP, Tag.TAG_COMPOUND)) {
				CompoundTag st = new CompoundTag();
				st.putDouble("water", WaterskinBridge.water(c));
				st.putLong("since", now);
				st.putDouble("rate", h.fridgeCoolPerUpdate);
				tag.put(STAMP, st);
			} else {
				CompoundTag st = tag.getCompound(STAMP);
				double entry = st.getDouble("water");
				long n = HeatRules.fridgeUpdates(st.getLong("since"), now, h.fridgeUpdatesPerDay);
				double w = HeatRules.fridgeWater(entry, n, st.getDouble("rate"), h.fridgeWater);
				if (Math.abs(w - WaterskinBridge.water(c)) < 1e-6) continue;
				tag.putDouble("Temperature", HeatRules.skinColdSweat(w));
				tag.putBoolean(WaterskinBridge.MARK, true);
			}
			mod.setStackInSlot(i, c);
		}
	}

	/** Once a second: stamps off carried skins; Frost off at warm or above. */
	private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.tickCount % 20 != 7) return;
		var inv = player.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack s = inv.getItem(i);
			if (s.is(ModItems.FILLED_WATERSKIN) && com.SaintAlfonzo.creativeatmosphere.OldKeys.tag(s) != null && (s.getTag().contains(STAMP) || s.getTag().contains(OLD_STAMP))) {
				s.getTag().remove(STAMP);
				s.getTag().remove(OLD_STAMP);
			}
		}
		CompoundTag d = player.getPersistentData();
		if (!d.contains(FROST)) return;
		if (player.level.getGameTime() > d.getLong(FROST)) {
			d.remove(FROST);
			return;
		}
		if (warm(player)) {
			MobEffect frost = ForgeRegistries.MOB_EFFECTS.getValue(FREEZING);
			if (frost != null) player.removeEffect(frost);
			d.remove(FROST);
		}
	}
}
