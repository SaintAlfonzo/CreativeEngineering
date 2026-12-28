// SPDX-License-Identifier: GPL-3.0-only
// Room For Two fork (row room-for-two-fork #6): MCA's VillagerEntityMCA overrides mobInteract (SRG m_6071_) without
// calling Villager.mobInteract, so VillagerMixin's wake-on-click never ran for MCA villagers (r1206pr SQ-RFT-02, -03:
// the click hit the sleeper and returned PASS). The same wake (SleepPlanner.wakeOnClick) at the head of MCA's method.
// MCA 7.5.20 keeps SRG names for Minecraft's methods, hence remap = false. Applied only with MCA loaded
// (compat/McaMixinPlugin).
package sircow.roomfortwo.mcamixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sircow.roomfortwo.sleep.SleepPlanner;

@Pseudo
@Mixin(targets = "forge.net.mca.entity.VillagerEntityMCA", remap = false)
public class McaVillagerInteractMixin {
	@Inject(
		method = "m_6071_(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
		at = @At("HEAD"),
		cancellable = true,
		remap = false
	)
	private void roomfortwo$wakeOnClick(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		if (SleepPlanner.wakeOnClick((LivingEntity)(Object)this)) {
			cir.setReturnValue(InteractionResult.SUCCESS);
		}
	}
}
