// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

import com.mojang.datafixers.util.Pair;
import java.util.Map;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import top.theillusivec4.curios.common.inventory.CurioSlot;

/**
 * A Curios slot whose empty icon is a darkened item icon (mouth, spyglass, compass: no mod has empty slot art for
 * them). It has no icon of its own; the Curios screen draws the shade behind it (compat/client/SlotShades), so an empty
 * slot never looks filled. Elsewhere (the corpse screen) the slot type's generic icon shows.
 */
public final class ShadedCurioSlot extends CurioSlot {

	/** Slot type -> the item sprite it is shaded from; existing item art in the block atlas. */
	private static final Map<String, ResourceLocation> SPRITES = Map.of(
			PackSlotRules.MOUTH, new ResourceLocation("creativedelight", "item/cob_pipe"),
			PackSlotRules.SPYGLASS, new ResourceLocation("minecraft", "item/spyglass"),
			PackSlotRules.COMPASS, new ResourceLocation("minecraft", "item/compass_16"));

	private final ResourceLocation sprite;

	private ShadedCurioSlot(Player player, IDynamicStackHandler handler, int index, String identifier, int x, int y,
			NonNullList<Boolean> renders, ResourceLocation sprite) {
		super(player, handler, index, identifier, x, y, renders);
		this.sprite = sprite;
	}

	/** The slot for a type: shaded when the type has a sprite and its mod is loaded, else Curios' own. */
	public static CurioSlot of(Player player, IDynamicStackHandler handler, int index, String identifier, int x, int y,
			NonNullList<Boolean> renders) {
		ResourceLocation sprite = SPRITES.get(identifier);
		if (sprite == null || !ModList.get().isLoaded(sprite.getNamespace()))
			return new CurioSlot(player, handler, index, identifier, x, y, renders);
		return new ShadedCurioSlot(player, handler, index, identifier, x, y, renders, sprite);
	}

	public ResourceLocation sprite() {
		return sprite;
	}

	@Override
	public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
		return null;
	}
}
