// SPDX-License-Identifier: GPL-3.0-only
// Derived from Room For Two 0.2.0 VillagerMixin.java and EntityMixin.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt).
// Fork change (room-for-two-fork #2): upstream grew a sleeping villager's hitbox in a cancellable TAIL inject on
// Entity.getBoundingBox, a callback every entity paid on every collision and entity lookup (performance-and-server #35:
// 55 % of the entity tick in a crowded pen). Here the box is built where vanilla builds it: an override of
// Entity.makeBoundingBox on Villager (MCA's VillagerEntityMCA extends Villager), so only villagers run it and only when
// their position is set. The box is rebuilt when the villager lies down or gets up; the client rebuilds it when the
// sleeping position or the bed slot arrives. The side shift follows the villager's bed slot (upstream always used the
// first slot's side, so a villager in the second slot had its box on the empty half of the bed).
package sircow.roomfortwo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sircow.roomfortwo.sleep.SleepPlanner;
import sircow.roomfortwo.util.SleepingHitbox;

@Mixin({Villager.class})
public abstract class VillagerMixin extends AbstractVillager {
	private VillagerMixin(EntityType<? extends AbstractVillager> type, Level level) {
		super(type, level);
	}

	// Upstream: right-clicking a sleeping villager wakes it (its hitbox is grown so it can be clicked). MCA villagers
	// override mobInteract without the super call; mcamixin/McaVillagerInteractMixin wakes them (room-for-two-fork #6).
	@Inject(
		method = {"mobInteract"},
		at = {@At("HEAD")},
		cancellable = true
	)
	private void roomfortwo$kickFromBed(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		if (SleepPlanner.wakeOnClick((Villager)(Object)this)) {
			cir.setReturnValue(InteractionResult.SUCCESS);
		}
	}

	// Vanilla's box, grown while asleep. Called by Entity.setPos (and so by move, refreshDimensions and loading).
	@Override
	protected AABB makeBoundingBox() {
		AABB box = super.makeBoundingBox();
		return this.isSleeping() ? SleepingHitbox.forSleeper(box, this) : box;
	}

	// LivingEntity.startSleeping sets the position before the sleeping position, so the box from that setPos is the
	// awake one; LivingEntityMixin has assigned the bed slot by now (it runs inside the super call).
	@Inject(method = {"startSleeping"}, at = {@At("TAIL")})
	private void roomfortwo$growBoxOnSleep(BlockPos pos, CallbackInfo ci) {
		this.setBoundingBox(this.makeBoundingBox());
	}

	// LivingEntity.stopSleeping sets the standing pose and position before clearing the sleeping position.
	@Inject(method = {"stopSleeping"}, at = {@At("TAIL")})
	private void roomfortwo$shrinkBoxOnWake(CallbackInfo ci) {
		this.setBoundingBox(this.makeBoundingBox());
	}
}
