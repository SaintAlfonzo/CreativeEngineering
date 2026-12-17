// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.cc;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;
import com.SaintAlfonzo.creativeengineering.create6.Create6Config;
import com.simibubi.create.compat.computercraft.AbstractComputerBehaviour;
import com.simibubi.create.content.contraptions.chassis.StickerBlockEntity;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.simibubi.create.content.trains.observer.TrackObserverBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullSupplier;
import net.minecraftforge.event.AttachCapabilitiesEvent;

/**
 * ComputerCraft peripherals of Create 6 on Create 0.5.1 (#225): creative motor, nixie tube, train signal, sticker and
 * track observer, and the events of the train signal, the observer and the two gauges. The mixins in mixin/cc give the
 * five block entities Create's computer behavior and call here. Loaded only with CC: Tweaked. From Create 6's
 * compat/computercraft (MIT, NOTICE-thirdparty-create6.txt).
 */
public final class ComputerParts {
	private ComputerParts() {
	}

	public static void register() {
		MinecraftForge.EVENT_BUS.addGenericListener(BlockEntity.class, ComputerParts::onCapabilities);
	}

	public static boolean enabled() {
		return Create6Config.COMPUTER_PARTS.get();
	}

	/** The peripheral of one of the five, or null for Create's own. */
	@Nullable
	public static NonNullSupplier<IPeripheral> peripheralFor(SmartBlockEntity be) {
		if (be instanceof CreativeMotorBlockEntity motor) return () -> new CreativeMotorPeripheral(motor);
		if (be instanceof NixieTubeBlockEntity tube) return () -> new NixieTubePeripheral(tube);
		if (be instanceof SignalBlockEntity signal) return () -> new SignalPeripheral(signal);
		if (be instanceof StickerBlockEntity sticker) return () -> new StickerPeripheral(sticker);
		if (be instanceof TrackObserverBlockEntity observer) return () -> new TrackObserverPeripheral(observer);
		return null;
	}

	private static void onCapabilities(AttachCapabilitiesEvent<BlockEntity> event) {
		if (!(event.getObject() instanceof SmartBlockEntity be) || peripheralFor(be) == null) return;
		event.addCapability(new ResourceLocation(CreativeEngineering.MODID, "computer"), new ICapabilityProvider() {
			@Nonnull
			@Override
			public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
				AbstractComputerBehaviour computer = be.getBehaviour(AbstractComputerBehaviour.TYPE);
				return computer != null && computer.isPeripheralCap(cap) ? computer.getPeripheralCapability() : LazyOptional.empty();
			}
		});
		event.addListener(() -> {
			AbstractComputerBehaviour computer = be.getBehaviour(AbstractComputerBehaviour.TYPE);
			if (computer != null) computer.removePeripheral();
		});
	}

	/** Whether a computer is attached; on both sides. */
	public static boolean attached(@Nullable BlockEntity be) {
		if (!(be instanceof SmartBlockEntity smart)) return false;
		AbstractComputerBehaviour computer = smart.getBehaviour(AbstractComputerBehaviour.TYPE);
		return computer != null && computer.hasAttachedComputer();
	}

	/** Server: sends an event to the computers attached to {@code be}; the first argument they get is the peripheral's name. */
	public static void queue(SmartBlockEntity be, String event, Object... args) {
		if (be.getLevel() == null || be.getLevel().isClientSide || !enabled() || !attached(be)) return;
		LazyOptional<IPeripheral> peripheral = be.getBehaviour(AbstractComputerBehaviour.TYPE).getPeripheralCapability();
		if (peripheral.resolve().orElse(null) instanceof AttachedComputers computers) computers.creativeengineering$queue(event, args);
	}
}
