// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

import com.SaintAlfonzo.creativecompat.compat.CurioSlots;
import com.SaintAlfonzo.creativeequipment.CEQConfig;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import top.theillusivec4.curios.api.SlotTypeMessage;
import top.theillusivec4.curios.api.SlotTypePreset;

/**
 * Registers the pack's Curios slots: hands, eyes, mouth, feet, quiver, spyglass, compass (ids and priorities in
 * {@link PackSlotRules}; feature_writeup/curios_slots.md) through Creative Compat's {@link CurioSlots}. Curios 5.1.x
 * (1.19.2) only takes slots by IMC; the 1.20 datapack format (data/<ns>/curios/slots, curios/entities) is ignored.
 * Quiver and spyglass have 0 slots until a belt opens them ({@link PackSlots}). Icons are existing art: Supplementaries'
 * quiver slot, Advanced Peripherals' glasses slot, vanilla's boots; mouth, spyglass and compass have Curios' generic icon
 * here and a shaded item icon in the Curios screen (client/SlotShades). Only loaded when Curios is.
 */
public final class CuriosSlots {

	private CuriosSlots() {
	}

	private static final String QUIVER_ICON = "supplementaries:gui/slots/quiver";
	private static final String EYES_ICON = "advancedperipherals:item/empty_glasses_slot";
	/** Drawn darkened by client/SlotShades; its own file, so an outline can replace the item copy without a code change. */
	static final ResourceLocation MOUTH_ICON = new ResourceLocation("creativeequipment", "slot/empty_mouth_slot");
	private static final String PLAIN_ICON = "curios:slot/empty_curio_slot";

	public static void enqueue(InterModEnqueueEvent event) {
		CurioSlots.register(SlotTypePreset.HANDS.getMessageBuilder().build());
		register(PackSlotRules.EYES, PackSlotRules.EYES_PRIORITY, 1, iconOf("advancedperipherals", EYES_ICON));
		register(PackSlotRules.MOUTH, PackSlotRules.MOUTH_PRIORITY, 1, PLAIN_ICON);
		register(PackSlotRules.FEET, PackSlotRules.FEET_PRIORITY, 1, "minecraft:item/empty_armor_slot_boots");
		register(PackSlotRules.QUIVER, PackSlotRules.QUIVER_PRIORITY, 0, iconOf("supplementaries", QUIVER_ICON));
		register(PackSlotRules.SPYGLASS, PackSlotRules.SPYGLASS_PRIORITY, 0, PLAIN_ICON);
		if (CEQConfig.CURIOS.compass.get()) register(PackSlotRules.COMPASS, PackSlotRules.COMPASS_PRIORITY, 1, PLAIN_ICON);
	}

	/** The icons that no model puts on the block atlas. */
	public static List<ResourceLocation> icons() {
		return Stream.concat(Stream.of(MOUTH_ICON),
				Stream.of(iconOf("advancedperipherals", EYES_ICON), iconOf("supplementaries", QUIVER_ICON))
						.filter(icon -> !icon.equals(PLAIN_ICON)).map(ResourceLocation::new)).toList();
	}

	private static String iconOf(String mod, String icon) {
		return ModList.get().isLoaded(mod) ? icon : PLAIN_ICON;
	}

	private static void register(String id, int priority, int size, String icon) {
		CurioSlots.register(new SlotTypeMessage.Builder(id).priority(priority).size(size).icon(new ResourceLocation(icon)).build());
	}
}
