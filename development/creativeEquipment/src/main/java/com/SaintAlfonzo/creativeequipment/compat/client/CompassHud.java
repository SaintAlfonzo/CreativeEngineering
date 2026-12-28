// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat.client;

import com.SaintAlfonzo.creativeequipment.CEQConfig;
import com.SaintAlfonzo.creativeequipment.compat.CompassHudRules;
import com.SaintAlfonzo.creativeequipment.compat.PackSlotRules;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * The compass worn in the compass slot, beside the hotbar, with the distance to what it points at above it
 * (creative-compat-publish #52; place and text in {@link CompassHudRules}). No distance while it points at nothing: a
 * spinning compass, a search not finished, or a Nature's or Explorer's Compass whose coordinates are hidden in its
 * config. Only loaded with Curios.
 */
public final class CompassHud {

	private CompassHud() {
	}

	/** CompassState.FOUND in both Nature's Compass and Explorer's Compass, which use the same NBT keys. */
	private static final int FOUND = 2;
	private static final int TEXT_COLOR = 0xFFFFFF;

	public static void registerOverlay(RegisterGuiOverlaysEvent event) {
		event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "compass", CompassHud::render);
	}

	private static void render(ForgeGui gui, PoseStack pose, float partial, int width, int height) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.options.hideGui || player.isSpectator() || !CEQConfig.CURIOS.compass.get()) return;
		ItemStack compass = worn(player);
		if (compass.isEmpty()) return;
		int x = CompassHudRules.itemX(width, player.getMainArm() == HumanoidArm.LEFT, player.getOffhandItem().isEmpty());
		int y = CompassHudRules.itemY(height);
		mc.getItemRenderer().renderAndDecorateItem(player, compass, x, y, 0);
		BlockPos target = target(player, compass);
		if (target == null) return;
		String text = CompassHudRules.distance(target.getX() + 0.5 - player.getX(), target.getZ() + 0.5 - player.getZ());
		mc.font.drawShadow(pose, text, x + 8 - mc.font.width(text) / 2.0F, y - 10, TEXT_COLOR);
	}

	private static ItemStack worn(LocalPlayer player) {
		return CuriosApi.getCuriosHelper().getCuriosHandler(player).resolve()
				.flatMap(curios -> curios.getStacksHandler(PackSlotRules.COMPASS)).map(CompassHud::first).orElse(ItemStack.EMPTY);
	}

	private static ItemStack first(ICurioStacksHandler slots) {
		IDynamicStackHandler stacks = slots.getStacks();
		for (int i = 0; i < stacks.getSlots(); i++) {
			if (!stacks.getStackInSlot(i).isEmpty()) return stacks.getStackInSlot(i);
		}
		return ItemStack.EMPTY;
	}

	/** What the compass points at in this dimension, or null. */
	private static BlockPos target(LocalPlayer player, ItemStack compass) {
		Level level = player.level;
		CompoundTag tag = compass.getTag();
		if (compass.is(Items.RECOVERY_COMPASS)) return here(level, player.getLastDeathLocation().orElse(null));
		if (compass.is(Items.COMPASS)) {
			return here(level, CompassItem.isLodestoneCompass(compass) ? CompassItem.getLodestonePosition(tag)
					: CompassItem.getSpawnPosition(level));
		}
		if (tag != null && tag.getInt("State") == FOUND && tag.getBoolean("DisplayCoordinates") && tag.contains("FoundX")) {
			return new BlockPos(tag.getInt("FoundX"), 0, tag.getInt("FoundZ"));
		}
		return null;
	}

	private static BlockPos here(Level level, GlobalPos pos) {
		return pos != null && pos.dimension() == level.dimension() ? pos.pos() : null;
	}
}
