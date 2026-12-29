// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.hearth.salt;

import java.lang.reflect.Field;
import net.minecraft.SharedConstants;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

/** What refills a salt lick (Hearth salt/SaltLick; plan_1.4.0_build.md B166), run by tools/test_salt_lick.sh. */
public final class SaltLickTest {
	private static int fails, checks;

	private static void eq(Object got, Object want, String what) {
		checks++;
		if (got == want) return;
		fails++;
		System.out.println("FAIL " + what + ": " + got + ", expected " + want);
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		((ForgeRegistry<?>) ForgeRegistries.BLOCKS).unfreeze();
		((net.minecraft.core.MappedRegistry<?>) (Object) Registry.BLOCK).unfreeze();
		Block lick = new SaltLickBlock(BlockBehaviour.Properties.copy(Blocks.GRAVEL));
		BlockState tray = new SaltLickTrayBlock(BlockBehaviour.Properties.copy(Blocks.SPRUCE_SLAB)).defaultBlockState();
		Field value = RegistryObject.class.getDeclaredField("value");
		value.setAccessible(true);
		value.set(HHSaltRegistry.SALT_LICK, lick);

		ResourceLocation rock = SaltLick.ROCK_SALT_ID, block = SaltLick.ROCK_SALT_BLOCK_ID, dust = new ResourceLocation("vintagedelight", "salt_dust");
		for (boolean waxed : new boolean[] {false, true}) {
			BlockState[] at = new BlockState[4];
			for (int n = 1; n <= 3; n++) at[n] = lick.defaultBlockState().setValue(SaltLickBlock.LAYERS, n).setValue(SaltLickBlock.WAXED, waxed);
			for (ResourceLocation item : new ResourceLocation[] {rock, block}) {
				eq(SaltLick.refilled(at[1], item), at[2], item + " on 1 layer, waxed " + waxed);
				eq(SaltLick.refilled(at[2], item), at[3], item + " on 2 layers, waxed " + waxed);
				eq(SaltLick.refilled(at[3], item), null, item + " on a full lick, waxed " + waxed);
			}
			eq(SaltLick.refilled(at[1], dust), null, "salt dust, waxed " + waxed);
		}
		eq(SaltLick.refilled(tray, block), lick.defaultBlockState().setValue(SaltLickBlock.LAYERS, 1), "Rock Salt Block on the empty tray");
		eq(SaltLick.refilled(tray, rock), null, "Rock Salt on the empty tray");
		eq(SaltLick.refilled(Blocks.STONE.defaultBlockState(), block), null, "Rock Salt Block on stone");
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
