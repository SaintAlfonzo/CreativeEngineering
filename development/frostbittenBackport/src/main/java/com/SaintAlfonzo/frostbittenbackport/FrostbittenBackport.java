// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport;

import com.SaintAlfonzo.frostbittenbackport.client.ClientSetup;
import com.SaintAlfonzo.frostbittenbackport.conversion.PowderSnowConversion;
import com.SaintAlfonzo.frostbittenbackport.effect.FreezingEvents;
import com.SaintAlfonzo.frostbittenbackport.entity.IceBall;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Frostbitten Backport: the pack's Minecraft 26.4 backports (plan_cold_sweat.md 2.8, row {@code creative-split #2}).
 * Built from 26.4-rc-1; behavior written for Forge 1.19.2, assets copied from 26.4 unchanged.
 * <ul>
 *   <li>{@code temperature #20}: the Frostbitten ({@link com.SaintAlfonzo.frostbittenbackport.entity.Frostbitten}).</li>
 *   <li>{@code temperature #29}: the ice ball and the Freezing effect and potions.</li>
 *   <li>{@code temperature #30}: powder snow conversions with freeze-immune armor blocking.</li>
 *   <li>{@code temperature #31}: the ice and snow blocks, ice crystal and icicle ({@link com.SaintAlfonzo.frostbittenbackport.block.FBBlocks}).</li>
 *   <li>{@code temperature #32}: brittle ice, the ice caves biome (data) and its crevasse and icicle cluster features.</li>
 *   <li>{@code creative-split #8}: the rest of 26.4's ice caves (large icicles, ice cave ores, the band rule) and their
 *   placement in the overworld ({@link com.SaintAlfonzo.frostbittenbackport.worldgen.IceCaveBiomes}, config).</li>
 * </ul>
 */
@Mod(FrostbittenBackport.MOD_ID)
public final class FrostbittenBackport {
	public static final String MOD_ID = "frostbittenbackport";

	public FrostbittenBackport() {
		IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, FBConfig.SPEC);
		FBRegistry.register(bus);
		bus.addListener(FrostbittenBackport::commonSetup);
		MinecraftForge.EVENT_BUS.register(FreezingEvents.class);
		MinecraftForge.EVENT_BUS.register(PowderSnowConversion.class);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.frostbittenbackport.worldgen.IceCaveBiomes.class);
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSetup.init(bus));
	}

	private static void commonSetup(FMLCommonSetupEvent e) {
		// Dispensers shoot ice balls like snowballs
		e.enqueueWork(() -> DispenserBlock.registerBehavior(FBRegistry.ICE_BALL.get(), new AbstractProjectileDispenseBehavior() {
			@Override
			protected Projectile getProjectile(Level level, Position pos, ItemStack stack) {
				IceBall ball = new IceBall(level, pos.x(), pos.y(), pos.z());
				ball.setItem(stack);
				return ball;
			}
		}));
	}
}
