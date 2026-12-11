// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature.coldsweat;

import java.util.List;

import com.SaintAlfonzo.creativeelements.temperature.BodyTemperature;
import com.SaintAlfonzo.creativeelements.temperature.HeatRules;
import com.SaintAlfonzo.creativeelements.temperature.TempScale;
import com.SaintAlfonzo.creativeelements.temperature.Wetness;
import com.SaintAlfonzo.creativeelements.temperature.WorldTemperature;
import com.momosoftworks.coldsweat.util.registries.ModItems;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Supercooled water (plan_cold_sweat.md 11.7; row temperature #88, CS-141). A filled waterskin whose water is below
 * freezing (0 C) shows the Supercooled tooltip. A waterskin left in a Cooking for Blockheads fridge becomes
 * supercooled: opening the fridge stamps the skins inside, and a skin stamped at least {@link #FRIDGE_TICKS} before
 * the next opening is cooled to {@link #FRIDGE_WATER}; a skin back in a player's inventory loses its stamp. Drinking
 * or pouring a supercooled skin gives Frost (Frostbitten Backport's Freezing) for 10 s and soaks the player with
 * freezing water; Frost is negated (not given, or taken off) while the body is warm or above.
 */
public final class Supercooled {

	private Supercooled() {}

	static final String STAMP = "creativeelements:fridge_since", FROST = "creativeelements:supercooled_frost";
	static final long FRIDGE_TICKS = 6000;
	/** The water a fridge leaves in a skin: the middle of cold (about -6 C). */
	static final double FRIDGE_WATER = 17.5;
	static final int FROST_TICKS = 200;
	private static final ResourceLocation FRIDGE = new ResourceLocation("cookingforblockheads", "fridge");
	private static final ResourceLocation FREEZING = new ResourceLocation("frostbittenbackport", "freezing");

	static void register() {
		MinecraftForge.EVENT_BUS.addListener(Supercooled::onFinish);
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
		lines.add(Math.min(1, lines.size()), Component.translatable("tooltip.creativeelements.supercooled")
				.withStyle(ChatFormatting.AQUA));
	}

	/** Drink or pour: Frost and a freezing soak (registered after WaterskinBridge's, so this soak is the last). */
	private static void onFinish(LivingEntityUseItemEvent.Finish event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || !WorldTemperature.enabled()) return;
		if (!supercooled(event.getItem())) return;
		Wetness.soak(player, 1, TempScale.center(TempScale.Level.FREEZING, WorldTemperature.params()));
		if (warm(player)) return;
		MobEffect frost = ForgeRegistries.MOB_EFFECTS.getValue(FREEZING);
		if (frost == null) return;
		player.addEffect(new MobEffectInstance(frost, FROST_TICKS, 0, false, true, true));
		player.getPersistentData().putLong(FROST, player.level.getGameTime() + FROST_TICKS);
	}

	private static boolean warm(ServerPlayer player) {
		return BodyTemperature.get(player) >= WorldTemperature.params().edges[3];
	}

	/** Opening a fridge: stamp the skins inside, cool those stamped long enough ago. */
	private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		if (event.getLevel().isClientSide || !WorldTemperature.enabled()) return;
		if (!FRIDGE.equals(ForgeRegistries.BLOCKS.getKey(event.getLevel().getBlockState(event.getPos()).getBlock()))) return;
		BlockEntity be = event.getLevel().getBlockEntity(event.getPos());
		if (be == null) return;
		IItemHandler items = be.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
		if (!(items instanceof IItemHandlerModifiable mod)) return;
		long now = event.getLevel().getGameTime();
		for (int i = 0; i < mod.getSlots(); i++) {
			ItemStack s = mod.getStackInSlot(i);
			if (!s.is(ModItems.FILLED_WATERSKIN)) continue;
			ItemStack c = s.copy();
			CompoundTag tag = c.getOrCreateTag();
			if (!tag.contains(STAMP)) tag.putLong(STAMP, now);
			else if (now - tag.getLong(STAMP) >= FRIDGE_TICKS && !supercooled(c)) {
				tag.putDouble("Temperature", HeatRules.skinColdSweat(FRIDGE_WATER));
				tag.putBoolean(WaterskinBridge.MARK, true);
			} else continue;
			mod.setStackInSlot(i, c);
		}
	}

	/** Once a second: stamps off carried skins; Frost off at warm or above. */
	private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.tickCount % 20 != 7) return;
		var inv = player.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack s = inv.getItem(i);
			if (s.is(ModItems.FILLED_WATERSKIN) && s.getTag() != null && s.getTag().contains(STAMP)) {
				s.getTag().remove(STAMP);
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
