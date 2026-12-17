// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.VillagerClothes;
import forge.net.mca.entity.EquipmentSet;
import forge.net.mca.entity.VillagerEntityMCA;
import forge.net.mca.entity.ai.brain.tasks.EquipmentTask;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Function;

/**
 * MCA's armor task copied the best storage armor onto the villager, left it in storage too, and wrote all four slots
 * with nothing where it had no piece, which wiped the clothes a villager spawned in (temperature #124). Armor now moves
 * out of storage and back, and the clothes stay under it ({@link VillagerClothes}, mob-and-block-tweaks #11).
 */
@Mixin(value = EquipmentTask.class, remap = false)
public abstract class McaArmorKeepsClothesMixin {

	@Shadow
	@Final
	private Function<VillagerEntityMCA, EquipmentSet> equipmentSet;

	/** Armor on, one slot. */
	@Inject(method = "equipBestArmor", at = @At("HEAD"), cancellable = true, require = 1)
	private void ce$wearBest(VillagerEntityMCA villager, EquipmentSlot slot, Item fallback, CallbackInfo ci) {
		VillagerClothes.wearBest(villager, villager.getInventory(), slot, fallback, issues(villager));
		ci.cancel();
	}

	/** Armor off: the run writes nothing into the four armor slots; hands pass through. */
	@Redirect(method = "run", at = @At(value = "INVOKE",
			target = "Lforge/net/mca/entity/VillagerEntityMCA;m_8061_(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)V"),
			require = 1)
	private void ce$takeOff(VillagerEntityMCA villager, EquipmentSlot slot, ItemStack stack) {
		if (slot.getType() != EquipmentSlot.Type.ARMOR) {
			villager.setItemSlot(slot, stack);
			return;
		}
		VillagerClothes.takeOff(villager, villager.getInventory(), slot, issues(villager));
	}

	private Function<EquipmentSlot, Item> issues(VillagerEntityMCA villager) {
		EquipmentSet set = this.equipmentSet.apply(villager);
		return slot -> set == null ? null : switch (slot) {
			case HEAD -> set.getHead();
			case CHEST -> set.getChest();
			case LEGS -> set.getLegs();
			default -> set.getFeet();
		};
	}
}
