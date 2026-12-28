// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.robes;

import com.SaintAlfonzo.creativeequipment.CreativeEquipment;
import com.SaintAlfonzo.creativeequipment.mixin.ImmersiveArmorMaterialAccessor;
import immersive_armors.armorEffects.ArmorEffect;
import immersive_armors.armorEffects.DivineArmorEffect;
import immersive_armors.armorEffects.MagicProtectionArmorEffect;
import immersive_armors.item.ExtendedArmorMaterial;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.ListIterator;

/**
 * The Immersive Armors robe and Divine sets (temperature #92, #100). Only loaded with Immersive Armors. Durability and
 * enchantability are mixin/ImmersiveArmorMaterialMixin; this class swaps the set effects and adds cauldron washing.
 *
 * <ul>
 *   <li>Robe: Immersive Armors' MagicProtectionArmorEffect (0.2) becomes {@link RobeArmorEffect} (magic and undead cuts,
 *   set Smite); its fire resistance and fire-inflicting effects stay.</li>
 *   <li>Divine: DivineArmorEffect (1200 ticks) becomes {@link DivineDeflectEffect}, and {@link RobeArmorEffect} is
 *   added.</li>
 * </ul>
 * Both sets are already dyeable in Immersive Armors 1.5.6 (DyeableExtendedArmorItem, default color #B02E26, item and
 * worn tint); a water cauldron now washes the dye off, as it does for leather.
 */
public final class RobeArmors {

	private RobeArmors() {}

	private static final String[] PIECES = {"helmet", "chestplate", "leggings", "boots"};

	/** Common setup, main thread. */
	public static void setup() {
		patch(immersive_armors.Items.ROBE_ARMOR, RobeNumbers.Set.ROBE);
		patch(immersive_armors.Items.DIVINE_ARMOR, RobeNumbers.Set.DIVINE);
		for (RobeNumbers.Set set : RobeNumbers.Set.values()) {
			for (String piece : PIECES) {
				Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("immersive_armors", set.material + "_" + piece));
				if (item != null && item != Items.AIR) CauldronInteraction.WATER.put(item, CauldronInteraction.DYED_ITEM);
			}
		}
	}

	/** Swaps the set's effects in place (tooltip order kept); idempotent. */
	static void patch(ExtendedArmorMaterial material, RobeNumbers.Set set) {
		List<ArmorEffect> effects = ((ImmersiveArmorMaterialAccessor) material).creativeequipment$effects();
		boolean hasSetEffect = false;
		for (ListIterator<ArmorEffect> it = effects.listIterator(); it.hasNext(); ) {
			ArmorEffect e = it.next();
			if (e instanceof MagicProtectionArmorEffect) {
				it.set(new RobeArmorEffect(set));
				hasSetEffect = true;
			} else if (e instanceof DivineArmorEffect) {
				it.set(new DivineDeflectEffect(set));
			} else if (e instanceof RobeArmorEffect) {
				hasSetEffect = true;
			}
		}
		if (!hasSetEffect) effects.add(new RobeArmorEffect(set));
		CreativeEquipment.LOGGER.info("[creativeequipment] {} set effects: {}", set.material,
				effects.stream().map(e -> e.getClass().getSimpleName()).toList());
	}
}
