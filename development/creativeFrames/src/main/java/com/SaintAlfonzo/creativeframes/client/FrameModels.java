// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.client;

import com.SaintAlfonzo.creativeframes.CreativeFrames;
import com.SaintAlfonzo.creativeframes.FrameRegistry;
import com.SaintAlfonzo.creativeframes.block.ShortFramedDoor;
import com.SaintAlfonzo.creativeframes.tools.TallDoors;
import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.content.copycat.fence_gate.CopycatFenceGateModelCore;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.simibubi.create.AllBlocks;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import xfacthd.framedblocks.api.util.FramedProperties;
import xfacthd.framedblocks.api.util.client.ClientUtils;
import xfacthd.framedblocks.client.model.door.FramedDoorModel;
import xfacthd.framedblocks.client.model.door.FramedIronDoorModel;
import xfacthd.framedblocks.client.model.door.FramedIronTrapDoorModel;
import xfacthd.framedblocks.client.model.interactive.FramedLargeStoneButtonModel;
import xfacthd.framedblocks.client.model.interactive.FramedStoneButtonModel;
import xfacthd.framedblocks.common.FBContent;

/**
 * Puts the models of this mod's blocks together and changes those of the blocks it merges. Runs after FramedBlocks, Create,
 * Copycats+ and Dramatic Doors have made theirs (the load order in mods.toml), so what is set here is what the game draws,
 * whatever resource packs are on. The model files and icons.json come from tools/gen_frame_models.py.
 */
