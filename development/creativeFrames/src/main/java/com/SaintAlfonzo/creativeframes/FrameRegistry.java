// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes;

import com.SaintAlfonzo.creativeframes.block.FrameTile;
import com.SaintAlfonzo.creativeframes.block.HorizontalLayerItem;
import com.SaintAlfonzo.creativeframes.block.IronFenceGate;
import com.SaintAlfonzo.creativeframes.block.Metal;
import com.SaintAlfonzo.creativeframes.block.MetalButton;
import com.SaintAlfonzo.creativeframes.block.MetalDoor;
import com.SaintAlfonzo.creativeframes.block.MetalTrapdoor;
import com.SaintAlfonzo.creativeframes.block.ShortFramedDoor;
import com.copycatsplus.copycats.CCBlockEntityTypes;
import com.copycatsplus.copycats.CCBlocks;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** The blocks, items and block entities this mod adds (plan step 3e). Every id here has a row in the block table. */
public final class FrameRegistry {

	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeFrames.ID);
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeFrames.ID);
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CreativeFrames.ID);

	public static final Map<Metal, RegistryObject<Block>> DOORS = new EnumMap<>(Metal.class);
	public static final Map<Metal, RegistryObject<Block>> TRAPDOORS = new EnumMap<>(Metal.class);
	public static final List<RegistryObject<Block>> BUTTONS = new ArrayList<>();
	public static final RegistryObject<Block> SHORT_DOOR, SHORT_IRON_DOOR, IRON_FENCE_GATE;
	public static final RegistryObject<Item> HORIZONTAL_LAYER;
	public static final RegistryObject<BlockEntityType<FrameTile>> FRAME_TILE;

	static {
		for (Metal metal : Metal.values()) {
			String name = metal.name().toLowerCase(java.util.Locale.ROOT) + (metal.ordinal() <= Metal.RUSTED.ordinal() ? "_iron" : "");
			DOORS.put(metal, block(name + "_door", () -> new MetalDoor(metal)));
			TRAPDOORS.put(metal, block(name + "_trapdoor", () -> new MetalTrapdoor(metal)));
		}
		button("iron", 100);
		button("gold", 4);
		button("exposed_copper", 35);
		button("weathered_copper", 40);
		button("oxidized_copper", 45);
		SHORT_DOOR = block("short_framed_door", () -> new ShortFramedDoor(false));
		SHORT_IRON_DOOR = block("short_framed_iron_door", () -> new ShortFramedDoor(true));
		IRON_FENCE_GATE = block("iron_fence_gate", () -> new IronFenceGate(BlockBehaviour.Properties.copy(CCBlocks.COPYCAT_FENCE_GATE.get())));
		HORIZONTAL_LAYER = ITEMS.register("horizontal_layer", () -> new HorizontalLayerItem(CCBlocks.COPYCAT_LAYER.get(), inTab()));
		FRAME_TILE = BLOCK_ENTITIES.register("framed_tile", () -> BlockEntityType.Builder.of(FrameTile::new, framed().toArray(Block[]::new)).build(null));
	}

	private FrameRegistry() {}

	private static RegistryObject<Block> block(String name, Supplier<Block> make) {
		RegistryObject<Block> block = BLOCKS.register(name, make);
		ITEMS.register(name, () -> new BlockItem(block.get(), inTab()));
		return block;
	}

	private static void button(String metal, int ticks) {
		BUTTONS.add(block(metal + "_button", () -> new MetalButton(ticks)));
	}

	/** Not FramedBlocks' tab: its sort throws on an item that is no FramedBlocks block, such as the gate and the layer. */
	private static final CreativeModeTab TAB = new CreativeModeTab(CreativeFrames.ID) {
		@Override
		public ItemStack makeIcon() {
			return new ItemStack(IRON_FENCE_GATE.get());
		}
	};

	private static Item.Properties inTab() {
		return new Item.Properties().tab(TAB);
	}

	/** This mod's blocks that are FramedBlocks blocks inside: all but the iron fence gate, which is a copycat. */
	public static Stream<Block> framed() {
		return Stream.of(DOORS.values().stream(), TRAPDOORS.values().stream(), BUTTONS.stream(), Stream.of(SHORT_DOOR, SHORT_IRON_DOOR))
				.flatMap(s -> s).map(RegistryObject::get);
	}

	/** The gate keeps Copycats+' block entity, whose type must list it: Create asks that when it prints a schematic. */
	static void addGateToCopycats() {
		BlockEntityType<?> type = CCBlockEntityTypes.COPYCAT.get();
		if (type.isValid(IRON_FENCE_GATE.get().defaultBlockState())) return;
		Set<Block> blocks = new HashSet<>(ObfuscationReflectionHelper.<Set<Block>, BlockEntityType<?>>getPrivateValue(BlockEntityType.class, type, "f_58915_"));
		blocks.add(IRON_FENCE_GATE.get());
		ObfuscationReflectionHelper.<BlockEntityType<?>, Set<Block>>setPrivateValue(BlockEntityType.class, type, Set.copyOf(blocks), "f_58915_");
	}

	static void register(IEventBus bus) {
		BLOCKS.register(bus);
		ITEMS.register(bus);
		BLOCK_ENTITIES.register(bus);
		ReinforcementDrop.SERIALIZERS.register(bus);
	}
}
