// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Create's fan processing for {@link SoapyAir}: items in the airflow behind the soapy sponge, thrown, on a belt or a
 * depot. Takes Create's normal processing time. Loaded only with Create and Supplementaries.
 */
public final class SoapyWashingType implements FanProcessingType {

	private SoapyWashingType() {}

	public static void register() {
		FanProcessingTypeRegistry.register(new ResourceLocation("creativecompat", "soapy_washing"), new SoapyWashingType());
	}

	@Override
	public boolean isValidAt(Level level, BlockPos pos) {
		return SoapyAir.soapySponge(level, pos);
	}

	/** Above Create's splashing (400): the sponge may be under water. */
	@Override
	public int getPriority() {
		return 450;
	}

	@Override
	public boolean canProcess(ItemStack stack, Level level) {
		return !SoapyAir.clean(stack, level).isEmpty();
	}

	@Override
	@Nullable
	public List<ItemStack> process(ItemStack stack, Level level) {
		return SoapyAir.wash(stack, level);
	}

	@Override
	public void spawnProcessingParticles(Level level, Vec3 pos) {
		if (level.random.nextInt(6) != 0) return;
		level.addParticle(SoapyAir.particle(), pos.x + (level.random.nextFloat() - 0.5F) * 0.5F, pos.y + 0.5F,
				pos.z + (level.random.nextFloat() - 0.5F) * 0.5F, 0, 1 / 16F, 0);
	}

	@Override
	public void morphAirFlow(AirFlowParticleAccess particle, RandomSource random) {
		particle.setColor(0xF3D3EE);
		particle.setAlpha(1.0F);
		if (random.nextFloat() < 1 / 24F) particle.spawnExtraParticle(SoapyAir.particle(), 0.1F);
	}

	@Override
	public void affectEntity(Entity entity, Level level) {}
}
