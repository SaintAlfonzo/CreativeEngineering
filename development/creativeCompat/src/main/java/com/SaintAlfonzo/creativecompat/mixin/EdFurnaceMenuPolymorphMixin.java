package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.EdFurnacePolymorphCompat;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import wile.engineersdecor.blocks.EdElectricalFurnace;
import wile.engineersdecor.blocks.EdFurnace;

/** Which furnace an open Engineer's Decor furnace menu belongs to, for {@link EdFurnacePolymorphCompat}. */
@Mixin(value = {EdFurnace.FurnaceContainer.class, EdElectricalFurnace.ElectricalFurnaceContainer.class}, remap = false)
public abstract class EdFurnaceMenuPolymorphMixin implements EdFurnacePolymorphCompat.PolymorphFurnaceMenu {

	@Shadow(remap = false) @Final protected ContainerLevelAccess wpc_;

	@Override
	public BlockEntity creativeengineering$furnace() {
		return wpc_.evaluate((level, pos) -> level.getBlockEntity(pos)).orElse(null);
	}
}
