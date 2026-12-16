// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.VillagerClothes;
import forge.net.mca.entity.EquipmentSet;
import forge.net.mca.entity.VillagerEntityMCA;
import forge.net.mca.entity.ai.brain.tasks.EquipmentTask;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Function;

/**
 * MCA's armor task writes all four armor slots from the villager's inventory, with nothing where it has no piece, which
 * wiped the clothes a villager spawned in (temperature #124). The writes go through {@link VillagerClothes} instead.
 */
@Mixin(value = EquipmentTask.class, remap = false)
public abstract class McaArmorKeepsClothesMixin {

	@Shadow
	@Final
	private Function<VillagerEntityMCA, EquipmentSet> equipmentSet;

	@Redirect(method = {"run", "equipBestArmor"}, at = @At(value = "INVOKE",
			target = "Lforge/net/mca/entity/VillagerEntityMCA;m_8061_(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)V"),
			require = 1)
	private void ce$keepClothes(VillagerEntityMCA villager, EquipmentSlot slot, ItemStack stack) {
		if (slot.getType() != EquipmentSlot.Type.ARMOR) {
			villager.setItemSlot(slot, stack);
			return;
		}
		EquipmentSet set = this.equipmentSet.apply(villager);
		VillagerClothes.equip(villager, villager.getInventory(), slot, stack, set == null ? null : switch (slot) {
			case HEAD -> set.getHead();
			case CHEST -> set.getChest();
			case LEGS -> set.getLegs();
			default -> set.getFeet();
		});
	}
}
