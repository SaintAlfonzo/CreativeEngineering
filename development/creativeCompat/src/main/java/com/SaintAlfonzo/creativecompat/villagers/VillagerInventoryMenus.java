// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.villagers;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.SaintAlfonzo.creativecompat.compat.VillagerClothes;
import forge.net.mca.entity.VillagerEntityMCA;
import forge.net.mca.entity.ZombieVillagerEntityMCA;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The MCA villager inventory (mob-and-block-tweaks #11): its menu type, opening it from MCA's Inventory button
 * (mixin/McaVillagerAccessMixin), the clothing sync and a zombie villager's clothing at death. Registered with MCA only.
 */
public final class VillagerInventoryMenus {

	private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, CreativeCompat.MOD_ID);
	public static final RegistryObject<MenuType<VillagerInventoryMenu>> TYPE =
			MENUS.register("villager_inventory", () -> IForgeMenuType.create(VillagerInventoryMenu::client));

	private VillagerInventoryMenus() {
	}

	public static void register(IEventBus modEventBus) {
		MENUS.register(modEventBus);
		VillagerClothesSync.register();
		MinecraftForge.EVENT_BUS.addListener(VillagerInventoryMenus::onDrops);
	}

	/** MCA's Inventory button: our screen, unless another player has this villager's open. */
	public static void open(ServerPlayer player, VillagerEntityMCA villager) {
		if (inUse(villager, player)) {
			player.displayClientMessage(Component.translatable("creativecompat.villager_inventory.busy").withStyle(ChatFormatting.GRAY), true);
			return;
		}
		NetworkHooks.openScreen(player, new SimpleMenuProvider((id, inventory, p) -> new VillagerInventoryMenu(id, inventory, villager),
				villager.getDisplayName()), buf -> buf.writeVarInt(villager.getId()));
	}

	/** Some player other than {@code except} has the villager's inventory open. */
	public static boolean inUse(Entity villager, ServerPlayer except) {
		if (villager.getServer() == null) return false;
		for (ServerPlayer p : villager.getServer().getPlayerList().getPlayers()) {
			if (p != except && p.containerMenu instanceof VillagerInventoryMenu menu && menu.shows(villager)) return true;
		}
		return false;
	}

	/** A zombie villager's clothing drops with it (a villager's: mixin/McaVillagerDropsMixin). */
	private static void onDrops(LivingDropsEvent event) {
		if (!(event.getEntity() instanceof ZombieVillagerEntityMCA zombie) || zombie.level.isClientSide) return;
		VillagerClothes.dropClothes(zombie, stack -> event.getDrops().add(new ItemEntity(zombie.level, zombie.getX(), zombie.getY(), zombie.getZ(), stack)));
	}
}
