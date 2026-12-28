// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativemagic.dimension;

import com.SaintAlfonzo.creativemagic.CreativeMagic;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * The attribute {@code creativemagic:enchanting_aptitude} and the one bonus that raises it (row tnt-and-portal #44;
 * plan_scratchpad_1214 R53, R73, D102, D103): the first failed Nether portal a player lights by hand gives +5, once, kept
 * through death. Its points add to the enchantability of whatever the player puts on an enchanting table
 * ({@link #listFor}); the level costs shown there do not change.
 */
public final class EnchantingAptitude {

	private EnchantingAptitude() {}

	private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, CreativeMagic.NS);

	public static final RegistryObject<Attribute> ATTRIBUTE = ATTRIBUTES.register("enchanting_aptitude",
			() -> new RangedAttribute("attribute.name.creativemagic.enchanting_aptitude", 0.0D, 0.0D, 100.0D).setSyncable(true));

	private static final UUID BONUS_ID = UUID.fromString("5f0c1a36-9c1e-4d52-8a5b-3f3b6d0f7e44");
	private static final double BONUS = 5.0D;
	/** In {@link Player#PERSISTED_NBT_TAG}, which Forge carries over a death. */
	private static final String FLAG = "creativemagic:failed_portal_bonus";
	/** After L2 Library's own ten lines (1000 to 10000). */
	private static final int STATS_ORDER = 11000;

	public static void register(IEventBus modBus) {
		ATTRIBUTES.register(modBus);
		modBus.addListener(EnchantingAptitude::addToPlayers);
		modBus.addListener(EnchantingAptitude::addToStatsScreen);
		MinecraftForge.EVENT_BUS.addListener(EnchantingAptitude::onClone);
		MinecraftForge.EVENT_BUS.addListener(EnchantingAptitude::onLogin);
	}

	private static void addToPlayers(EntityAttributeModificationEvent event) {
		event.add(EntityType.PLAYER, ATTRIBUTE.get());
	}

	// ── the bonus ──

	/** The player's own hand lit a frame that failed. Later failures change nothing. */
	static void onFailedPortal(ServerPlayer player) {
		if (player instanceof FakePlayer) return;
		CompoundTag data = player.getPersistentData();
		CompoundTag kept = data.getCompound(Player.PERSISTED_NBT_TAG);
		if (kept.getBoolean(FLAG)) return;
		kept.putBoolean(FLAG, true);
		data.put(Player.PERSISTED_NBT_TAG, kept);
		restore(player);
	}

	private static void restore(Player player) {
		if (!player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(FLAG)) return;
		AttributeInstance aptitude = player.getAttribute(ATTRIBUTE.get());
		if (aptitude == null || aptitude.getModifier(BONUS_ID) != null) return;
		aptitude.addPermanentModifier(new AttributeModifier(BONUS_ID, "First failed portal", BONUS, AttributeModifier.Operation.ADDITION));
	}

	private static void onClone(PlayerEvent.Clone event) {
		if (event.getEntity() instanceof ServerPlayer player) restore(player);
	}

	private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) restore(player);
	}

	// ── the enchanting table ──

	private static final ThreadLocal<Integer> AT_TABLE = new ThreadLocal<>();

	/** Runs a table's enchantment pick with the player's points added ({@code EnchantmentMenuAptitudeMixin}). */
	public static <T> T listFor(Player player, Supplier<T> pick) {
		int points = player == null || player.getAttribute(ATTRIBUTE.get()) == null ? 0
				: (int) player.getAttributeValue(ATTRIBUTE.get());
		if (points <= 0) return pick.get();
		AT_TABLE.set(points);
		try {
			return pick.get();
		} finally {
			AT_TABLE.remove();
		}
	}

	/** An item's enchantability during that pick; 0 (cannot be enchanted) stays 0. */
	public static int enchantability(int own) {
		Integer points = own > 0 ? AT_TABLE.get() : null;
		return points == null ? own : own + points;
	}

	// ── the stats screen ──

	/**
	 * L2 Library's Attributes tab. The library comes inside Fruits Delight's jar, so nothing here compiles against it.
	 * Its own list is filled in common setup; client setup is later, and only the client draws the list.
	 */
	private static void addToStatsScreen(FMLClientSetupEvent event) {
		if (!ModList.get().isLoaded("l2library")) return;
		event.enqueueWork(() -> {
			try {
				Supplier<Attribute> attribute = ATTRIBUTE;
				Class.forName("dev.xkmc.l2library.base.tabs.contents.AttributeEntry")
						.getMethod("add", Supplier.class, boolean.class, int.class)
						.invoke(null, attribute, false, STATS_ORDER);
			} catch (ReflectiveOperationException | LinkageError e) {
				CreativeMagic.LOGGER.warn("[creativemagic] no Enchanting Aptitude line in the Attributes tab: {}", e.toString());
			}
		});
	}
}
