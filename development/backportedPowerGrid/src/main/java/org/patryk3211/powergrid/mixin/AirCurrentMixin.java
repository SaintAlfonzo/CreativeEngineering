/*
 * Copyright 2025 patryk3211
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
// Modified for the Forge 1.19.2 / Create 0.5.1 port (backportedPowerGrid, 2026); changes listed in PORT_NOTES.md.
// Port: moved forward from P6 to P3 (encased fan cooling of devices, gate PWG-14). The circuit board cooling branch
// (CircuitBoardBlockEntity) is back since P9a. AirCurrent members are the same on Create 0.5.1.i.
package org.patryk3211.powergrid.mixin;

import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.Direction;
import org.patryk3211.powergrid.collections.ModdedConfigs;
import org.patryk3211.powergrid.electricity.base.ThermalBehaviour;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = AirCurrent.class, remap = false)
public abstract class AirCurrentMixin {
    @Shadow @Final public IAirCurrentSource source;
    @Shadow protected abstract int getLimit();
    @Shadow public Direction direction;

    @Unique
    private final List<ThermalBehaviour> powerGrid$affectedThermals = new ArrayList<>();
    @Unique
    private final List<org.patryk3211.powergrid.circuits.circuitboard.CircuitBoardBlockEntity> powerGrid$affectedCircuits = new ArrayList<>();

    @Inject(method = "rebuild()V", at = @At("HEAD"))
    private void powerGrid$rebuildHead(CallbackInfo ci) {
        powerGrid$affectedThermals.forEach(behaviour -> behaviour.removeCoolingMultiplier((AirCurrent) (Object) this));
        powerGrid$affectedThermals.clear();
        powerGrid$affectedCircuits.forEach(behaviour -> behaviour.removeCoolingMultiplier((AirCurrent) (Object) this));
        powerGrid$affectedCircuits.clear();
    }

    @Inject(method = "rebuild()V", at = @At("TAIL"))
    private void powerGrid$rebuildTail(CallbackInfo ci) {
        // Creative Engineering: fans rebuild on the client too; a server without Power Grid sends no config and no blocks
        if(!org.patryk3211.powergrid.collections.ModdedBlocks.ELECTRIC_FAN.isPresent())
            return;
        var world = source.getAirCurrentWorld();
        var start = source.getAirCurrentPos();

        int limit = getLimit();
        float initialStrength = Math.abs(source.getSpeed()) * ModdedConfigs.server().kinetics.encasedFanCoolingStrength.getF();
        if(initialStrength == 0)
            return;
        for(int i = 1; i <= limit; ++i) {
            var pos = start.relative(direction, i);
            var thermal = BlockEntityBehaviour.get(world, pos, ThermalBehaviour.TYPE);
            float factor = 1.0f - (float) (i - 1) / limit;
            if(thermal != null) {
                thermal.addCoolingMultiplier((AirCurrent) (Object) this, factor * initialStrength);
                powerGrid$affectedThermals.add(thermal);
            }
            if(world.getBlockEntity(pos) instanceof org.patryk3211.powergrid.circuits.circuitboard.CircuitBoardBlockEntity circuit) {
                circuit.addCoolingMultiplier((AirCurrent) (Object) this, factor * initialStrength);
                powerGrid$affectedCircuits.add(circuit);
            }
        }
    }
}
