// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.dust;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dust layers for the 16 dust pile blocks (row {@code misc-gameplay #17}): {@code creativeengineering:<metal>_dust_layer}.
 * Right-click with the dust lays a layer or adds one; the ninth turns the layers into the
 * {@code creativeengineering:<metal>_dust_pile} block, the same nine dust as its recipe. Any item of the metal's
 * {@code #forge:dusts/<metal>} tag works; the pack's own dust drops.
 */
public final class DustLayers {

	private DustLayers() {}

	/** Metal -> its dust in the pack (item_dict.js {@code dust_<metal>}). */
	private static final Map<String, String> DUST = new LinkedHashMap<>();
	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeEngineering.MODID);
	private static final Map<String, RegistryObject<DustLayerBlock>> LAYERS = new LinkedHashMap<>();
	private static final Map<String, TagKey<Item>> TAGS = new LinkedHashMap<>();

	static {
		for (String m : new String[]{"aluminum", "copper", "gold", "iron", "lead", "nickel", "silver", "uranium", "electrum", "steel", "constantan"})
			DUST.put(m, "immersiveengineering:dust_" + m);
		for (String m : new String[]{"zinc", "cast_iron", "brass"}) DUST.put(m, "creativeengineering:" + m + "_grit");
		DUST.put("diamond", "createaddition:diamond_grit");
		DUST.put("rose_gold", "mca:rose_gold_dust");
		for (String m : DUST.keySet()) {
			LAYERS.put(m, BLOCKS.register(m + "_dust_layer", () -> new DustLayerBlock(m,
					BlockBehaviour.Properties.of(Material.SAND).strength(0.5F).sound(SoundType.GRAVEL))));
			TAGS.put(m, TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("forge", "dusts/" + m)));
		}
	}

	public static void register(IEventBus modBus) {
		BLOCKS.register(modBus);
		MinecraftForge.EVENT_BUS.addListener(DustLayers::onUse);
	}

	static Item dust(String metal) {
		return ForgeRegistries.ITEMS.getValue(new ResourceLocation(DUST.get(metal)));
	}

	private static Block pile(String metal) {
		return ForgeRegistries.BLOCKS.getValue(new ResourceLocation(CreativeEngineering.MODID, metal + "_dust_pile"));
	}

	private static String metalOf(ItemStack stack) {
		for (Map.Entry<String, TagKey<Item>> e : TAGS.entrySet()) if (stack.is(e.getValue())) return e.getKey();
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
		for (Map.Entry<String, String> e : DUST.entrySet()) if (id != null && e.getValue().equals(id.toString())) return e.getKey();
		return null;
	}

	/**
	 * Adds {@code n} layers of dust on {@code state} at {@code pos}: nine layers become the pile block, what is left
	 * goes on top. Returns the layers that found no place.
	 */
	static int add(Level level, BlockPos pos, BlockState state, int n) {
		DustLayerBlock block = (DustLayerBlock) state.getBlock();
		int total = state.getValue(DustLayerBlock.LAYERS) + n;
		if (total <= DustLayerBlock.MAX) {
			level.setBlock(pos, state.setValue(DustLayerBlock.LAYERS, total), Block.UPDATE_ALL);
			return 0;
		}
		Block pile = pile(block.metal);
		if (pile == null || pile == Blocks.AIR) return n;
		level.setBlock(pos, pile.defaultBlockState(), Block.UPDATE_ALL);
		int rest = total - DustLayerBlock.MAX - 1;
		if (rest > 0 && level.getBlockState(pos.above()).isAir()) {
			level.setBlock(pos.above(), block.defaultBlockState().setValue(DustLayerBlock.LAYERS, rest), Block.UPDATE_ALL);
			return 0;
		}
		return rest;
	}

	/** The item's own click, after the clicked block and the item passed it up (so chests open and hoppers are safe). */
	private static void onUse(PlayerInteractEvent.RightClickItem event) {
		ItemStack stack = event.getItemStack();
		if (stack.isEmpty()) return;
		String metal = metalOf(stack);
		if (metal == null) return;
		Player player = event.getEntity();
		Level level = event.getLevel();
		Vec3 eye = player.getEyePosition();
		BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(player.getViewVector(1.0F).scale(player.getReachDistance())),
				ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
		if (hit.getType() != HitResult.Type.BLOCK || !lay(level, player, event.getHand(), stack, metal, hit)) return;
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
	}

	static boolean lay(Level level, Player player, InteractionHand hand, ItemStack stack, String metal, BlockHitResult hit) {
		DustLayerBlock block = LAYERS.get(metal).get();
		BlockPos pos = hit.getBlockPos();
		BlockState at = level.getBlockState(pos);
		if (!at.is(block)) {
			BlockPlaceContext ctx = new BlockPlaceContext(player, hand, stack, hit);
			pos = ctx.getClickedPos();
			at = level.getBlockState(pos);
			if (!at.is(block) && !ctx.canPlace()) return false;
		}
		if (!player.mayUseItemAt(pos, Direction.UP, stack) || !level.mayInteract(player, pos)) return false;
		BlockState next;
		if (at.is(block)) {
			int n = at.getValue(DustLayerBlock.LAYERS);
			next = n < DustLayerBlock.MAX ? at.setValue(DustLayerBlock.LAYERS, n + 1) : pile(metal).defaultBlockState();
		} else {
			next = block.defaultBlockState();
			if (!at.getFluidState().isEmpty() || !next.canSurvive(level, pos)) return false;
		}
		if (next.isAir() || !level.isUnobstructed(next, pos, CollisionContext.of(player))) return false;
		if (!level.isClientSide) {
			level.setBlock(pos, next, Block.UPDATE_ALL);
			level.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
			if (!player.getAbilities().instabuild) stack.shrink(1);
		}
		SoundType sound = next.getSoundType(level, pos, player);
		level.playSound(player, pos, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
		player.swing(hand);
		return true;
	}
}
