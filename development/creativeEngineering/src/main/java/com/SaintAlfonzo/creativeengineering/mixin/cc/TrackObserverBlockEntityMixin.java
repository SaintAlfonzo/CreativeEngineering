// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.cc;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativeengineering.create6.cc.ComputerParts;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.observer.TrackObserver;
import com.simibubi.create.content.trains.observer.TrackObserverBlockEntity;

/** Tells computers about trains on a track observer (#225). */
@Mixin(value = TrackObserverBlockEntity.class, remap = false)
public abstract class TrackObserverBlockEntityMixin {
	/** The observer forgets its train before its block goes off. */
	@Unique
	private String creativeengineering$train;

	@Shadow
	public abstract TrackObserver getObserver();

	@Shadow
	public abstract boolean isBlockPowered();

	@Inject(method = "tick", at = @At("HEAD"))
	private void creativeengineering$event(CallbackInfo ci) {
		TrackObserverBlockEntity self = (TrackObserverBlockEntity) (Object) this;
		if (self.getLevel() == null || self.getLevel().isClientSide || !ComputerParts.attached(self)) return;
		TrackObserver observer = getObserver();
		boolean passing = observer != null && observer.isActivated();
		if (passing == isBlockPowered()) return;
		if (passing) {
			Train train = observer.getCurrentTrain() == null ? null : Create.RAILWAYS.trains.get(observer.getCurrentTrain());
			creativeengineering$train = train == null ? null : train.name.getString();
		}
		if (creativeengineering$train != null) ComputerParts.queue(self, passing ? "train_passing" : "train_passed", creativeengineering$train);
		if (!passing) creativeengineering$train = null;
	}
}
