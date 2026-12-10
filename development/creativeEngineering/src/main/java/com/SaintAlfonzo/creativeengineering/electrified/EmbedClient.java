// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import blusunrize.immersiveengineering.client.models.connection.FeedthroughModel;
import blusunrize.immersiveengineering.common.blocks.generic.ConnectorBlock;
import com.mojang.datafixers.util.Pair;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Client side of electrified rows: the embedded connector model (R73, R79), the attack button held on a live block
 * (R74) and the item hold (R89).
 */
public final class EmbedClient {

	/** On an embedded connector: the face it is mounted on. */
	private static final ModelProperty<Direction> EMBEDDED = new ModelProperty<>();
	/** Immersive Engineering's connectors of the three tiers, in tier order. */
	private static final String[] CONNECTORS = {"connector_lv", "connector_mv", "connector_hv"};
	private static final int HELD_TICKS = 4;

	private static FeedthroughModel feedthrough;
	private static int heldTicks;
	/** The server holds this player by the item swung at a live block (R89): the swing stays frozen until it lets go. */
	private static boolean itemHeld;

	private EmbedClient() {}

	static void register(IEventBus modBus) {
		modBus.addListener(EmbedClient::onModels);
		MinecraftForge.EVENT_BUS.addListener(EmbedClient::onClientTick);
	}

	// ---------------------------------------------------------------- embedded connectors

	/** New embedded ends from the server: the changed connectors are drawn again. */
	static void embedded(List<BlockPos> ends) {
		Set<BlockPos> now = Set.copyOf(ends);
		Set<BlockPos> changed = new HashSet<>(Embeds.client);
		changed.addAll(now);
		for (BlockPos pos : now) if (Embeds.client.contains(pos)) changed.remove(pos);
		Embeds.client = now;
		Minecraft mc = Minecraft.getInstance();
		if (mc.levelRenderer == null) return;
		for (BlockPos pos : changed) mc.levelRenderer.setBlocksDirty(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
	}

	private static void onModels(ModelEvent.BakingCompleted event) {
		Map<ResourceLocation, BakedModel> models = event.getModels();
		for (int i = 0; i < CONNECTORS.length; i++) {
			Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("immersiveengineering", CONNECTORS[i]));
			if (block == null || block == Blocks.AIR) continue;
			for (BlockState state : block.getStateDefinition().getPossibleStates()) {
				ResourceLocation location = BlockModelShaper.stateToModelLocation(state);
				BakedModel base = models.get(location);
				if (base != null && !(base instanceof Embedded)) models.put(location, new Embedded(base, i + 1));
			}
		}
	}

	/**
	 * An energy connector that draws, while embedded, as Immersive Engineering's Feedthrough draws the connector at either
	 * end (its model with offset -1 and the connector's facing): the connector with the Feedthrough cap on its mounted face.
	 */
	private static final class Embedded extends BakedModelWrapper<BakedModel> {

		private final int tier;

		Embedded(BakedModel base, int tier) {
			super(base);
			this.tier = tier;
		}

		@Override
		public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
			ModelData base = super.getModelData(level, pos, state, data);
			if (!Embeds.client.contains(pos) || !state.hasProperty(ConnectorBlock.DEFAULT_FACING_PROP)) return base;
			return base.derive().with(EMBEDDED, state.getValue(ConnectorBlock.DEFAULT_FACING_PROP)).build();
		}

		@Override
		public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType layer) {
			Direction facing = data.get(EMBEDDED);
			if (facing == null) return super.getQuads(state, side, rand, data, layer);
			if (feedthrough == null) feedthrough = new FeedthroughModel();
			return feedthrough.getQuads(Pair.of(new FeedthroughModel.FeedthroughCacheKey(WirePower.wire(tier),
					Blocks.STONE.defaultBlockState(), -1, facing, layer), side));
		}

		@Override
		public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
			ChunkRenderTypeSet base = super.getRenderTypes(state, rand, data);
			// the Feedthrough draws its connectors in the solid layer
			return data.get(EMBEDDED) == null ? base : ChunkRenderTypeSet.union(base, ChunkRenderTypeSet.of(RenderType.solid()));
		}
	}

	// ---------------------------------------------------------------- attack button held on a live block

	/** From the server: an item hold on a live block started or ended (R89). */
	static void itemHeld(boolean held) {
		itemHeld = held;
	}

	/**
	 * While the attack button is held on a live block without safe hands, the server is told every {@link #HELD_TICKS}
	 * ticks (each time shocks again) and the swing stays at its farthest point until the button is released (R74), or
	 * while an item hold lasts (R89).
	 */
	private static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null) {
			heldTicks = 0;
			itemHeld = false;
			return;
		}
		boolean onLive = mc.screen == null && mc.options.keyAttack.isDown() && mc.hitResult instanceof BlockHitResult hit
				&& hit.getType() == HitResult.Type.BLOCK && live(mc, player, hit);
		if (onLive) {
			BlockHitResult hit = (BlockHitResult) mc.hitResult;
			if (heldTicks++ % HELD_TICKS == 0) RowSync.sendHeld(hit.getBlockPos(), hit.getDirection());
		} else {
			heldTicks = 0;
		}
		if (!onLive && !itemHeld) return;
		// half way through the swing, the arm at its farthest; the next tick's swing() leaves it there and
		// updateSwingTime moves it back up to half
		player.swinging = true;
		player.swingTime = swingDuration(player) / 2 - 1;
	}

	private static boolean live(Minecraft mc, LocalPlayer player, BlockHitResult hit) {
		RowSync.Spot seen = RowSync.at(hit.getBlockPos());
		if (seen == null || seen.part() != RowRules.Part.LIVE || !Rows.canShock(player) || Rows.safeHands(player)) return false;
		BlockState state = mc.level.getBlockState(hit.getBlockPos());
		return !(state.getBlock() instanceof PylonBlock && PylonBlock.covered(state, hit.getDirection()));
	}

	/** LivingEntity.getCurrentSwingDuration, which is private. */
	private static int swingDuration(LocalPlayer player) {
		if (MobEffectUtil.hasDigSpeed(player)) return 6 - (1 + MobEffectUtil.getDigSpeedAmplification(player));
		var fatigue = player.getEffect(MobEffects.DIG_SLOWDOWN);
		return fatigue != null ? 6 + (1 + fatigue.getAmplifier()) * 2 : 6;
	}
}
