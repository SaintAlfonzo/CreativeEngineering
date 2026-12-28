// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.compat;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativecommon.effect.LineRules;
import com.SaintAlfonzo.creativecommon.effect.LineShocks;
import com.github.alexthe666.alexsmobs.entity.EntitySquidGrapple;
import com.github.alexthe666.alexsmobs.entity.EntityVineLasso;
import com.github.alexthe666.alexsmobs.entity.util.VineLassoUtil;
import com.github.alexthe666.alexsmobs.item.ItemSquidGrapple;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Alex's Mobs lines for {@link LineShocks} (plan_shocked_electrified.md R99, R101, R103): the squid grapple (its line is
 * cut and the player zapped; tracked only when live power is within two chunks of its launch), the vine lasso in flight
 * (the rod rules) and the vine lasso tied to a mob (the lead rules). Loaded only with Alex's Mobs.
 */
public final class AlexsLines {

	private static final ResourceLocation VINE_LASSO = new ResourceLocation("alexsmobs", "vine_lasso");

	private AlexsLines() {}

	/** The line of an entity that joined the level, or null. */
	@Nullable
	public static LineShocks.Line join(Entity entity) {
		if (entity instanceof EntitySquidGrapple grapple) {
			if (grapple.getOwner() instanceof ServerPlayer player && entity.level instanceof ServerLevel level
					&& LineShocks.anyNear(level, entity.blockPosition(), LineRules.GRAPPLE_CHUNKS)) {
				return new GrappleLine(player, grapple);
			}
		} else if (entity instanceof EntityVineLasso lasso && lasso.getOwner() instanceof ServerPlayer player) {
			return new LassoLine(player, lasso);
		}
		return null;
	}

	private static ItemStack lassoItem() {
		Item item = ForgeRegistries.ITEMS.getValue(VINE_LASSO);
		return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
	}

	private static final class GrappleLine extends LineShocks.Line {
		GrappleLine(ServerPlayer holder, EntitySquidGrapple grapple) {
			super(LineRules.Kind.GRAPPLE, holder, grapple);
		}

		@Override
		protected boolean inUse() {
			return !end.isRemoved() && hand() != null;
		}

		@Override
		protected InteractionHand hand() {
			for (InteractionHand hand : InteractionHand.values()) {
				if (holder.getItemInHand(hand).getItem() instanceof ItemSquidGrapple) return hand;
			}
			return null;
		}

		/** The line is cut: the grapple goes and stops pulling. */
		@Override
		protected void cut(LineRules.Effect effect) {
			end.discard();
		}
	}

	/** A vine lasso in flight: the rod rules; a broken one drops its lasso. */
	private static final class LassoLine extends LineShocks.Line {
		LassoLine(ServerPlayer holder, EntityVineLasso lasso) {
			super(LineRules.Kind.LASSO, holder, lasso);
		}

		@Override
		protected boolean inUse() {
			return !end.isRemoved();
		}

		@Override
		protected void cut(LineRules.Effect effect) {
			ItemStack item = lassoItem();
			if (!item.isEmpty()) end.spawnAtLocation(item);
			end.discard();
		}

		/** The lasso left the level: when it tied a mob near where it was, the tied lasso is the next line. */
		@Override
		protected LineShocks.Line next() {
			for (LivingEntity mob : end.level.getEntitiesOfClass(LivingEntity.class, end.getBoundingBox().inflate(2),
					m -> m != holder && VineLassoUtil.getLassoedTo(m) == holder)) {
				return new TiedLine(holder, mob);
			}
			return null;
		}
	}

	/** A vine lasso tied to a mob: the lead rules (R103); burnt out, the lasso drops. */
	private static final class TiedLine extends LineShocks.Line {
		TiedLine(ServerPlayer holder, LivingEntity mob) {
			super(LineRules.Kind.TIED_LASSO, holder, mob);
		}

		@Override
		protected boolean inUse() {
			return end.isAlive() && VineLassoUtil.getLassoedTo((LivingEntity) end) == holder;
		}

		@Override
		protected void cut(LineRules.Effect effect) {
			VineLassoUtil.lassoTo(null, (LivingEntity) end);
			if (LineRules.dropsItem(effect)) {
				ItemStack item = lassoItem();
				if (!item.isEmpty()) end.spawnAtLocation(item);
			}
		}
	}
}
