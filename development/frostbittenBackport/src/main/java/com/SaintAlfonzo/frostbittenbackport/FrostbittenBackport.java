// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport;

import com.SaintAlfonzo.frostbittenbackport.client.ClientSetup;
import com.SaintAlfonzo.frostbittenbackport.conversion.PowderSnowConversion;
import com.SaintAlfonzo.frostbittenbackport.effect.FreezingEvents;
import com.SaintAlfonzo.frostbittenbackport.entity.IceBall;
import com.SaintAlfonzo.frostbittenbackport.mixin.PotionBrewingInvoker;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
 * Frostbitten Backport: Minecraft 26.4 content on Forge 1.19.2. The Frostbitten and the Parched, the ice ball, the sharp
 * icicle, the Freezing effect and its potions, powder snow conversions, the ice and snow blocks, the ice crystal, the
 * icicle, brittle ice and the ice caves biome. Behavior is written for 1.19.2 from what 26.4 does; the 26.4 textures,
 * sounds and models are taken from the player's own 26.4 client on first launch ({@code client.assets}).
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
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
			ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, FBClientConfig.SPEC);
			ClientSetup.init(bus);
		});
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
		// 26.4's brews: awkward + ice ball -> Freezing, + redstone -> long Freezing, water + ice ball -> mundane
		e.enqueueWork(() -> {
			PotionBrewingInvoker.frostbittenbackport$addMix(Potions.AWKWARD, FBRegistry.ICE_BALL.get(), FBRegistry.FREEZING_POTION.get());
			PotionBrewingInvoker.frostbittenbackport$addMix(FBRegistry.FREEZING_POTION.get(), Items.REDSTONE, FBRegistry.LONG_FREEZING_POTION.get());
			PotionBrewingInvoker.frostbittenbackport$addMix(Potions.WATER, FBRegistry.ICE_BALL.get(), Potions.MUNDANE);
		});
	}
}
