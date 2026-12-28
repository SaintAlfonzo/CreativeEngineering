// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mobs.witchhat;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.builder.ILoopType;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

/**
 * A witch hat (Witch Mobility's model and art, MIT; row {@code temperature #81}): a GeckoLib helmet that cuts magic
 * damage by {@link #magicCut()} while worn ({@link WitchHats#onHurt}). Variant names the texture.
 */
public class WitchHatItem extends software.bernie.geckolib3.item.GeoArmorItem implements IAnimatable {
	private final AnimationFactory factory = GeckoLibUtil.createFactory(this);
	private final String variant;
	private final float magicCut;

	public WitchHatItem(String variant, ArmorMaterial material, float magicCut, Properties props) {
		super(material, EquipmentSlot.HEAD, props);
		this.variant = variant;
		this.magicCut = magicCut;
	}

	public String variant() {
		return variant;
	}

	public float magicCut() {
		return magicCut;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
		lines.add(Component.translatable("tooltip.creativeatmosphere.witch_hat.magic", Math.round(magicCut * 100))
				.withStyle(ChatFormatting.BLUE));
		super.appendHoverText(stack, level, lines, flag);
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "controller", 20.0F, this::idle));
	}

	private <P extends IAnimatable> PlayState idle(AnimationEvent<P> event) {
		event.getController().setAnimation(new AnimationBuilder().addAnimation("idle", ILoopType.EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public AnimationFactory getFactory() {
		return factory;
	}
}
