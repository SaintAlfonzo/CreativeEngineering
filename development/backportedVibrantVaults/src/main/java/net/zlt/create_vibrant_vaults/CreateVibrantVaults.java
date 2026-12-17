// SPDX-License-Identifier: GPL-3.0-only
// Derived from Create: Vibrant Vaults 0.2.0 CreateVibrantVaults (Copyright (c) 2024 ZLT, MIT; NOTICE-upstream-MIT.txt).
// Port changes (PORT_NOTES.md): one registration loop; the built-in "Legacy Vaults" resource pack is not ported (D134);
// the wrench event replaces upstream's ItemVaultBlock mixin.
package net.zlt.create_vibrant_vaults;

import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.zlt.create_vibrant_vaults.block.VaultBlocks;
import org.slf4j.Logger;

@Mod(CreateVibrantVaults.ID)
public class CreateVibrantVaults {
	public static final String ID = "create_vibrant_vaults";
	public static final Logger LOGGER = LogUtils.getLogger();
	public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(ID);

	public static ResourceLocation asResource(String path) {
		return new ResourceLocation(ID, path);
	}

	public CreateVibrantVaults() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		REGISTRATE.registerEventListeners(modBus);
		VaultBlocks.register();
		MinecraftForge.EVENT_BUS.addListener(CreateVaultWrench::onRightClickBlock);
		LOGGER.info("Create: Vibrant Vaults (1.19.2 port): {} vault blocks", VaultKind.ALL.size());
	}
}