@Mod.EventBusSubscriber(modid = CreativeFrames.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FrameModels {

	private static final ResourceLocation STONE_FRAME = id("block/stone_frame_cube");
	private static final JsonObject ICONS = icons();

	private FrameModels() {}

	private static ResourceLocation id(String path) {
		return new ResourceLocation(CreativeFrames.ID, path);
	}

	private static JsonObject icons() {
		String file = "/assets/" + CreativeFrames.ID + "/icons.json";
		try (var in = new InputStreamReader(Objects.requireNonNull(FrameModels.class.getResourceAsStream(file), file), StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(in).getAsJsonObject();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static ResourceLocation corners(RegistryObject<Block> button, boolean pressed) {
		return id("block/" + button.getId().getPath() + "_corners" + (pressed ? "_pressed" : ""));
	}

	@SubscribeEvent
	public static void register(ModelEvent.RegisterAdditional event) {
		event.register(STONE_FRAME);
		for (RegistryObject<Block> button : FrameRegistry.BUTTONS) for (boolean pressed : new boolean[] {false, true}) event.register(corners(button, pressed));
		// An icon's parent is the other mod's model, so none for a mod that is missing
		ICONS.getAsJsonObject("swap").entrySet().stream().filter(e -> ModList.get().isLoaded(new ResourceLocation(e.getKey()).getNamespace()))
				.map(e -> e.getValue().getAsString()).filter(m -> !m.contains("#")).forEach(m -> event.register(new ResourceLocation(m)));
	}

	@SubscribeEvent
	public static void colors(RegisterColorHandlersEvent.Block event) {
		event.register(ICopycatBlock.wrappedColor(), FrameRegistry.IRON_FENCE_GATE.get());
	}

	@SubscribeEvent
	public static void baked(ModelEvent.BakingCompleted event) {
		Map<ResourceLocation, BakedModel> models = event.getModels();
		ownBlocks(models);
		stoneButtons(models);
		emptyCopycats(models);
		for (Block door : TallDoors.blocks()) each(door, models, (state, framed) -> new TallDoorModel(framed));
		itemIcons(models);
	}

	private static void ownBlocks(Map<ResourceLocation, BakedModel> models) {
		List<Property<?>> unseen = List.of(FramedProperties.SOLID, FramedProperties.GLOWING, BlockStateProperties.POWERED);
		List<Property<?>> unseenWet = List.of(FramedProperties.SOLID, FramedProperties.GLOWING, BlockStateProperties.POWERED, BlockStateProperties.WATERLOGGED);
		FrameRegistry.DOORS.values().forEach(door -> ClientUtils.replaceModels(door, models, FramedIronDoorModel::new, unseen));
		FrameRegistry.TRAPDOORS.values().forEach(door -> ClientUtils.replaceModels(door, models, FramedIronTrapDoorModel::new, unseenWet));
		for (RegistryObject<Block> door : List.of(FrameRegistry.SHORT_DOOR, FrameRegistry.SHORT_IRON_DOOR)) {
			boolean iron = ((ShortFramedDoor) door.get()).iron();
			ClientUtils.replaceModels(door, models, iron ? FramedIronDoorModel::new : FramedDoorModel::new, unseenWet);
		}
		for (RegistryObject<Block> button : FrameRegistry.BUTTONS) {
			ClientUtils.replaceModels(button, models, (state, frame) -> {
				FramedStoneButtonModel model = new FramedStoneButtonModel(state, frame);
				// What marks a filled button: its own metal and not FramedBlocks' stone
				ObfuscationReflectionHelper.setPrivateValue(FramedStoneButtonModel.class, model,
						models.get(corners(button, state.getValue(BlockStateProperties.POWERED))), "frameModel");
				return model;
			}, null);
		}
		each(FrameRegistry.IRON_FENCE_GATE.get(), models, (state, iron) -> CopycatModelCore.createModel(iron, new IronGate(iron)));
	}

	/** FramedBlocks' two stone buttons take the stone frame in place of stone behind a wooden one (plan CF47). */
	private static void stoneButtons(Map<ResourceLocation, BakedModel> models) {
		BakedModel frame = models.get(STONE_FRAME);
		each(FBContent.blockFramedStoneButton.get(), models, (state, old) -> new FramedStoneButtonModel(state, frame));
		each(FBContent.blockFramedLargeStoneButton.get(), models, (state, old) -> new FramedLargeStoneButtonModel(state, frame));
	}

	private static void emptyCopycats(Map<ResourceLocation, BakedModel> models) {
		for (Block block : FramedLook.blocks()) {
			each(block, models, (state, copycat) -> {
				Map<String, EmptyFrameModel.Part> parts = new LinkedHashMap<>();
				FramedLook.parts(state).forEach((name, framed) ->
						parts.put(name, new EmptyFrameModel.Part(framed, models.get(BlockModelShaper.stateToModelLocation(framed)))));
				return parts.isEmpty() ? copycat : new EmptyFrameModel(copycat, parts);
			});
		}
	}

	private static void itemIcons(Map<ResourceLocation, BakedModel> models) {
		Map<ResourceLocation, BakedModel> icons = new HashMap<>();
		ICONS.getAsJsonObject("swap").entrySet().forEach(e -> {
			String[] source = e.getValue().getAsString().split("#");
			ResourceLocation from = new ResourceLocation(source[0]);
			BakedModel icon = models.get(source.length > 1 ? new ModelResourceLocation(from, source[1]) : from);
			if (icon != null) icons.put(inventory(new ResourceLocation(e.getKey())), icon);
		});
		ICONS.getAsJsonObject("placed").entrySet().forEach(e -> {
			ResourceLocation item = new ResourceLocation(e.getKey());
			BlockState state = ForgeRegistries.BLOCKS.getValue(item).defaultBlockState();
			for (var value : e.getValue().getAsJsonObject().entrySet()) {
				state = with(state, state.getBlock().getStateDefinition().getProperty(value.getKey()), value.getValue().getAsString());
			}
			icons.put(inventory(item), new PlacedIcon(icons.get(inventory(item)), state, models.get(BlockModelShaper.stateToModelLocation(state))));
		});
		icons.put(inventory(CCBlocks.COPYCAT_VERTICAL_SLOPE.getId()), models.get(BlockModelShaper.stateToModelLocation(FramedLook.upright(Direction.WEST))));
		icons.forEach(models::replace);
	}

	private static ResourceLocation inventory(ResourceLocation item) {
		return new ModelResourceLocation(item, "inventory");
	}

	private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, String value) {
		return state.setValue(property, property.getValue(value).orElseThrow());
	}

	private static void each(Block block, Map<ResourceLocation, BakedModel> models, BiFunction<BlockState, BakedModel, BakedModel> change) {
		for (BlockState state : block.getStateDefinition().getPossibleStates()) {
			models.computeIfPresent(BlockModelShaper.stateToModelLocation(state), (location, model) -> change.apply(state, model));
		}
	}

	/** The copycat fence gate with iron behind its wood while it is empty (plan CF49). */
	private static final class IronGate extends CopycatFenceGateModelCore {

		private final BakedModel iron;

		private IronGate(BakedModel iron) {
			this.iron = iron;
		}

		@Override
		public void registerModels(List<ModelEntry> entries) {
			super.registerModels(entries);
			entries.replaceAll(e -> new ModelEntry(e.key(), (state, material) -> AllBlocks.COPYCAT_BASE.has(material) ? iron : e.model().getModel(state, material),
					e.part(), e.materialMapper(), e.type()));
		}
	}
}
