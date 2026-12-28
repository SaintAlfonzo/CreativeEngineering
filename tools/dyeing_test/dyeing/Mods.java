// SPDX-License-Identifier: GPL-3.0-only
package dyeing;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;

/** The registering part of each mod's constructor, without its events, config screens and network. */
final class Mods {

	static final String[] ALL = {"minecraft", "moonlight", "supplementaries", "suppsquared", "create", "createdeco", "balm", "waystones",
			"lightmanscurrency", "domesticationinnovation", "well", "twigs", "tintedcampfires", "unlitcampfire", "bookshelf", "botanypots", "cookingforblockheads", "createframed", "glow_ink_plus",
			"creativecompat"};

	private Mods() {}

	private static IEventBus bus() {
		return FMLJavaModLoadingContext.get().getModEventBus();
	}

	static void load() throws Throwable {
		Game.load("supplementaries", () -> Game.init("net.mehvahdjukaar.supplementaries.reg.ModRegistry"));
		Game.load("suppsquared", () -> Game.init("net.mehvahdjukaar.suppsquared.SuppSquared"));
		Game.load("create", () -> {
			com.simibubi.create.AllBlocks.register();
			com.simibubi.create.AllItems.register();
			com.simibubi.create.content.decoration.palettes.AllPaletteBlocks.register();
			com.simibubi.create.AllBlockEntityTypes.register();
			Game.registrate(com.simibubi.create.Create.REGISTRATE);
		});
		Game.load("createdeco", () -> {
			var registrate = com.tterrag.registrate.Registrate.create("createdeco");
			new com.github.talrey.createdeco.Registration();
			com.github.talrey.createdeco.Registration.registerItems(registrate);
			com.github.talrey.createdeco.Registration.registerBlocks(registrate);
			Game.registrate(registrate);
		});
		Game.load("createframed", () -> {
			net.dakotapride.createframed.registry.CreateFramedBlocks.register();
			net.dakotapride.createframed.registry.CreateFramedEntityTypes.register();
			Game.registrate(net.dakotapride.createframed.CreateFramedMod.REGISTRATE);
		});
		Game.load("glow_ink_plus", () -> net.anvian.glow_ink_plus.block.ModBlocks.register(bus()));
		Game.load("waystones", () -> {
			var balm = net.blay09.mods.balm.api.Balm.getBlocks();
			net.blay09.mods.waystones.block.ModBlocks.initialize(balm);
			net.blay09.mods.waystones.block.entity.ModBlockEntities.initialize(net.blay09.mods.balm.api.Balm.getBlockEntities());
			net.blay09.mods.balm.forge.DeferredRegisters.register("waystones", bus());
		});
		Game.load("cookingforblockheads", () -> {
			net.blay09.mods.cookingforblockheads.block.ModBlocks.initialize(net.blay09.mods.balm.api.Balm.getBlocks());
			net.blay09.mods.cookingforblockheads.ModSounds.initialize(net.blay09.mods.balm.api.Balm.getSounds());
			net.blay09.mods.cookingforblockheads.tile.ModBlockEntities.initialize(net.blay09.mods.balm.api.Balm.getBlockEntities());
			net.blay09.mods.balm.forge.DeferredRegisters.register("cookingforblockheads", bus());
		});
		Game.load("lightmanscurrency", () -> io.github.lightman314.lightmanscurrency.common.core.ModRegistries.register(bus()));
		Game.load("domesticationinnovation", () -> {
			com.github.alexthe668.domesticationinnovation.server.block.DIBlockRegistry.DEF_REG.register(bus());
			com.github.alexthe668.domesticationinnovation.server.block.DITileEntityRegistry.DEF_REG.register(bus());
		});
		Game.load("well", () -> {
			cubicoder.well.block.ModBlocks.BLOCKS.register(bus());
			cubicoder.well.block.ModBlocks.BLOCK_ENTITIES.register(bus());
		});
		Game.load("twigs", () -> {
			com.ninni.twigs.registry.TwigsBlocks.BLOCKS.register(bus());
			com.ninni.twigs.registry.TwigsBlockEntityType.BLOCK_ENTITY_TYPES.register(bus());
			com.ninni.twigs.registry.TwigsItems.ITEMS.register(bus());
			com.ninni.twigs.registry.TwigsSoundEvents.SOUND_EVENTS.register(bus());
		});
		Game.load("tintedcampfires", () -> {
			com.cozary.tintedcampfires.init.ModBlocks.BLOCKS.register(bus());
			com.cozary.tintedcampfires.init.ModItems.ITEMS.register(bus());
			com.cozary.tintedcampfires.init.ModTiles.TILE_ENTITIES.register(bus());
			com.cozary.tintedcampfires.particles.ParticleList.PARTICLES.register(bus());
		});
		Game.load("botanypots", net.darkhax.botanypots.BotanyPotsCommon::new);
		Game.load("creativecompat", () -> com.SaintAlfonzo.creativecompat.pets.MountBedBlock.register(bus()));
		Game.fill();
		// Bookshelf registers through an event of its own shape
		var pots = net.darkhax.botanypots.BotanyPotsCommon.content;
		pots.blocks.build((id, made) -> ForgeRegistries.BLOCKS.register(id, made));
		pots.blockEntities.build((id, made) -> ForgeRegistries.BLOCK_ENTITY_TYPES.register(id, made));
		// what the large pet beds do at common setup
		var allow = com.SaintAlfonzo.creativecompat.pets.MountBedBlock.class.getDeclaredMethod("allowBlockEntity");
		allow.setAccessible(true);
		allow.invoke(null);
		net.mehvahdjukaar.moonlight.core.set.BlocksColorInternal.setup();
	}
}
